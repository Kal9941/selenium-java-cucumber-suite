package io.github.kal9941.saucedemo.diagnostics;

import io.github.kal9941.saucedemo.config.Env;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Keeps secrets out of every report, trace and snapshot. */
public final class Sanitize {

    private static final Pattern PASSWORD_VALUE =
            Pattern.compile("(<input\\b[^>]*type=[\"']?password[\"']?[^>]*\\bvalue=)([\"'])[^\"']*\\2", Pattern.CASE_INSENSITIVE);

    private Sanitize() {
    }

    public static List<String> knownSecrets() {
        return List.of(Env.SAUCE_PASSWORD);
    }

    /** Replaces every known secret with {@code ***}. */
    public static String maskSecrets(String text) {
        if (text == null) {
            return null;
        }
        String masked = text;
        for (String secret : knownSecrets()) {
            if (secret != null && !secret.isEmpty()) {
                masked = masked.replace(secret, "***");
            }
        }
        return masked;
    }

    /** Masks known secrets and blanks the {@code value} of password inputs, whatever was typed. */
    public static String sanitizeHtml(String html) {
        if (html == null) {
            return null;
        }
        Matcher matcher = PASSWORD_VALUE.matcher(html);
        return maskSecrets(matcher.replaceAll("$1$2***$2"));
    }
}
