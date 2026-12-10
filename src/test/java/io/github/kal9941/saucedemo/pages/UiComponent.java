package io.github.kal9941.saucedemo.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Foundation of every Page Object and page component: explicit-wait helpers and the locator policy.
 *
 * <p>Locator policy ({@code .agents/AGENTS.md} {@code [R-SEL]}): SauceDemo exposes {@code data-test}
 * attributes, so {@link #testId(String)} is the default strategy. Synchronization is explicit
 * waits only: implicit wait is zero and {@code Thread.sleep} is forbidden in pages and steps.
 */
public abstract class UiComponent {

    /** Explicit-wait budget for one element; stays below the page load timeout (15 s). */
    public static final Duration WAIT = Duration.ofSeconds(10);
    /** Short budget to confirm that something is gone, so a negative check does not stall. */
    private static final Duration GONE_WAIT = Duration.ofSeconds(3);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected UiComponent(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT);
    }

    public static By testId(String id) {
        return By.cssSelector("[data-test=\"" + id + "\"]");
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void type(By by, String text) {
        WebElement input = visible(by);
        input.clear();
        input.sendKeys(text);
    }

    protected String text(By by) {
        return visible(by).getText();
    }

    /** Text of every match; waits for at least one, and returns an empty list if none appears. */
    protected List<String> texts(By by) {
        try {
            return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by)).stream().map(WebElement::getText).toList();
        } catch (TimeoutException e) {
            return List.of();
        }
    }

    protected int count(By by) {
        return driver.findElements(by).size();
    }

    /** {@code true} once no element matching {@code by} is visible (absent or hidden). */
    protected boolean isGone(By by) {
        try {
            return new WebDriverWait(driver, GONE_WAIT).until(ExpectedConditions.invisibilityOfElementLocated(by));
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean isVisible(By by) {
        try {
            visible(by);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
