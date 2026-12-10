package io.github.kal9941.saucedemo.diagnostics;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Runs {@code diagnostics/dom-probe.js} on the elements matching a locator and adds Selenium's
 * own verdicts (displayed/enabled), so a report shows both what the user would see and what the
 * driver decided.
 */
public final class DomProbe {

    public static final String TEST_ID_ATTRIBUTE = "data-test";
    private static final int MAX_SAMPLES = 3;
    private static final String SCRIPT = "return (" + load() + ")(arguments[0], arguments[1]);";

    private DomProbe() {
    }

    private static String load() {
        try (InputStream in = DomProbe.class.getResourceAsStream("/diagnostics/dom-probe.js")) {
            if (in == null) {
                throw new IllegalStateException("diagnostics/dom-probe.js is missing from the test classpath");
            }
            String source = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return source.substring(source.indexOf("function probeElement"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Probe of one element: the in-page measurements plus Selenium's verdicts. */
    public static Map<String, Object> element(WebDriver driver, WebElement element) {
        Map<String, Object> probe = new LinkedHashMap<>();
        probe.put("displayedToSelenium", safe(element::isDisplayed));
        probe.put("enabledToSelenium", safe(element::isEnabled));
        Object measured = ((JavascriptExecutor) driver).executeScript(SCRIPT, element, TEST_ID_ATTRIBUTE);
        if (measured instanceof Map<?, ?> map) {
            map.forEach((key, value) -> probe.put(String.valueOf(key), value));
        }
        return probe;
    }

    /** Count of matches plus a probe of the first few, for one locator. */
    public static Map<String, Object> locator(WebDriver driver, String expression, By by) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("expression", expression);
        try {
            List<WebElement> matches = driver.findElements(by);
            result.put("count", matches.size());
            result.put("displayedToSelenium", matches.isEmpty() ? null : safe(matches.getFirst()::isDisplayed));
            List<Map<String, Object>> samples = new ArrayList<>();
            for (WebElement match : matches.subList(0, Math.min(MAX_SAMPLES, matches.size()))) {
                samples.add(element(driver, match));
            }
            result.put("samples", samples);
        } catch (RuntimeException e) {
            result.put("probeError", e.getClass().getSimpleName() + ": " + firstLine(e.getMessage()));
        }
        return result;
    }

    private static Object safe(java.util.function.Supplier<Boolean> verdict) {
        try {
            return verdict.get();
        } catch (RuntimeException e) {
            return "error: " + e.getClass().getSimpleName();
        }
    }

    static String firstLine(String text) {
        if (text == null) {
            return "";
        }
        int newline = text.indexOf('\n');
        return newline < 0 ? text : text.substring(0, newline);
    }
}
