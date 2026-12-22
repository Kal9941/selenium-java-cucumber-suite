package io.github.kal9941.saucedemo.diagnostics;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.support.FileTrees;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Session label used to namespace diagnostic artifacts, so two runs on the same machine (two
 * terminals, two agents) never overwrite each other's {@code last-failure.*} files. Port of
 * {@code SESSION_LABEL} from cypress-enterprise-suite. Set it with {@code -Dsession.label=<topic>}
 * or {@code SESSION_LABEL=<topic>}; the default is unique per JVM.
 */
public final class Session {

    public static final Path REPORTS_DIR = Path.of("reports");
    private static final String LABEL = resolveLabel();
    /** Repetition number of the repetition harness ({@code -Prepeat}); 0 outside it. */
    private static volatile int repetition;

    private Session() {
    }

    private static String resolveLabel() {
        String raw = Env.get("SESSION_LABEL", "session-pid-" + ProcessHandle.current().pid());
        return raw.replaceAll("[^a-zA-Z0-9_-]", "-");
    }

    /** The label, suffixed with {@code -rNN} while the repetition harness runs repetition NN. */
    public static String label() {
        int current = repetition;
        return current > 0 ? LABEL + "-r%02d".formatted(current) : LABEL;
    }

    /** Sets the current repetition (1-based) of the repetition harness; 0 restores the plain label. */
    public static void setRepetition(int n) {
        repetition = Math.max(0, n);
    }

    /**
     * Deletes the {@code <prefix>rNN} folders of {@code parent}: a longer earlier run would leave
     * repetitions behind that this run never writes.
     */
    public static void clearRepetitions(Path parent, String prefix) {
        if (!Files.isDirectory(parent)) {
            return;
        }
        Pattern repetition = Pattern.compile(Pattern.quote(prefix) + "r\\d{2,}");
        List<Path> stale;
        try (Stream<Path> folders = Files.list(parent)) {
            stale = folders.filter(folder -> repetition.matcher(folder.getFileName().toString()).matches()).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        stale.forEach(FileTrees::delete);
    }

    public static Path failuresDir() {
        return REPORTS_DIR.resolve("failures").resolve(label());
    }

    public static Path traceDir() {
        return REPORTS_DIR.resolve("trace").resolve(label());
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
