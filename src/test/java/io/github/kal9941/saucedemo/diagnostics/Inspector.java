package io.github.kal9941.saucedemo.diagnostics;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Element inspection without DevTools and without forcing artificial failures
 * ({@code .agents/AGENTS.md} §1.7 {@code [R-TOOLS]}). Diagnostic only: an inspector call is never
 * left in a committed step definition.
 */
public class Inspector {

    private final WebDriver driver;
    private final FailureArtifacts.Attacher attacher;

    public Inspector(WebDriver driver, FailureArtifacts.Attacher attacher) {
        this.driver = driver;
        this.attacher = attacher;
    }

    /** Prints the probe of every match (data-test, size, visibility, hidden reasons, covering element) and attaches it. */
    public Map<String, Object> element(By by, String label) {
        Map<String, Object> probe = DomProbe.locator(driver, by.toString(), by);
        String json = Json.pretty(probe);
        System.out.println("\n🔎 inspect " + label + " → " + by + "\n" + json);
        attacher.attach(json.getBytes(StandardCharsets.UTF_8), "application/json", "inspect-" + label + ".json");
        return probe;
    }

    /** Full sanitized document in {@code reports/snapshots/snapshot_<ts>_<id>.html}. */
    public Path snapshot(String id) {
        Path file = Session.snapshotsDir().resolve("snapshot_" + Session.timestamp() + "_" + Session.slugify(id, 60) + ".html");
        Json.write(file, Sanitize.sanitizeHtml(driver.getPageSource()));
        System.out.println("📸 snapshot → " + file);
        return file;
    }

    /** outerHTML of one component in {@code reports/snapshots/element_<ts>_<id>.html}. */
    public Path html(By by, String id) {
        String html = driver.findElement(by).getDomProperty("outerHTML");
        Path file = Session.snapshotsDir().resolve("element_" + Session.timestamp() + "_" + Session.slugify(id, 60) + ".html");
        Json.write(file, Sanitize.sanitizeHtml(html));
        System.out.println("🧩 element html → " + file);
        return file;
    }
}
