package io.github.kal9941.saucedemo.diagnostics;

import io.cucumber.java.Scenario;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Identity of a scenario in reports, following {@code [R-TEST-ID]}:
 * {@code <file> › <Feature> › <Scenario> [<project>]}, where project is the browser or {@code api}.
 */
public record ScenarioRef(String id, String resource, String feature, String name, int line, String project) {

    private static final Pattern FEATURE_LINE = Pattern.compile("^\\s*Feature:\\s*(.+)$", Pattern.MULTILINE);
    private static final Map<URI, String> FEATURE_NAMES = new ConcurrentHashMap<>();

    public static ScenarioRef of(Scenario scenario, String project) {
        URI uri = scenario.getUri();
        String resource = uri.getSchemeSpecificPart().replaceFirst("^.*?(features/)", "$1");
        return new ScenarioRef(scenario.getId(), resource, featureName(uri), scenario.getName(), scenario.getLine(), project);
    }

    /** File name only, e.g. {@code login.feature}. */
    public String file() {
        return resource.substring(resource.lastIndexOf('/') + 1);
    }

    /** Path a reader can open, e.g. {@code src/test/resources/features/ui/login.feature:12}. */
    public String location() {
        return "src/test/resources/" + resource + ":" + line;
    }

    public String testId() {
        return file() + " › " + feature + " › " + name + " [" + project + "]";
    }

    /** Unique, file-system-safe name for this scenario's artifacts. */
    public String slug() {
        return Session.slugify(file().replace(".feature", "") + "-" + name, 80) + "-L" + line + "-" + project;
    }

    /** Cucumber's Scenario API has no feature name: read it from the feature file once. */
    private static String featureName(URI uri) {
        return FEATURE_NAMES.computeIfAbsent(uri, key -> {
            String source = readSource(key);
            Matcher matcher = FEATURE_LINE.matcher(source);
            return matcher.find() ? matcher.group(1).trim() : "?";
        });
    }

    private static String readSource(URI uri) {
        try {
            if ("classpath".equals(uri.getScheme())) {
                try (InputStream in = ScenarioRef.class.getResourceAsStream("/" + uri.getSchemeSpecificPart().replaceFirst("^/", ""))) {
                    return in == null ? "" : new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
            return Files.readString(Path.of(uri), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }
}
