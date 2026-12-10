package io.github.kal9941.saucedemo.data;

import java.util.Map;

/**
 * Hostile login inputs. They live here, not in the feature file, because Gherkin trims table
 * cells (a whitespace-only value would become empty) and a 1,000-character cell is unreadable.
 */
public final class SecurityPayloads {

    private static final Map<String, String> PAYLOADS = Map.of(
            "special characters", "!@#$%^&*()_+-=[]{}|;:,.<>?",
            "SQL injection", "' OR '1'='1",
            "XSS script tag", "<script>alert('XSS')</script>",
            "oversized input (1,000 chars)", "a".repeat(1_000),
            "whitespace only", "     ");

    private SecurityPayloads() {
    }

    public static String byName(String name) {
        String value = PAYLOADS.get(name);
        if (value == null) {
            throw new IllegalArgumentException("Unknown security payload '" + name + "'; known: " + PAYLOADS.keySet());
        }
        return value;
    }
}
