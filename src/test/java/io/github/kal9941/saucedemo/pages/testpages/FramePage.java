package io.github.kal9941.saucedemo.pages.testpages;

import java.util.function.Supplier;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** {@code iframes.html}: a heading and a frame with a form. */
public class FramePage extends TestPage {

    private static final By HEADING = By.id("iframe_page_heading");
    private static final By FRAME = By.id("iframe1");
    private static final By SUBMIT = By.id("submitButton");
    private static final By RESULT = By.id("greeting");

    public FramePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/iframes.html";
    }

    /** Runs one action inside the frame and always comes back to the page. */
    private <T> T inTheFrame(Supplier<T> action) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(FRAME));
        try {
            return action.get();
        } finally {
            driver.switchTo().defaultContent();
        }
    }

    public void submitTheFormInTheFrame() {
        inTheFrame(() -> {
            click(SUBMIT);
            return null;
        });
    }

    public String resultInTheFrame() {
        return inTheFrame(() -> text(RESULT));
    }

    public String heading() {
        return text(HEADING);
    }

    public boolean showsTheResultOutsideTheFrame() {
        return count(RESULT) > 0;
    }

    public boolean isStillOpen() {
        return currentUrl().endsWith(path());
    }
}
