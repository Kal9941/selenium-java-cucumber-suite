package io.github.kal9941.saucedemo.driver;

import java.time.Duration;
import java.util.Set;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The browser tabs of one scenario: the one it started in and the ones opened later. */
public final class BrowserTabs {

    private static final Duration WAIT = Duration.ofSeconds(10);

    private final WebDriver driver;
    private final String first;

    public BrowserTabs(WebDriver driver) {
        this.driver = driver;
        this.first = driver.getWindowHandle();
    }

    /** Opens an empty tab and switches to it. */
    public void openNew() {
        driver.switchTo().newWindow(WindowType.TAB);
    }

    /** Runs an action that makes the page open a tab, and switches to that tab. */
    public void switchToTheOneOpenedBy(Runnable action) {
        Set<String> before = driver.getWindowHandles();
        action.run();
        String opened = new WebDriverWait(driver, WAIT)
                .withMessage("the page to open a new tab")
                .until(d -> d.getWindowHandles().stream().filter(handle -> !before.contains(handle)).findFirst().orElse(null));
        driver.switchTo().window(opened);
    }

    public void closeCurrent() {
        if (driver.getWindowHandle().equals(first)) {
            throw new IllegalStateException("The scenario is still in its first tab: closing it would end the session");
        }
        driver.close();
    }

    public void backToFirst() {
        driver.switchTo().window(first);
    }
}
