package io.github.kal9941.saucedemo.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.net.URI;
import java.util.Locale;
import java.util.Optional;

/**
 * Validated run configuration. Resolution order for each key: JVM system property
 * ({@code -Dbase.url=...}, lower case with dots), then environment variable or {@code .env}
 * entry ({@code BASE_URL}), then the default. An invalid value fails fast at startup instead
 * of surfacing as a confusing test failure later.
 */
public final class Env {

    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    public static final String BASE_URL = url("BASE_URL", "https://www.saucedemo.com");
    public static final String API_URL = url("API_URL", "https://jsonplaceholder.typicode.com");
    /** Test pages of the Selenium project, for what SauceDemo does not have. */
    public static final String TEST_PAGES_URL = url("TEST_PAGES_URL", "https://www.selenium.dev/selenium/web");
    public static final String SAUCE_PASSWORD = required("SAUCE_PASSWORD", "secret_sauce");
    public static final Browser BROWSER = Browser.parse(get("BROWSER", "chrome"));

    /** Selenium Grid that runs the browsers; empty (the default) runs them on this machine. */
    public static final Optional<String> GRID_URL = Optional.ofNullable(get("GRID_URL", null)).map(value -> url("GRID_URL", value));
    /** Which Grid sessions keep their video. */
    public static final Video VIDEO = Video.parse(get("VIDEO", "failed"));
    /** The Grid records its virtual screen, where a headless browser shows nothing: headed there by default. */
    public static final boolean HEADLESS = Boolean.parseBoolean(get("HEADLESS", String.valueOf(GRID_URL.isEmpty())));

    /** Hermetic mode: the users API is answered by an in-process mock instead of the network. */
    public static final boolean MOCKS = strictBoolean("MOCKS", get("MOCKS", "false"));

    /** Writes the reference images of the visual checks instead of comparing with them. */
    public static final boolean UPDATE_BASELINES = strictBoolean("UPDATE_BASELINES", get("UPDATE_BASELINES", "false"));

    private Env() {
    }

    /** Parses {@code true}/{@code false} (case-insensitive); anything else fails fast. */
    public static boolean strictBoolean(String key, String value) {
        String normalized = value == null ? "" : value.trim();
        if ("true".equalsIgnoreCase(normalized)) {
            return true;
        }
        if ("false".equalsIgnoreCase(normalized)) {
            return false;
        }
        throw new IllegalStateException("Invalid environment: " + key + " must be true or false, got '" + value + "'");
    }

    /** Reads a key with the resolution order described above. */
    public static String get(String key, String fallback) {
        String property = System.getProperty(key.toLowerCase(Locale.ROOT).replace('_', '.'));
        if (property != null && !property.isBlank()) {
            return property.trim();
        }
        String fromEnv = DOTENV.get(key);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return fallback;
    }

    private static String required(String key, String fallback) {
        String value = get(key, fallback);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Invalid environment: " + key + " must not be empty");
        }
        return value;
    }

    private static String url(String key, String fallback) {
        String value = required(key, fallback).replaceAll("/+$", "");
        try {
            URI uri = URI.create(value);
            if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) {
                throw new IllegalArgumentException("scheme must be http or https");
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Invalid environment: " + key + " must be an http(s) URL, got '" + value + "'", e);
        }
        return value;
    }
}
