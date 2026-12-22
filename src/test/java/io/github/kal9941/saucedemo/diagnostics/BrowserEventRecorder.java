package io.github.kal9941.saucedemo.diagnostics;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.module.LogInspector;
import org.openqa.selenium.bidi.module.Network;

/**
 * Buffers what the browser did during a scenario through WebDriver BiDi: completed requests,
 * failed requests, console warnings/errors and uncaught page errors. Selenium's counterpart of the
 * Playwright recorder ({@code page.on('request' | 'console' | 'pageerror')}).
 *
 * <p>BiDi is best effort: if the browser or driver does not support it, the recorder reports why
 * in the trace instead of failing the scenario.
 */
public final class BrowserEventRecorder implements AutoCloseable {

    private static final int MAX_NETWORK = 80;
    private static final int MAX_CONSOLE = 60;

    private final Deque<Map<String, Object>> network = new ConcurrentLinkedDeque<>();
    private final Deque<Map<String, Object>> console = new ConcurrentLinkedDeque<>();
    private final Deque<Map<String, Object>> pageErrors = new ConcurrentLinkedDeque<>();
    private LogInspector logInspector;
    private Network networkModule;
    private String unavailableReason;
    private final AtomicLong pageErrorCount = new AtomicLong();
    private volatile long pageErrorMark;

    public static BrowserEventRecorder start(WebDriver driver) {
        BrowserEventRecorder recorder = new BrowserEventRecorder();
        try {
            recorder.logInspector = new LogInspector(driver);
            recorder.logInspector.onConsoleEntry(entry -> {
                String level = String.valueOf(entry.getLevel());
                if (level.equalsIgnoreCase("error") || level.equalsIgnoreCase("warn") || level.equalsIgnoreCase("warning")) {
                    recorder.push(recorder.console, MAX_CONSOLE, Map.of("level", level, "text", Sanitize.maskSecrets(entry.getText())));
                }
            });
            recorder.logInspector.onJavaScriptException(entry -> {
                recorder.push(recorder.pageErrors, MAX_CONSOLE, Map.of("text", Sanitize.maskSecrets(entry.getText())));
                recorder.pageErrorCount.incrementAndGet();
            });

            recorder.networkModule = new Network(driver);
            recorder.networkModule.onResponseCompleted(details -> {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("method", details.getRequest().getMethod());
                entry.put("url", details.getRequest().getUrl());
                entry.put("status", details.getResponseData().getStatus());
                entry.put("mimeType", details.getResponseData().getMimeType());
                recorder.push(recorder.network, MAX_NETWORK, entry);
            });
            recorder.networkModule.onFetchError(error -> recorder.push(recorder.network, MAX_NETWORK, Map.of(
                    "method", error.getRequest().getMethod(),
                    "url", error.getRequest().getUrl(),
                    "failure", String.valueOf(error.getErrorText()))));
        } catch (RuntimeException e) {
            recorder.unavailableReason = e.getClass().getSimpleName() + ": " + DomProbe.firstLine(e.getMessage());
        }
        return recorder;
    }

    private void push(Deque<Map<String, Object>> buffer, int max, Map<String, Object> entry) {
        Map<String, Object> stamped = new LinkedHashMap<>(entry);
        stamped.put("at", java.time.Instant.now().toString());
        buffer.addLast(stamped);
        while (buffer.size() > max) {
            buffer.pollFirst();
        }
    }

    public Map<String, Object> snapshot() {
        Map<String, Object> events = new LinkedHashMap<>();
        if (unavailableReason != null) {
            events.put("bidiUnavailable", unavailableReason);
        }
        events.put("network", new ArrayList<>(network));
        events.put("failedRequests", network.stream().filter(e -> e.containsKey("failure")
                || (e.get("status") instanceof Number status && status.intValue() >= 400)).toList());
        events.put("console", new ArrayList<>(console));
        events.put("pageErrors", new ArrayList<>(pageErrors));
        return events;
    }

    public List<Map<String, Object>> pageErrors() {
        return new ArrayList<>(pageErrors);
    }

    /** Fails the scenario when BiDi is unavailable but the scenario needs it as evidence. */
    public void requireAvailable() {
        if (unavailableReason != null) {
            throw new AssertionError("WebDriver BiDi is unavailable on this browser: " + unavailableReason
                    + "; this scenario needs it as evidence");
        }
    }

    /** Remembers how many page errors were recorded so far; see {@link #pageErrorsSinceMark()}. */
    public void markPageErrors() {
        pageErrorMark = pageErrorCount.get();
    }

    /** Texts of the page errors recorded after the last mark (all of them if never marked). */
    public List<String> pageErrorsSinceMark() {
        long skip = Math.max(0, pageErrorMark - (pageErrorCount.get() - pageErrors.size()));
        return pageErrors.stream().skip(skip).map(e -> String.valueOf(e.get("text"))).toList();
    }

    /** Completed responses whose URL contains a match for the regex. */
    public List<Map<String, Object>> responsesMatching(String urlRegex) {
        Pattern pattern = Pattern.compile(urlRegex);
        return network.stream()
                .filter(e -> !e.containsKey("failure") && pattern.matcher(String.valueOf(e.get("url"))).find())
                .toList();
    }

    /** Requests that failed without a response and whose URL contains a match for the regex. */
    public List<Map<String, Object>> failuresMatching(String urlRegex) {
        Pattern pattern = Pattern.compile(urlRegex);
        return network.stream()
                .filter(e -> e.containsKey("failure") && pattern.matcher(String.valueOf(e.get("url"))).find())
                .toList();
    }

    @Override
    public void close() {
        try {
            if (logInspector != null) {
                logInspector.close();
            }
            if (networkModule != null) {
                networkModule.close();
            }
        } catch (RuntimeException ignored) {
            // the browser may already be gone; closing listeners is best effort
        }
    }
}
