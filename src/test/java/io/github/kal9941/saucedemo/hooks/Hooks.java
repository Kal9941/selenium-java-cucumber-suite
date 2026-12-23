package io.github.kal9941.saucedemo.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import io.github.kal9941.saucedemo.config.Browser;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.ApiSession;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.diagnostics.FailureArtifacts;
import io.github.kal9941.saucedemo.diagnostics.FailureListener;
import io.github.kal9941.saucedemo.diagnostics.ScenarioRef;
import io.github.kal9941.saucedemo.driver.AuthSession;
import io.github.kal9941.saucedemo.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.opentest4j.TestAbortedException;

/**
 * Scenario lifecycle. Order matters: {@code @Before} hooks run from the lowest order up,
 * {@code @After} hooks from the highest down, so diagnostics always run while the browser is
 * still open and the driver is the last thing closed.
 */
public class Hooks {

    private final UiSession ui;
    private final ApiSession api;

    public Hooks(UiSession ui, ApiSession api) {
        this.ui = ui;
        this.api = api;
    }

    /** Once per run, so the log says whether the API suite hits the network. */
    @BeforeAll
    public static void announceApiMode() {
        System.out.println(Env.MOCKS ? "API mode: mock (no network)" : "API mode: real (" + Env.API_URL + ")");
    }

    /** Stamps every API scenario with its mode, in the Cucumber report and in the Allure result. */
    @Before(value = "@api", order = 0)
    public void labelApiMode(Scenario scenario) {
        String mode = Env.MOCKS ? "mock" : "real";
        scenario.attach("api-mode: " + mode, "text/plain", "api-mode");
        Allure.parameter("api-mode", mode);
    }

    /**
     * Stamps every UI scenario with its browser in the Allure result. The published report merges the
     * runs of the 3 browsers, and without it Allure reads them as retries of a single test.
     */
    @Before(value = "@ui", order = 0)
    public void labelBrowser() {
        Allure.parameter("browser", Env.BROWSER.label());
    }

    /**
     * The Maven profiles leave {@code @no-<browser>} scenarios out; this catches a run that chose the
     * browser or the tags in another way, and says why the scenario did not run.
     */
    @Before(value = "@no-firefox", order = -1)
    public void refuseFirefox() {
        if (Env.BROWSER == Browser.FIREFOX) {
            throw new TestAbortedException("Not supported on Firefox: see PROJECT_CONTEXT.md §9");
        }
    }

    @Before(value = "@ui", order = 0)
    public void startBrowser(Scenario scenario) {
        ui.start(scenario);
    }

    /** Reuses the shared login session; only the login feature starts logged out. */
    @Before(value = "@authenticated", order = 1)
    public void logIn() {
        AuthSession.establish(ui.driver());
    }

    @After(order = 20_000)
    public void recordFailure(Scenario scenario) {
        Throwable error = FailureListener.takeError(scenario.getId());
        if (!scenario.isFailed()) {
            return;
        }
        if (ui.isStarted()) {
            DriverFactory.reportFailure(ui.rawDriver());
        }
        // From the tags, not from the driver: a browser that failed to start is still a UI scenario.
        String project = scenario.getSourceTagNames().contains("@ui") ? Env.BROWSER.label() : "api";
        FailureArtifacts.UiContext uiContext = ui.isStarted() ? new FailureArtifacts.UiContext(ui.rawDriver(), ui.recorder(), ui.commands()) : null;
        FailureArtifacts.record(ScenarioRef.of(scenario, project), error, uiContext, api.recorder(), scenario::attach);
    }

    @After(value = "@ui", order = 0)
    public void quitBrowser() {
        ui.quit();
    }
}
