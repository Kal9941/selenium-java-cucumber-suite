package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.data.Users;
import io.github.kal9941.saucedemo.support.Eventually;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Steps for the special SauceDemo users, whose deliberate glitches are proven with BiDi evidence. */
public class SpecialUsersSteps {

    /** The performance glitch user needs ~5 s to render the inventory; this leaves a wide margin. */
    private static final Duration LOGIN_BUDGET = Duration.ofSeconds(30);

    private final UiSession ui;

    public SpecialUsersSteps(UiSession ui) {
        this.ui = ui;
    }

    @Given("I log in as the {string} user")
    public void iLogInAsTheUser(String role) {
        ui.login().open();
        ui.login().login(Users.byRole(role), Env.SAUCE_PASSWORD);
        ui.inventory().waitUntilLoaded(LOGIN_BUDGET);
    }

    @When("I try to sort the products by {string}")
    public void iTryToSortTheProductsBy(String label) {
        ui.recorder().markPageErrors();
        ui.inventory().trySortBy(label);
    }

    @When("I try to add every catalog product to the cart")
    public void iTryToAddEveryCatalogProductToTheCart() {
        ui.recorder().markPageErrors();
        for (Product product : Product.values()) {
            ui.inventory().tryAddToCart(product);
        }
    }

    @When("I start the checkout with {product} in the cart")
    public void iStartTheCheckoutWithInTheCart(Product product) {
        ui.inventory().addToCart(product);
        ui.cart().add(product);
        ui.header().openCart();
        ui.cartPage().waitUntilLoaded();
        ui.cartPage().checkout();
    }

    @When("I type a full customer information once")
    public void iTypeAFullCustomerInformationOnce() {
        ui.checkoutInfo().typeOnce(Factories.checkoutCustomer());
    }

    @When("I continue the customer information form")
    public void iContinueTheCustomerInformationForm() {
        ui.checkoutInfo().continueCheckout();
    }

    @Then("every product image is the 404 placeholder")
    public void everyProductImageIsThe404Placeholder() {
        List<String> sources = ui.inventory().imageSources();
        assertThat(sources).as("product image sources").hasSize(Product.values().length).allSatisfy(src -> assertThat(src).contains("sl-404"));
    }

    @Then("the 404 placeholder image was served with status 200")
    public void the404PlaceholderImageWasServedWithStatus200() {
        ui.recorder().requireAvailable();
        List<Map<String, Object>> responses = ui.recorder().responsesMatching("sl-404");
        assertThat(responses).as("responses for the placeholder image").isNotEmpty()
                .anySatisfy(response -> assertThat(response.get("status")).isEqualTo(200));
    }

    @Then("the sort selection is still {string}")
    public void theSortSelectionIsStill(String value) {
        Eventually.assertThat(() -> ui.inventory().selectedSortValue(), selected -> assertThat(selected).isEqualTo(value));
    }

    @Then("the page raised no error")
    public void thePageRaisedNoError() {
        ui.recorder().requireAvailable();
        assertThat(ui.recorder().pageErrorsSinceMark()).as("page errors").isEmpty();
    }

    @Then("the cart badge counts only the products with an even inventory id")
    public void theCartBadgeCountsOnlyTheProductsWithAnEvenInventoryId() {
        long expected = Arrays.stream(Product.values()).filter(p -> p.inventoryId() % 2 == 0).count();
        Eventually.assertThat(() -> ui.header().cartBadgeText(), text -> assertThat(text).isEqualTo(String.valueOf(expected)));
    }

    @Then("the products with an odd inventory id still offer \"Add to cart\"")
    public void theProductsWithAnOddInventoryIdStillOfferAddToCart() {
        Arrays.stream(Product.values()).filter(p -> p.inventoryId() % 2 != 0)
                .forEach(p -> assertThat(ui.inventory().cartButtonText(p)).as("button of %s", p.displayName()).isEqualTo("Add to cart"));
    }

    @Then("the {string} field is empty")
    public void theFieldIsEmpty(String testId) {
        assertThat(ui.checkoutInfo().fieldValue(testId)).as("value of %s", testId).isEmpty();
    }
}
