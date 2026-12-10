package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.config.Env;
import org.openqa.selenium.WebDriver;

/** A routable page: a {@link UiComponent} with its own path under {@code Env.BASE_URL}. */
public abstract class BasePage extends UiComponent {

    protected BasePage(WebDriver driver) {
        super(driver);
    }

    /** Path of the page, relative to {@code Env.BASE_URL}. */
    protected abstract String path();

    public void open() {
        driver.get(Env.BASE_URL + path());
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
