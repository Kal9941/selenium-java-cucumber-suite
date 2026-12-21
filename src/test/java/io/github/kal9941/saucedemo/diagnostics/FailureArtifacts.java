package io.github.kal9941.saucedemo.diagnostics;

import io.github.kal9941.saucedemo.api.ExchangeRecorder;
import io.github.kal9941.saucedemo.diagnostics.FailureClassifier.Diagnosis;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Failure artifacts: port of the {@code afterEach} writer of cypress-enterprise-suite {@code e2e.js}
 * and of {@code failureArtifacts.ts} (Playwright suite).
 *
 * <p>Per failed scenario:
 * <pre>
 *   reports/failures/&lt;SESSION_LABEL&gt;/entries/&lt;scenario&gt;.json   one record per failure (input of the consolidation)
 *   reports/failures/&lt;SESSION_LABEL&gt;/last-failure.json|.log      the most recent failure
 *   reports/failures/&lt;SESSION_LABEL&gt;/last-failure-dom.html       real DOM at the failure (UI only)
 *   reports/failures/&lt;SESSION_LABEL&gt;/last-failure.png            screenshot (UI only)
 *   reports/trace/&lt;SESSION_LABEL&gt;/&lt;scenario&gt;.json + reports/trace/last.json   failure trace (UI only)
 * </pre>
 * The same artifacts are attached to the scenario (Allure and the Cucumber HTML report).
 * {@link FailureListener} consolidates {@code failures.json} and {@code failures.log} per run.
 */
public final class FailureArtifacts {

    /** DOM snapshots smaller than this are usually a blank/error page, not the real screen. */
    private static final int MIN_DOM_BYTES = 5 * 1024;

    /** Where artifacts are attached: the Cucumber scenario in production, a list in unit tests. */
    @FunctionalInterface
    public interface Attacher {
        void attach(byte[] data, String mediaType, String name);
    }

    private FailureArtifacts() {
    }

    /**
     * The error text alone cannot tell why an element was not found; the trace can.
     * <ol>
     *   <li>The page is the browser's own error page: with BiDi enabled, {@code driver.get} to an
     *       unreachable URL does not throw (measured on Chrome 158), so the failure only surfaces in
     *       the next step. It is re-classified as NAVIGATION_NETWORK with the measured network error.</li>
     *   <li>A locator quoted in the error exists in the DOM but is not displayed: "rendered but
     *       hidden", re-classified as ELEMENT_NOT_ACTIONABLE with the measured reasons.</li>
     * </ol>
     */
    @SuppressWarnings("unchecked")
    public static Diagnosis refineWithTrace(Diagnosis diagnosis, Map<String, Object> trace) {
        if (diagnosis.category() != FailureCategory.ELEMENT_NOT_FOUND || trace == null) {
            return diagnosis;
        }
        Map<String, Object> page = (Map<String, Object>) trace.getOrDefault("page", Map.of());
        String url = String.valueOf(page.get("url"));
        boolean errorPage = String.valueOf(page.get("bodyClass")).contains("neterror")
                || url.startsWith("chrome-error://") || url.startsWith("about:neterror");
        Map<String, Object> events = (Map<String, Object>) trace.getOrDefault("events", Map.of());
        Map<String, Object> documentFailure = ((List<Map<String, Object>>) events.getOrDefault("failedRequests", List.of())).stream()
                .filter(request -> request.containsKey("failure") && url.equals(request.get("url")))
                .findFirst()
                .orElse(null);
        if (errorPage || documentFailure != null) {
            String measured = documentFailure != null ? String.valueOf(documentFailure.get("failure")).replace("\"", "") : "browser error page";
            return new Diagnosis(FailureCategory.NAVIGATION_NETWORK,
                    "Page never loaded: " + url + " (" + measured + ")",
                    "The element is missing because the page is the browser's error page. Check BASE_URL and connectivity; the selector is not the problem.");
        }
        for (Object entry : (List<Object>) trace.getOrDefault("locatorsInError", List.of())) {
            Map<String, Object> probe = (Map<String, Object>) entry;
            if (probe.get("count") instanceof Number count && count.intValue() > 0 && Boolean.FALSE.equals(probe.get("displayedToSelenium"))) {
                List<String> reasons = new ArrayList<>();
                List<Map<String, Object>> samples = (List<Map<String, Object>>) probe.getOrDefault("samples", List.of());
                if (!samples.isEmpty()) {
                    Map<String, Object> sample = samples.getFirst();
                    reasons.addAll((List<String>) sample.getOrDefault("hiddenReasons", List.of()));
                    if (sample.get("coveredBy") != null) {
                        reasons.add("covered by " + sample.get("coveredBy"));
                    }
                }
                return new Diagnosis(FailureCategory.ELEMENT_NOT_ACTIONABLE,
                        "Element is in the DOM but hidden: " + probe.get("expression") + (reasons.isEmpty() ? "" : " (" + String.join("; ", reasons) + ")"),
                        "The selector is right; the state is not. Find what should have revealed it (menu, tab, scroll) and wait for that state before acting.");
            }
        }
        return diagnosis;
    }

    /**
     * UI side of a failure: the live driver, what the browser recorded and the scenario's command
     * log. {@code driver} is the undecorated driver, so collecting diagnostics never adds lines to
     * the command log.
     */
    public record UiContext(WebDriver driver, BrowserEventRecorder recorder, CommandLog commands) {
    }

    public static Map<String, Object> record(ScenarioRef scenario, Throwable error, UiContext ui, ExchangeRecorder api, Attacher attacher) {
        String errorText = error == null ? "Scenario failed without a recorded error (a hook or an undefined step)" : FailureClassifier.describe(error);

        // The trace is collected first: it can refine the category the error text suggests.
        Map<String, Object> trace = null;
        String dom = null;
        byte[] screenshot = null;
        if (ui != null) {
            trace = safely(() -> FailureTrace.collect(ui.driver(), ui.recorder(), scenario, errorText));
            dom = safely(() -> Sanitize.sanitizeHtml(ui.driver().getPageSource()));
            screenshot = safely(() -> ((TakesScreenshot) ui.driver()).getScreenshotAs(OutputType.BYTES));
        }
        Diagnosis diagnosis = refineWithTrace(FailureClassifier.classify(errorText), trace);

        Path dir = Session.failuresDir();
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("category", diagnosis.category().name());
        record.put("title", diagnosis.title());
        record.put("recommendedAction", diagnosis.recommendedAction());
        record.put("session", Session.label());
        record.put("project", scenario.project());
        record.put("test", scenario.testId());
        record.put("file", scenario.location());
        if (trace != null && trace.get("page") instanceof Map<?, ?> page) {
            record.put("pageUrl", page.get("url"));
        }
        record.put("error", truncate(Sanitize.maskSecrets(errorText), 4_000));
        record.put("recordedAt", Instant.now().toString());
        Map<String, Object> artifacts = new LinkedHashMap<>();
        record.put("artifacts", artifacts);
        if (api != null && !api.exchanges().isEmpty()) {
            record.put("httpExchanges", api.exchanges());
        }
        List<String> commands = ui == null || ui.commands() == null ? List.of() : ui.commands().lastLines();
        if (!commands.isEmpty()) {
            record.put("commands", commands);
            attacher.attach(String.join("\n", commands).getBytes(StandardCharsets.UTF_8), "text/plain", "commands.log");
        }

        if (trace != null) {
            Path tracePath = Session.traceDir().resolve(scenario.slug() + ".json");
            String traceJson = Json.pretty(trace);
            Json.write(tracePath, traceJson);
            Json.write(Session.REPORTS_DIR.resolve("trace").resolve("last.json"), traceJson);
            artifacts.put("trace", portable(tracePath));
            attacher.attach(traceJson.getBytes(StandardCharsets.UTF_8), "application/json", "failure-trace.json");
        }
        if (dom != null) {
            Path domPath = dir.resolve("last-failure-dom.html");
            Json.write(domPath, dom);
            artifacts.put("dom", portable(domPath));
            attacher.attach(dom.getBytes(StandardCharsets.UTF_8), "text/html", "dom-snapshot.html");
        }
        if (screenshot != null) {
            Path png = dir.resolve("last-failure.png");
            writeBytes(png, screenshot);
            artifacts.put("screenshot", portable(png));
            attacher.attach(screenshot, "image/png", "screenshot.png");
        }

        String log = format(record);
        if (ui != null && (dom == null || dom.getBytes(StandardCharsets.UTF_8).length < MIN_DOM_BYTES)) {
            log += "\n\n⚠️ SANITY WARNING: last-failure-dom.html is missing or smaller than 5 KB — probably a blank or error page, "
                    + "not the real screen at the failure. Do not diagnose UI from it; read the trace instead.";
        }

        String recordJson = Json.pretty(record);
        Json.write(dir.resolve("entries").resolve(scenario.slug() + ".json"), recordJson);
        Json.write(dir.resolve("last-failure.json"), recordJson);
        Json.write(dir.resolve("last-failure.log"), log);
        attacher.attach(recordJson.getBytes(StandardCharsets.UTF_8), "application/json", "failure-diagnosis.json");
        return record;
    }

    @SuppressWarnings("unchecked")
    public static String format(Map<String, Object> record) {
        Map<String, Object> artifacts = (Map<String, Object>) record.getOrDefault("artifacts", Map.of());
        StringBuilder log = new StringBuilder()
                .append('[').append(record.get("category")).append("] ").append(record.get("title")).append('\n')
                .append("Test:     ").append(record.get("test")).append('\n')
                .append("Project:  ").append(record.get("project")).append('\n')
                .append("File:     ").append(record.get("file")).append('\n');
        if (record.get("pageUrl") != null) {
            log.append("URL:      ").append(record.get("pageUrl")).append('\n');
        }
        log.append("Action:   ").append(record.get("recommendedAction")).append('\n');
        if (record.get("commands") instanceof List<?> commands && !commands.isEmpty()) {
            log.append("Last commands:\n");
            commands.forEach(line -> log.append("  ").append(line).append('\n'));
        }
        artifacts.forEach((name, path) -> log.append(String.format("%-12s", name + ":")).append(path).append('\n'));
        if (record.get("httpExchanges") instanceof List<?> exchanges && !exchanges.isEmpty()) {
            Map<String, Object> last = (Map<String, Object>) exchanges.getLast();
            log.append("HTTP:     ").append(last.get("method")).append(' ').append(last.get("url"))
                    .append(" → ").append(last.get("status")).append('\n');
        }
        return log.append('\n').append(record.get("error")).toString();
    }

    /** Forward slashes on every OS, so a path in a report reads the same on Windows and on CI. */
    private static String portable(Path path) {
        return path.toString().replace('\\', '/');
    }

    private static String truncate(String text, int max) {
        return text.length() > max ? text.substring(0, max) + "…" : text;
    }

    private static void writeBytes(Path file, byte[] bytes) {
        try {
            java.nio.file.Files.createDirectories(file.toAbsolutePath().getParent());
            java.nio.file.Files.write(file, bytes);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** Diagnostics must never hide the real failure: a broken probe yields {@code null}, not an exception. */
    private static <T> T safely(java.util.function.Supplier<T> action) {
        try {
            return action.get();
        } catch (RuntimeException e) {
            return null;
        }
    }
}
