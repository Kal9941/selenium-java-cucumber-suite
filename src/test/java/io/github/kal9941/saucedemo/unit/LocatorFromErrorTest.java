package io.github.kal9941.saucedemo.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.kal9941.saucedemo.diagnostics.LocatorFromError;
import io.github.kal9941.saucedemo.diagnostics.LocatorFromError.Located;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

/** The three locator shapes Selenium 4.54 prints in its errors (real messages, Chrome 158). */
class LocatorFromErrorTest {

    private static final By ERROR_BANNER = By.cssSelector("[data-test=\"does-not-exist\"]");

    @Test
    @DisplayName("Should parse the locator of an explicit wait and of its NoSuchElement cause once")
    void shouldParseExplicitWaitOnce() {
        String message = "org.openqa.selenium.TimeoutException: Expected condition failed: waiting for visibility of element found by "
                + "By.cssSelector: [data-test=\"does-not-exist\"], but... org.openqa.selenium.NoSuchElementException: no such element: "
                + "Unable to locate element: {\"method\":\"css selector\",\"selector\":\"[data-test=\"does-not-exist\"]\"}.\n"
                + "(tried for 2 seconds with 500 milliseconds interval)";

        assertThat(LocatorFromError.parse(message)).extracting(Located::by).containsExactly(ERROR_BANNER);
    }

    @Test
    @DisplayName("Should parse an unescaped W3C selector from NoSuchElementException")
    void shouldParseW3cSelector() {
        String message = "org.openqa.selenium.NoSuchElementException: no such element: Unable to locate element: "
                + "{\"method\":\"css selector\",\"selector\":\"[data-test=\"nope\"]\"}";

        assertThat(LocatorFromError.parse(message)).extracting(Located::by).containsExactly(By.cssSelector("[data-test=\"nope\"]"));
    }

    @Test
    @DisplayName("Should parse the element reference of stale / not interactable / intercepted errors")
    void shouldParseElementReference() {
        String message = "org.openqa.selenium.ElementNotInteractableException: element not interactable\n"
                + "Element: [[ChromeDriver: chrome on windows (2d18124857)] -> css selector: [data-test=\"logout-sidebar-link\"]]";

        assertThat(LocatorFromError.parse(message)).extracting(Located::by)
                .containsExactly(By.cssSelector("[data-test=\"logout-sidebar-link\"]"));
    }

    @Test
    @DisplayName("Should return nothing when the error quotes no locator")
    void shouldReturnNothingWithoutLocator() {
        assertThat(LocatorFromError.parse("org.openqa.selenium.TimeoutException: Expected condition failed: waiting for Lambda@1811555e")).isEmpty();
    }
}
