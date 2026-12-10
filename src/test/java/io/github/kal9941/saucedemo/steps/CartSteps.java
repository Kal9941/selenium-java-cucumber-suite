package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.support.Eventually;
import java.util.List;

public class CartSteps {

    private final UiSession ui;

    public CartSteps(UiSession ui) {
        this.ui = ui;
    }

    @When("I add {product} to the cart")
    public void iAddToTheCart(Product product) {
        ui.inventory().addToCart(product);
        ui.cart().add(product);
    }

    @When("I remove {product} on the inventory page")
    public void iRemoveOnTheInventoryPage(Product product) {
        ui.inventory().removeFromCart(product);
        ui.cart().remove(product);
    }

    @When("I remove {product} on the cart page")
    public void iRemoveOnTheCartPage(Product product) {
        ui.cartPage().removeItem(product);
        ui.cart().remove(product);
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        ui.header().openCart();
        ui.cartPage().waitUntilLoaded();
    }

    @When("I reload the page")
    public void iReloadThePage() {
        ui.driver().navigate().refresh();
        ui.inventory().waitUntilLoaded();
    }

    @Then("the cart badge shows {int}")
    public void theCartBadgeShows(int count) {
        Eventually.assertThat(() -> ui.header().cartBadgeText(), text -> assertThat(text).isEqualTo(String.valueOf(count)));
    }

    @Then("the cart badge is hidden")
    public void theCartBadgeIsHidden() {
        assertThat(ui.header().cartBadgeIsGone()).as("cart badge hidden").isTrue();
    }

    @Then("the cart contains exactly:")
    public void theCartContainsExactly(List<Product> products) {
        assertThat(ui.cartPage().itemNames()).containsExactlyElementsOf(products.stream().map(Product::displayName).toList());
    }

    @Then("the cart is empty")
    public void theCartIsEmpty() {
        assertThat(ui.cartPage().isEmpty()).as("cart has no items").isTrue();
    }

    @Then("the cart button of {product} reads {string}")
    public void theCartButtonReads(Product product, String label) {
        Eventually.assertThat(() -> ui.inventory().cartButtonText(product), text -> assertThat(text).isEqualTo(label));
    }

    @Then("the \"Add to cart\" button of {product} is gone")
    public void theAddToCartButtonIsGone(Product product) {
        assertThat(ui.inventory().addToCartButtonIsGone(product)).as("'Add to cart' button of %s gone", product.displayName()).isTrue();
    }
}
