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
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Steps for the special SauceDemo users, whose deliberate glitches are proven with BiDi evidence. */
public class SpecialUsersSteps {

    /** The performance glitch user needs ~5 s to render the inventory; this leaves a wide margin. */
    private static final Duration LOGIN_BUDGET = Duration.ofSeconds(30);

    private final UiSession ui;
    private final Map<Product, BigDecimal> shownPrices = new HashMap<>();
    private final Map<String, Duration> loginTimes = new HashMap<>();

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
        ui.inventory().waitUntilImagesLoaded();
        // The BiDi event can reach the buffer a moment after the image is loaded.
        Eventually.assertThat(() -> ui.recorder().responsesMatching("sl-404"), responses ->
                assertThat(responses).as("responses for the placeholder image").isNotEmpty()
                        .anySatisfy(response -> assertThat(response.get("status")).isEqualTo(200)));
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

    @When("I finish the order trying to complete it")
    public void iFinishTheOrderTryingToCompleteIt() {
        ui.recorder().requireAvailable();
        ui.recorder().markPageErrors();
        ui.checkoutOverview().finish();
    }

    @Then("a JavaScript dialog was opened saying {string}")
    @SuppressWarnings("unchecked")
    public void aJavaScriptDialogWasOpenedSaying(String message) {
        Eventually.assertThat(() -> (List<Object>) ((JavascriptExecutor) ui.driver()).executeScript("return window.__dialogs || [];"),
                dialogs -> assertThat(dialogs).as("JavaScript dialogs opened by the page").anySatisfy(d -> assertThat(String.valueOf(d)).contains(message)));
    }

    @Then("the page raised as many {string} errors as there are products with an odd inventory id")
    public void thePageRaisedAsManyErrorsAsOddProducts(String text) {
        long expected = Arrays.stream(Product.values()).filter(p -> p.inventoryId() % 2 != 0).count();
        ui.recorder().requireAvailable();
        Eventually.assertThat(() -> ui.recorder().pageErrorsSinceMark().stream().filter(e -> e.contains(text)).count(),
                found -> assertThat(found).as("page errors containing '%s'", text).isEqualTo(expected));
    }

    @Then("the page raised a {string} error")
    public void thePageRaisedAnError(String type) {
        ui.recorder().requireAvailable();
        Eventually.assertThat(() -> ui.recorder().pageErrorsSinceMark(),
                errors -> assertThat(errors).as("page errors").anySatisfy(e -> assertThat(e).contains(type)));
    }

    @Then("the order overview is shown")
    public void theOrderOverviewIsShown() {
        Eventually.assertThat(() -> ui.checkoutOverview().currentUrl(), url -> assertThat(url).endsWith("/checkout-step-two.html"));
    }

    @Then("I am still on the order overview")
    public void iAmStillOnTheOrderOverview() {
        assertThat(ui.checkoutOverview().currentUrl()).endsWith("/checkout-step-two.html");
    }

    @Then("no order confirmation is shown")
    public void noOrderConfirmationIsShown() {
        assertThat(ui.checkoutComplete().confirmationIsShown()).as("order confirmation visible").isFalse();
    }

    @When("I time the login of the {string} user")
    public void iTimeTheLoginOfTheUser(String role) {
        ui.login().open();
        loginTimes.put(role, ui.login().loginAndWaitForInventory(Users.byRole(role), Env.SAUCE_PASSWORD, LOGIN_BUDGET));
    }

    @Then("the login of the {string} user took at least {int} ms longer than the one of the {string} user")
    public void theLoginTookAtLeastLongerThan(String slow, int millis, String fast) {
        long difference = loginTimes.get(slow).toMillis() - loginTimes.get(fast).toMillis();
        assertThat(difference).as("login of %s minus login of %s (ms)", slow, fast).isGreaterThanOrEqualTo(millis);
    }

    @Then("the inventory prices are not the catalog prices")
    public void theInventoryPricesAreNotTheCatalogPrices() {
        List<BigDecimal> catalog = Arrays.stream(Product.values()).sorted(Comparator.comparing(Product::displayName)).map(Product::price).toList();
        assertThat(ui.inventory().prices()).as("inventory prices in A-Z order").isNotEqualTo(catalog);
    }

    @When("I note the price the inventory shows for {product}")
    public void iNoteThePriceTheInventoryShowsFor(Product product) {
        shownPrices.put(product, ui.inventory().shownPrice(product));
    }

    @Then("the item total is not the price the inventory showed for {product}")
    public void theItemTotalIsNotThePriceTheInventoryShowedFor(Product product) {
        assertThat(ui.checkoutOverview().summary().itemTotal()).as("item total vs the price shown for %s", product.displayName())
                .isNotEqualByComparingTo(shownPrices.get(product));
    }

    @Then("the item total is the catalog price of {product}")
    public void theItemTotalIsTheCatalogPriceOf(Product product) {
        assertThat(ui.checkoutOverview().summary().itemTotal()).isEqualByComparingTo(product.price());
    }

    @Then("only the first product image is the 404 placeholder")
    public void onlyTheFirstProductImageIsThe404Placeholder() {
        List<String> sources = ui.inventory().imageSources();
        assertThat(sources).as("product image sources").hasSize(Product.values().length);
        assertThat(sources.get(0)).contains("sl-404");
        assertThat(sources.subList(1, sources.size())).allSatisfy(src -> assertThat(src).doesNotContain("sl-404"));
    }

    @Then("the add-to-cart button of the last product is out of line with the other button in its column")
    public void theLastButtonIsOutOfLineWithItsColumn() {
        List<Rectangle> items = ui.inventory().itemRects();
        List<Rectangle> buttons = ui.inventory().cartButtonRects();
        int last = items.size() - 1;
        int column = items.get(last).x;
        // The other button in the column: the one of the item sharing the last item's x.
        Rectangle mate = java.util.stream.IntStream.range(0, last).filter(i -> items.get(i).x == column)
                .mapToObj(buttons::get).findFirst()
                .orElseThrow(() -> new AssertionError("Nothing to compare, expected that another item shares the last item's column (x=" + column + ")"));
        assertThat(buttons.get(last).x).as("x of the last button vs the other button of its column").isNotEqualTo(mate.x);
    }

    @Then("the cart icon is more than {int} px away from the vertical center of the menu button")
    public void theCartIconIsOutOfLineWithTheMenuButton(int tolerance) {
        Rectangle cart = ui.header().cartLinkRect();
        Rectangle menu = ui.header().menuButtonRect();
        int distance = Math.abs((cart.y + cart.height / 2) - (menu.y + menu.height / 2));
        assertThat(distance).as("vertical center distance between cart link and menu button").isGreaterThan(tolerance);
    }
}
