package io.github.kal9941.saucedemo.context;

import io.cucumber.java.Scenario;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.diagnostics.BrowserEventRecorder;
import io.github.kal9941.saucedemo.diagnostics.CommandLog;
import io.github.kal9941.saucedemo.diagnostics.DialogSpy;
import io.github.kal9941.saucedemo.diagnostics.Inspector;
import io.github.kal9941.saucedemo.driver.BrowserControl;
import io.github.kal9941.saucedemo.driver.BrowserTabs;
import io.github.kal9941.saucedemo.driver.Downloads;
import io.github.kal9941.saucedemo.driver.DriverFactory;
import io.github.kal9941.saucedemo.pages.CartPage;
import io.github.kal9941.saucedemo.pages.CheckoutCompletePage;
import io.github.kal9941.saucedemo.pages.CheckoutInfoPage;
import io.github.kal9941.saucedemo.pages.CheckoutOverviewPage;
import io.github.kal9941.saucedemo.pages.FooterComponent;
import io.github.kal9941.saucedemo.pages.HeaderComponent;
import io.github.kal9941.saucedemo.pages.InventoryPage;
import io.github.kal9941.saucedemo.pages.LoginPage;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.events.EventFiringDecorator;

/**
 * Browser state of one scenario. PicoContainer creates one instance per scenario and injects it
 * into every step class and hook, so parallel scenarios never share a driver or a page object.
 * Each scenario gets its own browser (Playwright's fresh context): no cookie or cart leaks
 * between scenarios.
 */
public class UiSession {

    private WebDriver raw;
    private WebDriver driver;
    private CommandLog commands;
    private BrowserEventRecorder recorder;
    private BrowserControl browser;
    private BrowserTabs tabs;
    private Downloads downloads;
    private DialogSpy dialogSpy;
    private Scenario scenario;
    private final List<Product> cart = new ArrayList<>();

    public void start(Scenario scenario) {
        this.scenario = scenario;
        this.raw = DriverFactory.create(Env.BROWSER, Env.HEADLESS, scenario.getName());
        this.recorder = BrowserEventRecorder.start(raw);
        // Every command the scenario sends goes through the decorator into its own command log;
        // diagnostics use the raw driver so they never show up in it (P1-03).
        this.commands = new CommandLog();
        this.driver = new EventFiringDecorator<>(WebDriver.class, commands).decorate(raw);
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

    /** The undecorated driver, for diagnostics only: its commands are not logged. */
    public WebDriver rawDriver() {
        driver();
        return raw;
    }

    /** Every WebDriver command this scenario sent, shown when it fails. */
    public CommandLog commands() {
        return commands;
    }

    public BrowserEventRecorder recorder() {
        return recorder;
    }

    /** Network faults, viewport and print of this scenario's browser, through WebDriver BiDi. */
    public BrowserControl browser() {
        if (browser == null) {
            browser = new BrowserControl(rawDriver());
        }
        return browser;
    }

    /** The tabs of this scenario; the current one counts as the first when this is first called. */
    public BrowserTabs tabs() {
        if (tabs == null) {
            tabs = new BrowserTabs(driver());
        }
        return tabs;
    }

    /** The files this scenario downloads; call it before the first download. */
    public Downloads downloads() {
        if (downloads == null) {
            downloads = new Downloads(rawDriver());
        }
        return downloads;
    }

    /** Starts recording the JavaScript dialogs of the current page and of every later one. */
    public void recordDialogs() {
        if (dialogSpy == null) {
            dialogSpy = new DialogSpy(rawDriver());
        }
    }

    /** Dialogs opened since {@link #recordDialogs()}. */
    public List<String> dialogs() {
        if (dialogSpy == null) {
            throw new IllegalStateException("Nothing records the dialogs: start with 'any JavaScript dialog on the page is being recorded'");
        }
        return dialogSpy.dialogs();
    }

    public void attach(byte[] content, String mediaType, String name) {
        scenario.attach(content, mediaType, name);
    }

    public void quit() {
        if (dialogSpy != null) {
            dialogSpy.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (recorder != null) {
            recorder.close();
        }
        if (raw != null) {
            raw.quit();
            raw = null;
            driver = null;
        }
        if (downloads != null) {
            downloads.close();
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

    public FooterComponent footer() {
        return new FooterComponent(driver());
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
