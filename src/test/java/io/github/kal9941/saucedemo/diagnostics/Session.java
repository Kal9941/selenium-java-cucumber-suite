package io.github.kal9941.saucedemo.diagnostics;

import io.github.kal9941.saucedemo.config.Env;
import java.nio.file.Path;
import java.time.Instant;

/**
 * Session label used to namespace diagnostic artifacts, so two runs on the same machine (two
 * terminals, two agents) never overwrite each other's {@code last-failure.*} files. Port of
 * {@code SESSION_LABEL} from cypress-enterprise-suite. Set it with {@code -Dsession.label=<topic>}
 * or {@code SESSION_LABEL=<topic>}; the default is unique per JVM.
 */
public final class Session {

    public static final Path REPORTS_DIR = Path.of("reports");
    private static final String LABEL = resolveLabel();

    private Session() {
    }

    private static String resolveLabel() {
        String raw = Env.get("SESSION_LABEL", "session-pid-" + ProcessHandle.current().pid());
        return raw.replaceAll("[^a-zA-Z0-9_-]", "-");
    }

    public static String label() {
        return LABEL;
    }

    public static Path failuresDir() {
        return REPORTS_DIR.resolve("failures").resolve(LABEL);
    }

    public static Path traceDir() {
        return REPORTS_DIR.resolve("trace").resolve(LABEL);
    }

    public static Path snapshotsDir() {
        return REPORTS_DIR.resolve("snapshots");
    }

    /** File-system-safe slug for a scenario title or identifier. */
    public static String slugify(String text, int max) {
        String slug = text.replaceAll("[^a-zA-Z0-9]+", "-").replaceAll("^-+|-+$", "");
        return slug.length() > max ? slug.substring(0, max) : slug;
    }

    public static String timestamp() {
        return Instant.now().toString().replaceAll("[:.]", "-");
    }
}
