package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Product;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class InventorySteps {

    private final UiSession ui;

    public InventorySteps(UiSession ui) {
        this.ui = ui;
    }

    private static List<String> catalogNames() {
        return Arrays.stream(Product.values()).map(Product::displayName).sorted().toList();
    }

    @Given("I am logged in on the inventory page")
    public void iAmLoggedInOnTheInventoryPage() {
        // The @authenticated hook already restored the session and opened the inventory.
        ui.inventory().waitUntilLoaded();
    }

    @When("I sort the products by {string}")
    public void iSortTheProductsBy(String label) {
        ui.inventory().sortBy(label);
        assertThat(ui.inventory().selectedSort()).as("selected sort option").isEqualTo(label);
    }

    @When("I log out")
    public void iLogOut() {
        ui.header().logout();
    }

    @Then("the inventory lists every catalog product in name order")
    public void theInventoryListsEveryCatalogProductInNameOrder() {
        assertThat(ui.inventory().itemCount()).isEqualTo(Product.values().length);
        assertThat(ui.inventory().itemNames()).containsExactlyElementsOf(catalogNames());
    }

    @Then("the product prices are in ascending order")
    public void theProductPricesAreInAscendingOrder() {
        assertThat(ui.inventory().prices()).isSortedAccordingTo(Comparator.naturalOrder());
    }

    @Then("the product prices are in descending order")
    public void theProductPricesAreInDescendingOrder() {
        assertThat(ui.inventory().prices()).isSortedAccordingTo(Comparator.<BigDecimal>reverseOrder());
    }

    @Then("every catalog product is still listed")
    public void everyCatalogProductIsStillListed() {
        assertThat(ui.inventory().itemNames()).containsExactlyInAnyOrderElementsOf(catalogNames());
    }

    @Then("the product names are in reverse alphabetical order")
    public void theProductNamesAreInReverseAlphabeticalOrder() {
        assertThat(ui.inventory().itemNames()).containsExactlyElementsOf(catalogNames().reversed());
    }
}
