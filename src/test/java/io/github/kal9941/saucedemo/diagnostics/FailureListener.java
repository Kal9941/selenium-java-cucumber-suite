package io.github.kal9941.saucedemo.diagnostics;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestRunFinished;
import io.cucumber.plugin.event.TestRunStarted;
import io.cucumber.plugin.event.TestStepFinished;
import io.github.kal9941.saucedemo.support.FileTrees;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Cucumber plugin that bridges the run lifecycle and the failure tooling:
 * <ul>
 *   <li>run start: cleans only this session's namespace, so a green run leaves no residue
 *       (port of {@code globalSetup} / {@code limparLogsFalha});</li>
 *   <li>failed step: keeps the {@link Throwable} keyed by test case id, because Cucumber's
 *       {@code Scenario} API exposes the status but not the error;</li>
 *   <li>run end: consolidates {@code failures.json} and {@code failures.log} with a summary
 *       (port of {@code globalTeardown}).</li>
 * </ul>
 */
public class FailureListener implements ConcurrentEventListener {

    private static final Map<String, Throwable> ERRORS = new ConcurrentHashMap<>();

    /** The first error of the scenario, removed from the registry. */
    public static Throwable takeError(String scenarioId) {
        return ERRORS.remove(scenarioId);
    }

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestRunStarted.class, event -> clean());
        publisher.registerHandlerFor(TestStepFinished.class, this::onStepFinished);
        publisher.registerHandlerFor(TestRunFinished.class, event -> consolidate());
    }

    private void onStepFinished(TestStepFinished event) {
        if (event.getResult().getStatus() == Status.FAILED && event.getResult().getError() != null) {
            ERRORS.putIfAbsent(event.getTestCase().getId().toString(), event.getResult().getError());
        }
    }

    private static void clean() {
        FileTrees.delete(Session.failuresDir());
        FileTrees.delete(Session.traceDir());
    }

    private static void consolidate() {
        Path entries = Session.failuresDir().resolve("entries");
        if (!Files.isDirectory(entries)) {
            return;
        }
        List<Map<String, Object>> records;
        try (Stream<Path> files = Files.list(entries)) {
            records = files.filter(file -> file.toString().endsWith(".json")).sorted().map(Json::readMap).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (records.isEmpty()) {
            return;
        }
        Map<String, Long> byCategory = records.stream()
                .collect(Collectors.groupingBy(record -> String.valueOf(record.get("category")), TreeMap::new, Collectors.counting()));
        String summary = records.size() + " failure(s) in session '" + Session.label() + "': "
                + byCategory.entrySet().stream().map(e -> e.getKey() + " ×" + e.getValue()).collect(Collectors.joining(", "));

        Path dir = Session.failuresDir();
        Json.write(dir.resolve("failures.json"), Json.pretty(Map.of("summary", summary, "byCategory", byCategory, "failures", records)));
        String separator = "\n\n" + "─".repeat(100) + "\n\n";
        Json.write(dir.resolve("failures.log"), summary + separator
                + records.stream().map(FailureArtifacts::format).collect(Collectors.joining(separator)));
        System.out.println("\n⚠️  " + summary + "\n    → " + dir.resolve("failures.log"));
    }
}
