package io.github.kal9941.saucedemo.diagnostics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.openqa.selenium.By;

/**
 * Recovers the locators quoted in a Selenium error, so the failure trace can probe exactly the
 * element the scenario was waiting for. Three shapes exist (all measured on Selenium 4.54):
 * <ul>
 *   <li>explicit waits: {@code waiting for visibility of element found by By.cssSelector: [data-test="error"], but...}</li>
 *   <li>{@code NoSuchElementException}: {@code {"method":"css selector","selector":"[data-test="error"]"}}
 *       (inner quotes are not escaped)</li>
 *   <li>element errors (stale, not interactable, click intercepted):
 *       {@code [[ChromeDriver: ...] -> css selector: [data-test="error"]]} (one closing bracket after the selector)</li>
 * </ul>
 */
public final class LocatorFromError {

    private static final Pattern BY_TO_STRING = Pattern.compile(
            "By\\.(cssSelector|id|xpath|name|className|linkText|partialLinkText|tagName): (.+?)(?=,\\s*but\\.\\.\\.|\\s+\\(tried for|\\s+to (?:have|be)\\b|\\)?\\s*$|\\n)",
            Pattern.MULTILINE);
    private static final Pattern W3C_SELECTOR = Pattern.compile(
            "\"method\"\\s*:\\s*\"([a-z ]+)\"\\s*,\\s*\"selector\"\\s*:\\s*\"(.*?)\"}");
    private static final Pattern ELEMENT_REFERENCE = Pattern.compile(
            "-> (css selector|xpath|id|name|class name|link text|partial link text|tag name): (.+)]\\s*$", Pattern.MULTILINE);

    private LocatorFromError() {
    }

    /** Parsed locator: Selenium's {@link By} plus the expression as it appeared in the error. */
    public record Located(String expression, By by) {
    }

    public static List<Located> parse(String message) {
        Map<String, Located> found = new LinkedHashMap<>();
        Matcher byString = BY_TO_STRING.matcher(message);
        while (byString.find()) {
            String strategy = byString.group(1);
            String value = byString.group(2).trim();
            By by = toBy(strategy, value);
            if (by != null) {
                found.putIfAbsent(by.toString(), new Located(by.toString(), by));
            }
        }
        for (Pattern pattern : List.of(W3C_SELECTOR, ELEMENT_REFERENCE)) {
            Matcher matcher = pattern.matcher(message);
            while (matcher.find()) {
                By by = fromW3cStrategy(matcher.group(1), matcher.group(2).replace("\\\"", "\""));
                if (by != null) {
                    found.putIfAbsent(by.toString(), new Located(by.toString(), by));
                }
            }
        }
        return new ArrayList<>(found.values());
    }

    private static By fromW3cStrategy(String strategy, String value) {
        return switch (strategy) {
            case "css selector" -> By.cssSelector(value);
            case "xpath" -> By.xpath(value);
            case "id" -> By.id(value);
            case "name" -> By.name(value);
            case "class name" -> By.className(value);
            case "link text" -> By.linkText(value);
            case "partial link text" -> By.partialLinkText(value);
            case "tag name" -> By.tagName(value);
            default -> null;
        };
    }

    private static By toBy(String strategy, String value) {
        return switch (strategy) {
            case "cssSelector" -> By.cssSelector(value);
            case "id" -> By.id(value);
            case "xpath" -> By.xpath(value);
            case "name" -> By.name(value);
            case "className" -> By.className(value);
            case "linkText" -> By.linkText(value);
            case "partialLinkText" -> By.partialLinkText(value);
            case "tagName" -> By.tagName(value);
            default -> null;
        };
    }
}
