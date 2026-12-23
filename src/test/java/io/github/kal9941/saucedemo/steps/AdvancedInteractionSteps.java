package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Factories;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.data.SocialNetwork;
import io.github.kal9941.saucedemo.data.Users;
import io.github.kal9941.saucedemo.pages.InventoryPage.PlacedAround;
import io.github.kal9941.saucedemo.support.Eventually;
import java.net.URI;
import java.util.Map;
import org.assertj.core.api.SoftAssertions;

/** Steps for keyboard, mouse, relative position and browser tabs. */
public class AdvancedInteractionSteps {

    private final UiSession ui;

    public AdvancedInteractionSteps(UiSession ui) {
        this.ui = ui;
    }

    @When("I log in as the {string} user using only the keyboard")
    public void iLogInUsingOnlyTheKeyboard(String role) {
        ui.login().loginByKeyboard(Users.byRole(role), Env.SAUCE_PASSWORD);
    }

    @When("I add {product} to the cart using only the keyboard")
    public void iAddToTheCartUsingOnlyTheKeyboard(Product product) {
        ui.inventory().addToCartByKeyboard(product);
        ui.cart().add(product);
    }

    @When("I start the checkout from the cart using only the keyboard")
    public void iStartTheCheckoutUsingOnlyTheKeyboard() {
        ui.cartPage().checkoutByKeyboard();
    }

    @When("I submit valid customer information using only the keyboard")
    public void iSubmitValidCustomerInformationUsingOnlyTheKeyboard() {
        ui.checkoutInfo().submitByKeyboard(Factories.checkoutCustomer());
    }

    @When("I finish the order using only the keyboard")
    public void iFinishTheOrderUsingOnlyTheKeyboard() {
        ui.checkoutOverview().finishByKeyboard();
    }

    @Given("no product name is highlighted")
    public void noProductNameIsHighlighted() {
        assertThat(ui.inventory().nameColors().values()).as("colors of the product names")
                .hasSize(Product.values().length)
                .containsOnly(ui.inventory().nameColors().get(Product.BACKPACK.displayName()));
    }

    @When("I move the mouse over the name of {product}")
    public void iMoveTheMouseOverTheNameOf(Product product) {
        ui.inventory().hoverName(product);
    }

    @Then("only the name of {product} is highlighted")
    public void onlyTheNameOfIsHighlighted(Product product) {
        Eventually.assertThat(() -> ui.inventory().nameColors(), colors -> {
            String highlighted = colors.get(product.displayName());
            assertThat(highlighted).as("color of the name under the mouse").isNotNull();
            assertThat(colors.entrySet().stream().filter(name -> !name.getKey().equals(product.displayName())).map(Map.Entry::getValue))
                    .as("colors of the other names")
                    .hasSize(Product.values().length - 1)
                    .doesNotContain(highlighted)
                    .containsOnly(colors.get(otherThan(product).displayName()));
        });
    }

    private static Product otherThan(Product product) {
        return product == Product.BACKPACK ? Product.ONESIE : Product.BACKPACK;
    }

    @Given("the footer is out of view")
    public void theFooterIsOutOfView() {
        assertThat(ui.footer().isInView()).as("footer in view before scrolling").isFalse();
    }

    @When("I scroll down to the footer with the mouse wheel")
    public void iScrollDownToTheFooterWithTheMouseWheel() {
        ui.footer().scrollToWithTheWheel();
    }

    @Then("the whole footer is in view")
    public void theWholeFooterIsInView() {
        Eventually.assertThat(() -> ui.footer().isInView(), inView -> assertThat(inView).as("footer in view").isTrue());
    }

    @Then("below each product name is its catalog price, with its cart button to the right")
    public void eachProductHasItsPriceBelowAndItsButtonToTheRight() {
        SoftAssertions.assertSoftly(softly -> {
            for (Product product : Product.values()) {
                PlacedAround found = ui.inventory().placedAround(product);
                softly.assertThat(found.priceBelow()).as("price below %s", product.displayName()).isEqualByComparingTo(product.price());
                softly.assertThat(found.buttonRightOfPrice()).as("button beside the price of %s", product.displayName())
                        .isEqualTo("add-to-cart-" + product.slug());
            }
        });
    }

    @When("I open the {string} link in the footer")
    public void iOpenTheLinkInTheFooter(String name) {
        SocialNetwork network = SocialNetwork.byName(name);
        assertThat(ui.footer().linkAddress(network)).as("address of the %s link", name).isEqualTo(network.address());
        ui.tabs().switchToTheOneOpenedBy(() -> ui.footer().openLink(network));
    }

    /** Host only: the network may redirect a visitor without an account to its own login page. */
    @Then("a new tab shows the {string} site")
    public void aNewTabShowsTheSite(String name) {
        String expected = URI.create(SocialNetwork.byName(name).address()).getHost();
        Eventually.assertThat(() -> URI.create(ui.driver().getCurrentUrl()).getHost(),
                host -> assertThat(host).as("host of the new tab").isEqualTo(expected));
    }

    @When("I close the new tab")
    public void iCloseTheNewTab() {
        ui.tabs().closeCurrent();
        ui.tabs().backToFirst();
    }

    @When("I open the cart in a second tab")
    public void iOpenTheCartInASecondTab() {
        ui.tabs().openNew();
        ui.cartPage().open();
        ui.cartPage().waitUntilLoaded();
    }

    @When("I open the inventory in a second tab")
    public void iOpenTheInventoryInASecondTab() {
        ui.tabs().openNew();
        ui.inventory().open();
        ui.inventory().waitUntilLoaded();
    }

    @When("I go back to the first tab")
    public void iGoBackToTheFirstTab() {
        ui.tabs().backToFirst();
    }
}
