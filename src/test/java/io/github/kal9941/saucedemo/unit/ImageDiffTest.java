package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.support.ImageDiff;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The visual checks are only as good as this comparison: it must ignore smoothing and see real changes. */
class ImageDiffTest {

    private static BufferedImage image(int width, int height, Color color) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(color);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        return image;
    }

    @Test
    @DisplayName("Should find no difference in equal images")
    void shouldFindNoDifferenceInEqualImages() {
        assertThat(ImageDiff.between(image(10, 10, Color.WHITE), image(10, 10, Color.WHITE)).differentPixels()).isZero();
    }

    @Test
    @DisplayName("Should ignore a small change of color")
    void shouldIgnoreASmallChangeOfColor() {
        assertThat(ImageDiff.between(image(10, 10, Color.WHITE), image(10, 10, new Color(155, 155, 155))).differentPixels()).isZero();
    }

    @Test
    @DisplayName("Should count and mark the pixels that changed in a single channel")
    void shouldCountAndMarkThePixelsThatChanged() {
        BufferedImage actual = image(10, 10, Color.WHITE);
        actual.setRGB(3, 4, new Color(255, 154, 255).getRGB());

        ImageDiff diff = ImageDiff.between(image(10, 10, Color.WHITE), actual);

        assertThat(diff.differentPixels()).isEqualTo(0.01);
        assertThat(new Color(diff.picture().getRGB(3, 4))).isEqualTo(Color.RED);
        assertThat(new Color(diff.picture().getRGB(4, 3))).isEqualTo(Color.WHITE);
    }

    @Test
    @DisplayName("Should count what only one of the images has as different")
    void shouldCountWhatOnlyOneOfTheImagesHas() {
        assertThat(ImageDiff.between(image(10, 10, Color.WHITE), image(10, 8, Color.WHITE)).differentPixels()).isEqualTo(0.2);
        assertThat(ImageDiff.between(image(8, 10, Color.WHITE), image(10, 10, Color.WHITE)).differentPixels()).isEqualTo(0.2);
    }
}
