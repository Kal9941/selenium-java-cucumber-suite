package io.github.kal9941.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout confirmation page. */
public class CheckoutCompletePage extends BasePage {

    public static final By COMPLETE_HEADER = testId("complete-header");
    public static final By BACK_HOME_BUTTON = testId("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/checkout-complete.html";
    }

    public String confirmation() {
        return text(COMPLETE_HEADER);
    }

    public boolean confirmationIsShown() {
        return isVisible(COMPLETE_HEADER);
    }
}
