package io.github.kal9941.saucedemo.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Browsers this suite supports. Safari/WebKit is out: Selenium only drives it on macOS. */
public enum Browser {
    CHROME, FIREFOX, EDGE;

    public static Browser parse(String raw) {
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            String allowed = Arrays.stream(values()).map(Browser::label).collect(Collectors.joining(", "));
            throw new IllegalStateException("Invalid environment: BROWSER must be one of " + allowed + ", got '" + raw + "'", e);
        }
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
