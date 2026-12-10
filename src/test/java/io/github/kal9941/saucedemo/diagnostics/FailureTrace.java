package io.github.kal9941.saucedemo.diagnostics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Failure trace: what the browser looked like when a UI scenario failed. Port of
 * {@code traceFalha.js} (cypress-enterprise-suite) and {@code failureTrace.ts} (Playwright suite).
 *
 * <p>For each locator quoted in the error it records the match count, Selenium's verdicts and the
 * DOM probe (hidden reasons, covering element, clipping ancestors). It also records page state,
 * the browser's network/console/page errors (BiDi) and a few fixed probes that explain most
 * SauceDemo failures (error banner, page title, cart badge).
 */
public final class FailureTrace {

    private static final Map<String, By> FIXED_PROBES = Map.of(
            "errorBanner", By.cssSelector("[data-test=\"error\"]"),
            "pageTitle", By.cssSelector("[data-test=\"title\"]"),
            "cartBadge", By.cssSelector("[data-test=\"shopping-cart-badge\"]"));

    private FailureTrace() {
    }

    public static Map<String, Object> collect(WebDriver driver, BrowserEventRecorder recorder, ScenarioRef scenario, String errorText) {
        Map<String, Object> trace = new LinkedHashMap<>();
        trace.put("session", Session.label());
        trace.put("scenario", scenario.testId());
        trace.put("collectedAt", java.time.Instant.now().toString());
        trace.put("browser", browser(driver));
        trace.put("page", pageState(driver));

        List<Map<String, Object>> inError = new ArrayList<>();
        for (LocatorFromError.Located located : LocatorFromError.parse(errorText)) {
            inError.add(DomProbe.locator(driver, located.expression(), located.by()));
        }
        trace.put("locatorsInError", inError);

        Map<String, Object> fixed = new LinkedHashMap<>();
        FIXED_PROBES.forEach((name, by) -> fixed.put(name, DomProbe.locator(driver, by.toString(), by)));
        trace.put("fixedProbes", fixed);

        trace.put("events", recorder == null ? Map.of("bidiUnavailable", "no recorder") : recorder.snapshot());
        return trace;
    }

    private static Map<String, Object> browser(WebDriver driver) {
        Map<String, Object> browser = new LinkedHashMap<>();
        if (driver instanceof HasCapabilities hasCapabilities) {
            Capabilities caps = hasCapabilities.getCapabilities();
            browser.put("name", caps.getBrowserName());
            browser.put("version", caps.getBrowserVersion());
            browser.put("platform", String.valueOf(caps.getPlatformName()));
        }
        return browser;
    }

    private static Map<String, Object> pageState(WebDriver driver) {
        Map<String, Object> page = new LinkedHashMap<>();
        try {
            page.put("url", driver.getCurrentUrl());
            page.put("title", driver.getTitle());
            Object state = ((JavascriptExecutor) driver).executeScript(
                    "return { readyState: document.readyState, hasFocus: document.hasFocus(),"
                            + " viewport: { w: innerWidth, h: innerHeight },"
                            + " prefersReducedMotion: matchMedia('(prefers-reduced-motion: reduce)').matches,"
                            + " bodyClass: document.body ? document.body.className : null,"
                            + " activeElement: document.activeElement ? document.activeElement.outerHTML.slice(0, 200) : null };");
            if (state instanceof Map<?, ?> map) {
                map.forEach((key, value) -> page.put(String.valueOf(key), value));
            }
        } catch (RuntimeException e) {
            page.put("unavailable", e.getClass().getSimpleName() + ": " + DomProbe.firstLine(e.getMessage()));
        }
        return page;
    }
}
