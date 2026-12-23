package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.support.Money;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step two: order overview with item total, tax and grand total. */
public class CheckoutOverviewPage extends BasePage {

    public static final By ITEM_NAMES = testId("inventory-item-name");
    public static final By ITEM_TOTAL = testId("subtotal-label");
    public static final By TAX = testId("tax-label");
    public static final By TOTAL = testId("total-label");
    public static final By FINISH_BUTTON = testId("finish");

    public record OrderSummary(BigDecimal itemTotal, BigDecimal tax, BigDecimal total) {
    }

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/checkout-step-two.html";
    }

    public List<String> itemNames() {
        return texts(ITEM_NAMES);
    }

    public OrderSummary summary() {
        return new OrderSummary(Money.parse(text(ITEM_TOTAL)), Money.parse(text(TAX)), Money.parse(text(TOTAL)));
    }

    public void finish() {
        click(FINISH_BUTTON);
    }

    public void finishByKeyboard() {
        new Keyboard(driver).activate(FINISH_BUTTON);
    }
}
