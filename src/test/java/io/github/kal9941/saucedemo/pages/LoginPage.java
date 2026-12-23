package io.github.kal9941.saucedemo.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    public static final By USERNAME = testId("username");
    public static final By PASSWORD = testId("password");
    public static final By LOGIN_BUTTON = testId("login-button");
    public static final By ERROR = testId("error");
    private static final By INVENTORY_LIST = testId("inventory-list");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/";
    }

    /** Fills only the fields that were provided ({@code null} = left empty), then submits. */
    public void login(String username, String password) {
        if (username != null) {
            type(USERNAME, username);
        }
        if (password != null) {
            type(PASSWORD, password);
        }
        click(LOGIN_BUTTON);
    }

    /** Same login without the mouse: Tab to each field, Enter on the button. */
    public void loginByKeyboard(String username, String password) {
        Keyboard keyboard = new Keyboard(driver);
        keyboard.typeInto(USERNAME, username);
        keyboard.typeInto(PASSWORD, password);
        keyboard.activate(LOGIN_BUTTON);
    }

    /**
     * Fills the credentials, clicks Login and measures the time until the inventory list is visible.
     * The timer starts at the click, so typing time is not part of the measurement.
     */
    public Duration loginAndWaitForInventory(String username, String password, Duration budget) {
        type(USERNAME, username);
        type(PASSWORD, password);
        long start = System.nanoTime();
        click(LOGIN_BUTTON);
        new WebDriverWait(driver, budget).until(ExpectedConditions.visibilityOfElementLocated(INVENTORY_LIST));
        return Duration.ofNanos(System.nanoTime() - start);
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean loginButtonIsVisible() {
        return isVisible(LOGIN_BUTTON);
    }
}
