package io.github.kal9941.saucedemo.pages.testpages;

import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.pages.BasePage;
import org.openqa.selenium.WebDriver;

/**
 * One of the Selenium project's own test pages, for what SauceDemo does not have (frames, shadow DOM,
 * files...). They have no {@code data-test}: locators use the id, then the field name, and the tag
 * only for a custom element ({@code [R-SEL]} exception).
 */
abstract class TestPage extends BasePage {

    TestPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public void open() {
        driver.get(Env.TEST_PAGES_URL + path());
    }
}
