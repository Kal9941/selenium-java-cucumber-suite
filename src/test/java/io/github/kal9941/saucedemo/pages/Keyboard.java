package io.github.kal9941.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * Operates a page the way a person without a mouse does: Tab moves the focus and the keys go to
 * whatever holds it. Nothing here clicks or focuses an element by script, so an element that Tab
 * cannot reach fails the scenario.
 */
class Keyboard extends UiComponent {

    /** More than one full Tab cycle of the longest page (the inventory, 24 stops). */
    private static final int MAX_TABS = 40;

    Keyboard(WebDriver driver) {
        super(driver);
    }

    /** Presses Tab until the element has the focus. */
    void tabTo(By by) {
        visible(by);
        for (int pressed = 0; pressed < MAX_TABS; pressed++) {
            press(Keys.TAB);
            if (driver.switchTo().activeElement().equals(driver.findElement(by))) {
                return;
            }
        }
        throw new AssertionError("Tab never reached " + by + " in " + MAX_TABS + " presses");
    }

    void typeInto(By by, String text) {
        tabTo(by);
        press(text);
    }

    /** Moves the focus to the element and presses Enter on it. */
    void activate(By by) {
        tabTo(by);
        press(Keys.ENTER);
    }

    private void press(CharSequence keys) {
        new Actions(driver).sendKeys(keys).perform();
    }
}
