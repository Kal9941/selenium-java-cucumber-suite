package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.pages.CheckoutOverviewPage.OrderSummary;
import io.github.kal9941.saucedemo.support.Money;
import java.math.BigDecimal;
import java.util.List;

public class CheckoutSteps {

    private final UiSession ui;

    public CheckoutSteps(UiSession ui) {
        this.ui = ui;
    }

    @Given("the cart holds these products:")
    public void theCartHoldsTheseProducts(List<Product> products) {
        ui.inventory().addToCart(products.toArray(Product[]::new));
        ui.cart().addAll(products);
    }

    @Given("I start the checkout")
    public void iStartTheCheckout() {
        ui.header().openCart();
        ui.cartPage().checkout();
    }

    @When("I submit valid customer information")
    public void iSubmitValidCustomerInformation() {
        ui.checkoutInfo().submit(Factories.checkoutCustomer());
    }

    @When("I submit customer information without the {word}")
    public void iSubmitCustomerInformationWithoutThe(String field) {
        ui.checkoutInfo().submit(Factories.checkoutCustomer().without(field));
    }

    @When("I finish the order")
    public void iFinishTheOrder() {
        ui.checkoutOverview().finish();
    }

    @Then("the order confirmation reads {string}")
    public void theOrderConfirmationReads(String message) {
        assertThat(ui.checkoutComplete().confirmation()).isEqualTo(message);
    }

    @Then("the overview lists the products in the cart")
    public void theOverviewListsTheProductsInTheCart() {
        assertThat(ui.checkoutOverview().itemNames()).containsExactlyElementsOf(ui.cart().stream().map(Product::displayName).toList());
    }

    @Then("the item total, tax and grand total match the catalog prices")
    public void theTotalsMatchTheCatalogPrices() {
        BigDecimal expectedItemTotal = ui.cart().stream().map(Product::price).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expectedTax = Money.cents(expectedItemTotal.multiply(Product.TAX_RATE));

        OrderSummary summary = ui.checkoutOverview().summary();

        assertThat(summary.itemTotal()).as("item total").isEqualByComparingTo(expectedItemTotal);
        assertThat(summary.tax()).as("tax (8%%)").isEqualByComparingTo(expectedTax);
        assertThat(summary.total()).as("grand total").isEqualByComparingTo(expectedItemTotal.add(expectedTax));
    }

    @Then("the checkout error reads {string}")
    public void theCheckoutErrorReads(String message) {
        assertThat(ui.checkoutInfo().errorMessage()).isEqualTo(message);
    }

    @Then("I am still on the customer information step")
    public void iAmStillOnTheCustomerInformationStep() {
        assertThat(ui.checkoutInfo().currentUrl()).endsWith("/checkout-step-one.html");
    }
}
