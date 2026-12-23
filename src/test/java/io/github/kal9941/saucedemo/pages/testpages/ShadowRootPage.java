package io.github.kal9941.saucedemo.pages.testpages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** {@code shadowRootPage.html}: a custom element whose checkbox lives in its shadow root. */
public class ShadowRootPage extends TestPage {

    private static final By HOST = By.tagName("custom-checkbox-element");
    private static final By CHECKBOX = By.cssSelector("input[type=\"checkbox\"]");

    public ShadowRootPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/shadowRootPage.html";
    }

    private WebElement checkbox() {
        return visible(HOST).getShadowRoot().findElement(CHECKBOX);
    }

    /** Checkboxes an ordinary search of the document finds. */
    public int checkboxesInTheDocument() {
        visible(HOST);
        return count(CHECKBOX);
    }

    public void tick() {
        checkbox().click();
    }

    public boolean isTicked() {
        return checkbox().isSelected();
    }
}
