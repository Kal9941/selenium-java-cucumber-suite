package io.github.kal9941.saucedemo.data;

import io.github.kal9941.saucedemo.config.Browser;
import io.github.kal9941.saucedemo.support.Images;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reference images of the visual checks, one per page and browser, valid on Windows and Linux. */
public final class Baselines {

    private static final Path FOLDER = Path.of("src", "test", "resources", "baselines");

    private Baselines() {
    }

    public static BufferedImage read(Browser browser, String page) {
        Path file = file(browser, page);
        if (!Files.exists(file)) {
            throw new IllegalStateException("No reference image " + file + ": record it with -Dupdate.baselines=true");
        }
        try {
            return Images.fromPng(Files.readAllBytes(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void write(Browser browser, String page, BufferedImage image) {
        Path file = file(browser, page);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, Images.toPng(image));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Path file(Browser browser, String page) {
        return FOLDER.resolve(browser.label()).resolve(page + ".png");
    }
}
