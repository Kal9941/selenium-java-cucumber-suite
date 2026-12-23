package io.github.kal9941.saucedemo.pages.testpages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** {@code mouse_interaction.html}: reports the mouse gesture it received. */
public class MousePage extends TestPage {

    private static final By BOX = By.id("draggable");
    private static final By TARGET = By.id("droppable");
    private static final By DROP_STATUS = By.id("drop-status");
    private static final By CLICK_FIELD = By.id("clickable");
    private static final By CLICK_STATUS = By.id("click-status");

    public MousePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/mouse_interaction.html";
    }

    /** jQuery UI makes the box draggable only after the page is ready. */
    @Override
    public void open() {
        super.open();
        wait.until(ExpectedConditions.attributeContains(BOX, "class", "ui-draggable"));
        wait.until(ExpectedConditions.attributeContains(TARGET, "class", "ui-droppable"));
    }

    public void dragTheBoxToTheTarget() {
        new Actions(driver).dragAndDrop(visible(BOX), visible(TARGET)).perform();
    }

    /** What the page says about the drop; empty before one. */
    public String dropStatus() {
        return driver.findElement(DROP_STATUS).getText().trim();
    }

    public boolean theBoxOverlapsTheTarget() {
        Rectangle box = visible(BOX).getRect();
        Rectangle target = visible(TARGET).getRect();
        return box.x < target.x + target.width && target.x < box.x + box.width
                && box.y < target.y + target.height && target.y < box.y + box.height;
    }

    public void rightClickTheField() {
        new Actions(driver).contextClick(visible(CLICK_FIELD)).perform();
    }

    public void closeTheContextMenu() {
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
    }

    public void doubleClickTheField() {
        new Actions(driver).doubleClick(visible(CLICK_FIELD)).perform();
    }

    public String clickStatus() {
        return text(CLICK_STATUS);
    }
}
