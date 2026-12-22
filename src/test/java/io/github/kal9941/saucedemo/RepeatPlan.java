package io.github.kal9941.saucedemo;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

/**
 * What the repetition harness ({@link RepeatScenario}, {@code -Prepeat}, {@code ./run … --repeat N})
 * runs: one scenario or one feature, {@code times} times, one at a time. Pure, so its rules are
 * unit-tested without a browser.
 *
 * @param times       repetitions, at least 1
 * @param nameFilter  {@code cucumber.filter.name}, or {@code null}
 * @param features    {@code cucumber.features}, or {@code null}
 */
public record RepeatPlan(int times, String nameFilter, String features) {

    private static final String PLUGIN_KEY = "cucumber.plugin";

    public RepeatPlan {
        if (times < 1) {
            throw new IllegalArgumentException("--repeat needs a positive number of repetitions, got " + times);
        }
        if (isBlank(nameFilter) && isBlank(features)) {
            throw new IllegalArgumentException(
                    "--repeat needs a scenario title (-Dcucumber.filter.name) or a feature (-Dcucumber.features): never the whole suite");
        }
    }

    /** Reads {@code repeat}, {@code cucumber.filter.name} and {@code cucumber.features}. */
    public static RepeatPlan from(Map<String, String> props) {
        String raw = props.getOrDefault("repeat", "1").trim();
        int times;
        try {
            times = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("--repeat needs a number, got '" + raw + "'", e);
        }
        return new RepeatPlan(times, blankToNull(props.get("cucumber.filter.name")), blankToNull(props.get("cucumber.features")));
    }

    /** Folder of the Cucumber HTML and JUnit reports of repetition {@code n}. */
    public String reportDir(int n) {
        return "target/cucumber/r%02d".formatted(n);
    }

    /**
     * Launcher configuration of repetition {@code n}: the suite's own plugins with the HTML and
     * JUnit reports moved to {@link #reportDir(int)}, so a later green repetition never overwrites
     * a failed one's report, and no parallelism.
     */
    public Map<String, String> launcherConfig(int n) {
        Map<String, String> config = new LinkedHashMap<>();
        config.put(PLUGIN_KEY, pluginsFor(n));
        config.put("cucumber.execution.parallel.enabled", "false");
        if (nameFilter != null) {
            config.put("cucumber.filter.name", nameFilter);
        }
        if (features != null) {
            config.put("cucumber.features", features);
        }
        return config;
    }

    private String pluginsFor(int n) {
        String dir = reportDir(n);
        return Arrays.stream(suitePlugins().split(","))
                .map(String::trim)
                .filter(plugin -> !plugin.isEmpty())
                .map(plugin -> plugin.startsWith("html:") ? "html:" + dir + "/report.html"
                        : plugin.startsWith("junit:") ? "junit:" + dir + "/junit.xml" : plugin)
                .collect(Collectors.joining(", "));
    }

    /** The plugin list of {@code junit-platform.properties}: one source of truth for the plugins. */
    private static String suitePlugins() {
        Properties properties = new Properties();
        try (InputStream in = RepeatPlan.class.getClassLoader().getResourceAsStream("junit-platform.properties")) {
            if (in == null) {
                throw new IllegalStateException("junit-platform.properties is missing from the test classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty(PLUGIN_KEY, "");
    }

    /** The report {@code --report} opens: the first failed repetition, or the last one when all passed. */
    public String reportToOpen(List<Integer> failed) {
        return reportDir(failed.isEmpty() ? times : failed.getFirst()) + "/report.html";
    }

    /** Outcome of one repetition. */
    public enum Verdict { PASSED, FAILED, NO_MATCH, ENGINE_FAILED }

    /**
     * Judges one repetition by the tests that started: Cucumber counts the scenarios a name filter
     * later excludes as found, so "found" cannot tell an empty selection apart. Nothing started but
     * a failure reported (a feature that does not parse) is the engine failing, not an empty filter.
     */
    public static Verdict verdict(long testsStarted, long failures) {
        if (testsStarted == 0) {
            return failures > 0 ? Verdict.ENGINE_FAILED : Verdict.NO_MATCH;
        }
        return failures > 0 ? Verdict.FAILED : Verdict.PASSED;
    }

    /** {@code repeat 30: passed 28 · failed 2 → r07, r19}, then the failure log of each failed repetition. */
    public static String tally(int times, List<Integer> failed, IntFunction<String> failuresFolder) {
        StringBuilder text = new StringBuilder("repeat %d: passed %d · failed %d".formatted(times, times - failed.size(), failed.size()));
        if (failed.isEmpty()) {
            return text.toString();
        }
        text.append(" → ").append(failed.stream().map(n -> "r%02d".formatted(n)).collect(Collectors.joining(", ")));
        failed.forEach(n -> text.append("\n  r%02d: ".formatted(n)).append(failuresFolder.apply(n)).append("/last-failure.log"));
        return text.toString();
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String blankToNull(String text) {
        return isBlank(text) ? null : text.trim();
    }
}
