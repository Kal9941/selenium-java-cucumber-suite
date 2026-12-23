package io.github.kal9941.saucedemo.config;

import java.util.Arrays;
import java.util.Locale;

/** Which Selenium Grid sessions keep their video. */
public enum Video {
    /** Record every session and discard the video of the ones that pass. */
    FAILED,
    ALL,
    OFF;

    /** Accepts the names used on the command line ({@code failed}, {@code all}, {@code off}). */
    public static Video parse(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Invalid environment: VIDEO must be one of "
                    + Arrays.toString(values()).toLowerCase(Locale.ROOT) + ", got '" + name + "'", e);
        }
    }
}
