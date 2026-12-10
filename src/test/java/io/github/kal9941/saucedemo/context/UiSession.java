package io.github.kal9941.saucedemo.context;

import io.cucumber.java.Scenario;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.diagnostics.BrowserEventRecorder;
import io.github.kal9941.saucedemo.diagnostics.Inspector;
import io.github.kal9941.saucedemo.driver.DriverFactory;
import io.github.kal9941.saucedemo.pages.CartPage;
import io.github.kal9941.saucedemo.pages.CheckoutCompletePage;
import io.github.kal9941.saucedemo.pages.CheckoutInfoPage;
import io.github.kal9941.saucedemo.pages.CheckoutOverviewPage;
import io.github.kal9941.saucedemo.pages.HeaderComponent;
import io.github.kal9941.saucedemo.pages.InventoryPage;
import io.github.kal9941.saucedemo.pages.LoginPage;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.WebDriver;

/**
 * Browser state of one scenario. PicoContainer creates one instance per scenario and injects it
 * into every step class and hook, so parallel scenarios never share a driver or a page object.
 * Each scenario gets its own browser (Playwright's fresh context): no cookie or cart leaks
 * between scenarios.
 */
public class UiSession {

    private WebDriver driver;
    private BrowserEventRecorder recorder;
    private Scenario scenario;
    private final List<Product> cart = new ArrayList<>();

    public void start(Scenario scenario) {
        this.scenario = scenario;
        this.driver = DriverFactory.create(Env.BROWSER, Env.HEADLESS);
        this.recorder = BrowserEventRecorder.start(driver);
    }

    public boolean isStarted() {
        return driver != null;
    }

    public WebDriver driver() {
        if (driver == null) {
            throw new IllegalStateException("No browser in this scenario: tag the feature or scenario with @ui");
        }
        return driver;
    }

    public BrowserEventRecorder recorder() {
        return recorder;
    }

    public void quit() {
        if (recorder != null) {
            recorder.close();
        }
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    /** Products the scenario put in the cart, in order: the oracle for cart and checkout checks. */
    public List<Product> cart() {
        return cart;
    }

    public Inspector inspector() {
        return new Inspector(driver(), scenario::attach);
    }

    public LoginPage login() {
        return new LoginPage(driver());
    }

    public InventoryPage inventory() {
        return new InventoryPage(driver());
    }

    public HeaderComponent header() {
        return new HeaderComponent(driver());
    }

    public CartPage cartPage() {
        return new CartPage(driver());
    }

    public CheckoutInfoPage checkoutInfo() {
        return new CheckoutInfoPage(driver());
    }

    public CheckoutOverviewPage checkoutOverview() {
        return new CheckoutOverviewPage(driver());
    }

    public CheckoutCompletePage checkoutComplete() {
        return new CheckoutCompletePage(driver());
    }
}
