package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Baselines;
import io.github.kal9941.saucedemo.support.ImageDiff;
import io.github.kal9941.saucedemo.support.Images;
import java.awt.image.BufferedImage;
import java.util.function.DoublePredicate;

/** Comparison of a page with its reference image. */
public class VisualSteps {

    /**
     * Share of different pixels still accepted. Measured on 2026-12-23: at most 0.035 % between
     * Windows and Linux, at least 0.97 % for the visual user ({@code .agents/AGENTS.md} §4.2).
     */
    private static final double TOLERANCE = 0.002;
    /** Taller than both pages, so no scroll bar takes part of the width. */
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 1200;

    private final UiSession ui;

    public VisualSteps(UiSession ui) {
        this.ui = ui;
    }

    @Given("the screen has the size of the reference images")
    public void theScreenHasTheSizeOfTheReferenceImages() {
        ui.browser().setViewport(WIDTH, HEIGHT);
    }

    @Then("the {word} page looks like its reference image")
    public void thePageLooksLikeItsReferenceImage(String page) {
        BufferedImage actual = capture();
        if (Env.UPDATE_BASELINES) {
            Baselines.write(Env.BROWSER, page, actual);
            return;
        }
        assertThat(differentPixels(page, actual, share -> share <= TOLERANCE)).as("share of different pixels, %s page", page).isLessThanOrEqualTo(TOLERANCE);
    }

    @Then("the {word} page does not look like its reference image")
    public void thePageDoesNotLookLikeItsReferenceImage(String page) {
        assertThat(differentPixels(page, capture(), share -> share > TOLERANCE)).as("share of different pixels, %s page", page).isGreaterThan(TOLERANCE);
    }

    /** Attaches the images only when the share is not the expected one: they would weigh on the published report. */
    private double differentPixels(String page, BufferedImage actual, DoublePredicate asExpected) {
        BufferedImage expected = Baselines.read(Env.BROWSER, page);
        ImageDiff diff = ImageDiff.between(expected, actual);
        if (!asExpected.test(diff.differentPixels())) {
            ui.attach(Images.toPng(expected), "image/png", "expected.png");
            ui.attach(Images.toPng(actual), "image/png", "actual.png");
            ui.attach(Images.toPng(diff.picture()), "image/png", "difference.png");
        }
        return diff.differentPixels();
    }

    /** The page above the footer, which shows the current year. */
    private BufferedImage capture() {
        ui.footer().waitUntilThePageIsDrawn();
        BufferedImage page = Images.fromPng(ui.browser().capturePage());
        return page.getSubimage(0, 0, page.getWidth(), ui.footer().top());
    }
}
