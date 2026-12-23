package io.github.kal9941.saucedemo.driver;

import io.github.kal9941.saucedemo.config.Browser;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.config.Video;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates the WebDriver of a scenario. On this machine, Selenium Manager resolves the matching driver binary, so no
 * chromedriver/geckodriver/msedgedriver is installed or committed.
 *
 * <p>Every browser gets the same contract: fixed 1280x720 window, no implicit wait (only explicit
 * waits, {@code [R-SEL]}), page load capped below the scenario budget, BiDi enabled for the failure
 * trace, and unexpected JavaScript dialogs left open so a security scenario can detect them.
 */
public final class DriverFactory {

    public static final Duration PAGE_LOAD_TIMEOUT = Duration.ofSeconds(15);
    private static final Dimension WINDOW = new Dimension(1280, 720);

    private DriverFactory() {
    }

    /** Creates the browser on this machine, or on the Selenium Grid when {@code Env.GRID_URL} is set. */
    public static WebDriver create(Browser browser, boolean headless, String sessionName) {
        WebDriver driver = Env.GRID_URL
                .map(grid -> onGrid(grid, options(browser, headless), sessionName + " " + browser.label()))
                .orElseGet(() -> local(browser, headless));
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(PAGE_LOAD_TIMEOUT);
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(10));
        driver.manage().window().setSize(WINDOW);
        return driver;
    }

    private static WebDriver local(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> new ChromeDriver(chromium(new ChromeOptions(), headless));
            case EDGE -> new EdgeDriver(chromium(new EdgeOptions(), headless));
            case FIREFOX -> new FirefoxDriver(firefox(headless));
        };
    }

    private static AbstractDriverOptions<?> options(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> chromium(new ChromeOptions(), headless);
            case EDGE -> chromium(new EdgeOptions(), headless);
            case FIREFOX -> firefox(headless);
        };
    }

    private static WebDriver onGrid(String grid, AbstractDriverOptions<?> options, String sessionName) {
        options.setEnableDownloads(true);
        options.setCapability("se:name", sessionName); // also the name of the video file
        options.setCapability("se:recordVideo", Env.VIDEO != Video.OFF);
        options.setCapability("se:retainOnFailure", Env.VIDEO == Video.FAILED);
        try {
            RemoteWebDriver driver = new RemoteWebDriver(URI.create(grid).toURL(), options);
            driver.setFileDetector(new LocalFileDetector()); // sends a file to upload to the node, which cannot see this disk
            return driver;
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid environment: GRID_URL, got '" + grid + "'", e);
        }
    }

    /** Tells the Grid that the scenario failed, so it keeps the session's video. Does nothing on a local browser. */
    public static void reportFailure(WebDriver driver) {
        if (Env.GRID_URL.isPresent() && Env.VIDEO == Video.FAILED) {
            try {
                ((RemoteWebDriver) driver).fireSessionEvent("test:failed");
            } catch (WebDriverException e) {
                // A lost session must not hide the scenario's own error; the Grid keeps the video of a session that dies.
                System.err.println("The Grid was not told about the failure: " + e.getMessage());
            }
        }
    }

    private static <T extends ChromiumOptions<T>> T chromium(T options, boolean headless) {
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,720", "--disable-search-engine-choice-screen", "--no-first-run");
        // SauceDemo's shared password is on breach lists: the password manager's leak warning
        // would cover the page in headed runs. Disable the password manager entirely.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return common(options);
    }

    private static FirefoxOptions firefox(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1280", "--height=720");
        options.addPreference("signon.rememberSignons", false);
        return common(options);
    }

    private static <T extends AbstractDriverOptions<?>> T common(T options) {
        options.setCapability("webSocketUrl", true);
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        return options;
    }
}
