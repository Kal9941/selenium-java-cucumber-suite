package io.github.kal9941.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    public static final By USERNAME = testId("username");
    public static final By PASSWORD = testId("password");
    public static final By LOGIN_BUTTON = testId("login-button");
    public static final By ERROR = testId("error");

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

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean loginButtonIsVisible() {
        return isVisible(LOGIN_BUTTON);
    }
}
