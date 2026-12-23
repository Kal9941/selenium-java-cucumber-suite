package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.Factories.CheckoutCustomer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Checkout step one: customer information form. */
public class CheckoutInfoPage extends BasePage {

    public static final By FIRST_NAME = testId("firstName");
    public static final By LAST_NAME = testId("lastName");
    public static final By POSTAL_CODE = testId("postalCode");
    public static final By CONTINUE_BUTTON = testId("continue");
    public static final By ERROR = testId("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/checkout-step-one.html";
    }

    public void waitUntilLoaded() {
        visible(CONTINUE_BUTTON);
    }

    /**
     * Fills only the provided fields ({@code null} = left empty), so each required-field rule can be
     * exercised in isolation, and confirms the form really holds them before returning.
     *
     * <p>Ported from the Playwright suite: there, WebKit cleared the first field filled right after
     * arrival ~7 ms later ({@code .agents/AGENTS.md} §4.1). Re-filling until the form holds every
     * value makes the scenario assert the validation rule, never that race.
     */
    public void fill(CheckoutCustomer customer) {
        Map<By, String> fields = new LinkedHashMap<>();
        fields.put(FIRST_NAME, customer.firstName());
        fields.put(LAST_NAME, customer.lastName());
        fields.put(POSTAL_CODE, customer.postalCode());
        fields.values().removeIf(Objects::isNull);

        wait.until(d -> {
            fields.forEach((by, value) -> {
                WebElement input = d.findElement(by);
                if (!value.equals(input.getDomProperty("value"))) {
                    input.clear();
                    input.sendKeys(value);
                }
            });
            return fields.entrySet().stream()
                    .allMatch(field -> field.getValue().equals(d.findElement(field.getKey()).getDomProperty("value")));
        });
    }

    /**
     * Types each provided field exactly once, with no re-fill loop and no submit. For users whose form
     * loses keystrokes on purpose, where {@link #fill} would wait forever for the values to stick.
     */
    public void typeOnce(CheckoutCustomer customer) {
        typeOnce(FIRST_NAME, customer.firstName());
        typeOnce(LAST_NAME, customer.lastName());
        typeOnce(POSTAL_CODE, customer.postalCode());
    }

    private void typeOnce(By by, String value) {
        if (value != null) {
            visible(by).sendKeys(value);
        }
    }

    /** DOM {@code value} of {@code firstName}, {@code lastName} or {@code postalCode}. */
    public String fieldValue(String testId) {
        return visible(testId(testId)).getDomProperty("value");
    }

    public void continueCheckout() {
        click(CONTINUE_BUTTON);
    }

    public void submit(CheckoutCustomer customer) {
        visible(FIRST_NAME);
        fill(customer);
        click(CONTINUE_BUTTON);
    }

    /**
     * Same form without the mouse. Continue gets the focus before Enter: pressed inside a field,
     * Enter cancels the checkout (measured app defect, {@code .agents/AGENTS.md} §4.1).
     */
    public void submitByKeyboard(CheckoutCustomer customer) {
        Keyboard keyboard = new Keyboard(driver);
        keyboard.typeInto(FIRST_NAME, customer.firstName());
        keyboard.typeInto(LAST_NAME, customer.lastName());
        keyboard.typeInto(POSTAL_CODE, customer.postalCode());
        keyboard.activate(CONTINUE_BUTTON);
    }

    public String errorMessage() {
        return text(ERROR);
    }
}
