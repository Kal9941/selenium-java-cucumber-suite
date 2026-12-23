package io.github.kal9941.saucedemo.support;

import java.awt.image.BufferedImage;

/**
 * How much two images differ. A pixel counts as different only when one of its color channels
 * changes a lot: the smoothing of the letters is not the same on Windows and on Linux.
 *
 * @param differentPixels share of different pixels, from 0 to 1; what only one of the images has counts as different
 * @param picture         the expected image, faded, with the different pixels in red
 */
public record ImageDiff(double differentPixels, BufferedImage picture) {

    /** Out of 255. Measured on 2026-12-23: text smoothing stays below it, a moved or replaced element does not. */
    static final int CHANNEL_TOLERANCE = 100;
    private static final int RED = 0xFF0000;

    public static ImageDiff between(BufferedImage expected, BufferedImage actual) {
        int width = Math.max(expected.getWidth(), actual.getWidth());
        int height = Math.max(expected.getHeight(), actual.getHeight());
        BufferedImage picture = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        long different = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                boolean same = has(expected, x, y) && has(actual, x, y) && isClose(expected.getRGB(x, y), actual.getRGB(x, y));
                picture.setRGB(x, y, same ? faded(expected.getRGB(x, y)) : RED);
                different += same ? 0 : 1;
            }
        }
        return new ImageDiff((double) different / ((long) width * height), picture);
    }

    private static boolean has(BufferedImage image, int x, int y) {
        return x < image.getWidth() && y < image.getHeight();
    }

    private static boolean isClose(int expected, int actual) {
        for (int shift = 0; shift <= 16; shift += 8) {
            if (Math.abs((expected >> shift & 0xFF) - (actual >> shift & 0xFF)) > CHANNEL_TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    private static int faded(int rgb) {
        int faded = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            faded |= (255 - (255 - (rgb >> shift & 0xFF)) / 4) << shift;
        }
        return faded;
    }
}
