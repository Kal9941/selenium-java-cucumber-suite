package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.SocialNetwork;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/** Shared app footer with the social network links, present on every authenticated page. */
public class FooterComponent extends UiComponent {

    public static final By FOOTER = testId("footer");

    public FooterComponent(WebDriver driver) {
        super(driver);
    }

    private static By link(SocialNetwork network) {
        return testId("social-" + network.slug());
    }

    public String linkAddress(SocialNetwork network) {
        return visible(link(network)).getDomAttribute("href");
    }

    public void openLink(SocialNetwork network) {
        click(link(network));
    }

    /** Where the footer starts, in pixels from the top of the page. */
    public int top() {
        return visible(FOOTER).getRect().getY();
    }

    /** Waits for the fonts and images of the whole page, which load after its elements are visible. */
    public void waitUntilThePageIsDrawn() {
        visible(FOOTER);
        wait.until(page -> ((JavascriptExecutor) page).executeScript(
                "return document.fonts.status === 'loaded' && Array.from(document.images).every(image => image.complete);").equals(true));
    }

    /**
     * Turns the mouse wheel by the distance to the footer. Not {@code scrollToElement}: Firefox
     * rejects it for an element outside the viewport ({@code MoveTargetOutOfBoundsException}).
     */
    public void scrollToWithTheWheel() {
        new Actions(driver).scrollByAmount(0, visible(FOOTER).getRect().getY()).perform();
    }

    /** Whether the whole footer is inside the visible part of the page. */
    public boolean isInView() {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript(
                "var r = arguments[0].getBoundingClientRect();"
                        + "return r.top >= 0 && Math.floor(r.bottom) <= window.innerHeight;", visible(FOOTER)));
    }
}
