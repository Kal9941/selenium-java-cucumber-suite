package io.github.kal9941.saucedemo;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;
import static org.junit.platform.launcher.EngineFilter.includeEngines;

import io.github.kal9941.saucedemo.diagnostics.Session;
import io.github.kal9941.saucedemo.driver.AuthSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * Repetition harness (P1-03): runs one scenario or one feature N times in this JVM, one repetition
 * at a time, to hunt intermittent failures. Selected only by the {@code repeat} Maven profile (the
 * name does not end in {@code Test}, so the default run never picks it up):
 * {@code ./mvnw test -Prepeat -Drepeat=30 -Dbrowser=chrome -Dcucumber.filter.name="^Should keep the cart"}
 * or {@code ./run ui chrome "Should keep the cart" --repeat 30}.
 *
 * <p>Each repetition gets its own artifact namespace ({@code <SESSION_LABEL>-rNN}) and Cucumber
 * report folder, and starts without the cached login, so it replays a fresh run.
 */
class RepeatScenario {

    private static final Path CUCUMBER_DIR = Path.of("target/cucumber");
    /** Tells the run scripts which report {@code --report} opens. */
    private static final Path REPORT_POINTER = CUCUMBER_DIR.resolve("repeat-report.txt");

    @Test
    void repeat() throws IOException {
        RepeatPlan plan = RepeatPlan.from(systemProperties());
        Session.clearRepetitions(CUCUMBER_DIR, "");
        Session.clearRepetitions(Session.failuresDir().getParent(), Session.label() + "-");
        Session.clearRepetitions(Session.traceDir().getParent(), Session.label() + "-");
        Launcher launcher = LauncherFactory.create();
        List<Integer> failed = new ArrayList<>();
        try {
            for (int n = 1; n <= plan.times(); n++) {
                Session.setRepetition(n);
                AuthSession.reset();
                System.out.printf("%n── repetition %d/%d · session %s%n", n, plan.times(), Session.label());
                TestExecutionSummary summary = run(launcher, plan, n);
                switch (RepeatPlan.verdict(summary.getTestsStartedCount(), summary.getTotalFailureCount())) {
                    case NO_MATCH -> throw new IllegalStateException(
                            "The filter matched no scenario: check the title, the feature path and the tags");
                    case ENGINE_FAILED -> {
                        summary.printFailuresTo(new PrintWriter(System.out, true), 20);
                        throw new IllegalStateException("The Cucumber engine failed before any scenario started: see the failures above");
                    }
                    case FAILED -> failed.add(n);
                    case PASSED -> { }
                }
            }
        } finally {
            Session.setRepetition(0);
        }
        String tally = RepeatPlan.tally(plan.times(), failed, n -> failuresFolder(n));
        System.out.println("\n" + tally);
        Files.writeString(REPORT_POINTER, plan.reportToOpen(failed));
        assertThat(failed).as(tally).isEmpty();
    }

    private static TestExecutionSummary run(Launcher launcher, RepeatPlan plan, int n) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("features"))
                .filters(includeEngines("cucumber"))
                .configurationParameter(GLUE_PROPERTY_NAME, "io.github.kal9941.saucedemo.steps,io.github.kal9941.saucedemo.hooks")
                .configurationParameters(plan.launcherConfig(n))
                .build();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.execute(request, listener);
        return listener.getSummary();
    }

    private static String failuresFolder(int n) {
        Session.setRepetition(n);
        try {
            return Session.failuresDir().toString().replace('\\', '/');
        } finally {
            Session.setRepetition(0);
        }
    }

    private static Map<String, String> systemProperties() {
        return System.getProperties().stringPropertyNames().stream()
                .collect(Collectors.toMap(name -> name, System::getProperty));
    }
}
