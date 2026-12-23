package io.github.kal9941.saucedemo.driver;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.support.FileTrees;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.openqa.selenium.HasDownloads;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.bidi.browser.DownloadBehavior;
import org.openqa.selenium.bidi.browser.SetDownloadBehaviorParameters;
import org.openqa.selenium.bidi.module.Browser;

/**
 * The files one scenario downloads. A local browser saves them in a folder of the scenario, set
 * through WebDriver BiDi; on the Selenium Grid they stay in the node and are fetched from it.
 */
public final class Downloads implements AutoCloseable {

    private final WebDriver driver;
    private final Path folder;
    private final boolean onGrid = Env.GRID_URL.isPresent();

    /** Start before the first download: files of an earlier one are not seen. */
    public Downloads(WebDriver driver) {
        this.driver = driver;
        try {
            this.folder = Files.createTempDirectory("saucedemo-downloads-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (!onGrid) {
            new Browser(driver).setDownloadBehavior(new SetDownloadBehaviorParameters(DownloadBehavior.allowed(folder)));
        }
    }

    /** Names of the files, including the temporary ones of a download still running. */
    public List<String> names() {
        if (onGrid) {
            return ((HasDownloads) driver).getDownloadedFiles().stream().map(HasDownloads.DownloadedFile::getName).toList();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(file -> file.getFileName().toString()).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public byte[] content(String name) {
        try {
            if (onGrid) {
                Files.deleteIfExists(folder.resolve(name));
                ((HasDownloads) driver).downloadFile(name, folder);
            }
            return Files.readAllBytes(folder.resolve(name));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Call after the browser is closed: until then it may hold the files open. */
    @Override
    public void close() {
        FileTrees.delete(folder);
    }
}
