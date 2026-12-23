package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.diagnostics.AccessibilityScan;
import io.github.kal9941.saucedemo.pages.ProductDetailsPage;
import java.nio.charset.StandardCharsets;

/** Accessibility of each page, with axe-core. */
public class AccessibilitySteps {

    private final UiSession ui;

    public AccessibilitySteps(UiSession ui) {
        this.ui = ui;
    }

    /** Walks the shop as a customer would, up to the page. */
    @Given("I go to the {string} page with a product in the cart")
    public void iGoToThePage(String page) {
        ui.inventory().addToCart(Product.BACKPACK);
        switch (page) {
            case "inventory" -> ui.inventory().waitUntilImagesLoaded();
            case "product details" -> {
                ProductDetailsPage details = new ProductDetailsPage(ui.driver(), Product.BACKPACK);
                details.open();
                assertThat(details.productName()).isEqualTo(Product.BACKPACK.displayName());
            }
            case "cart" -> openCart();
            case "customer information" -> openCustomerInformation();
            case "order overview" -> openOverview();
            case "order confirmation" -> {
                openOverview();
                ui.checkoutOverview().finish();
                assertThat(ui.checkoutComplete().confirmation()).as("order confirmation").isNotBlank(); // waits for the page
            }
            default -> throw new IllegalArgumentException("Unknown page '" + page + "'");
        }
    }

    private void openCart() {
        ui.header().openCart();
        ui.cartPage().waitUntilLoaded();
    }

    private void openCustomerInformation() {
        openCart();
        ui.cartPage().checkout();
        ui.checkoutInfo().waitUntilLoaded();
    }

    private void openOverview() {
        openCustomerInformation();
        ui.checkoutInfo().submit(Factories.checkoutCustomer());
        assertThat(ui.checkoutOverview().itemNames()).containsExactly(Product.BACKPACK.displayName());
    }

    @Then("the page has no serious or critical accessibility violation")
    public void thePageHasNoSeriousOrCriticalAccessibilityViolation() {
        AccessibilityScan scan = AccessibilityScan.of(ui.rawDriver());
        ui.attach(scan.report().getBytes(StandardCharsets.UTF_8), "text/plain", "accessibility.txt");

        assertThat(scan.rulesMet()).as("accessibility rules the page meets").isPositive();
        assertThat(scan.blockingViolations()).as("serious or critical accessibility violations").isEmpty();
    }
}
