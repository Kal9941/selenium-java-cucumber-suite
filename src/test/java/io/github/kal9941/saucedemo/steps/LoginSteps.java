package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.SecurityPayloads;
import io.github.kal9941.saucedemo.data.Users;
import io.github.kal9941.saucedemo.support.Eventually;
import java.util.List;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;

public class LoginSteps {

    /** Wraps alert/confirm/prompt so any injected script that runs leaves a record. */
    private static final String DIALOG_SPY = """
            window.__dialogs = [];
            ['alert', 'confirm', 'prompt'].forEach(function (kind) {
              window[kind] = function (message) { window.__dialogs.push(kind + ': ' + message); };
            });""";

    private final UiSession ui;

    public LoginSteps(UiSession ui) {
        this.ui = ui;
    }

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        ui.login().open();
    }

    @When("I log in as the {string} user with the valid password")
    public void iLogInAsUserWithTheValidPassword(String role) {
        ui.login().login(Users.byRole(role), Env.SAUCE_PASSWORD);
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWithUsernameAndPassword(String username, String password) {
        ui.login().login(username, password);
    }

    @When("I submit the login form with both fields empty")
    public void iSubmitTheLoginFormWithBothFieldsEmpty() {
        ui.login().login(null, null);
    }

    @When("I log in as the {string} user without a password")
    public void iLogInAsUserWithoutAPassword(String role) {
        ui.login().login(Users.byRole(role), null);
    }

    @When("I log in with only the valid password")
    public void iLogInWithOnlyTheValidPassword() {
        ui.login().login(null, Env.SAUCE_PASSWORD);
    }

    @When("I log in using the {string} payload as username and password")
    public void iLogInUsingThePayload(String payloadName) {
        String payload = SecurityPayloads.byName(payloadName);
        ui.login().login(payload, payload);
    }

    @When("I open the inventory page directly")
    public void iOpenTheInventoryPageDirectly() {
        ui.inventory().open();
    }

    @Given("any JavaScript dialog on the page is being recorded")
    public void anyJavaScriptDialogIsBeingRecorded() {
        ((JavascriptExecutor) ui.driver()).executeScript(DIALOG_SPY);
    }

    @Then("I land on the inventory page titled {string}")
    public void iLandOnTheInventoryPageTitled(String title) {
        assertThat(ui.inventory().title()).isEqualTo(title);
        assertThat(ui.inventory().currentUrl()).endsWith("/inventory.html");
    }

    @Then("the login error reads {string}")
    public void theLoginErrorReads(String message) {
        assertThat(ui.login().errorMessage()).isEqualTo(message);
    }

    @Then("the login error mentions {string}")
    public void theLoginErrorMentions(String fragment) {
        assertThat(ui.login().errorMessage()).contains(fragment);
    }

    @Then("I am not on the inventory page")
    public void iAmNotOnTheInventoryPage() {
        assertThat(ui.login().currentUrl()).doesNotContain("inventory");
    }

    @Then("the login button is visible")
    public void theLoginButtonIsVisible() {
        assertThat(ui.login().loginButtonIsVisible()).as("login button visible").isTrue();
    }

    @Then("no JavaScript dialog was opened")
    @SuppressWarnings("unchecked")
    public void noJavaScriptDialogWasOpened() {
        Object recorded = ((JavascriptExecutor) ui.driver()).executeScript("return window.__dialogs || [];");
        assertThat((List<Object>) recorded).as("JavaScript dialogs opened by the page").isEmpty();
        // A native dialog that bypassed the spy would still be open: there must be none.
        Eventually.assertThat(() -> {
            try {
                return ui.driver().switchTo().alert().getText();
            } catch (NoAlertPresentException e) {
                return null;
            }
        }, openAlert -> assertThat(openAlert).as("native dialog open").isNull());
    }
}
