package io.github.kal9941.saucedemo.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.kal9941.saucedemo.config.Env;
import io.github.kal9941.saucedemo.context.UiSession;
import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.pages.InventoryPage.ProductImage;
import io.github.kal9941.saucedemo.support.Eventually;
import io.github.kal9941.saucedemo.support.PdfText;
import java.net.URI;
import java.util.Arrays;

/** Steps that change what the browser sees through WebDriver BiDi: network faults, viewport, print. */
public class BrowserControlSteps {

    private static final String TELEMETRY_HOST = "events.backtrace.io";
    /** The product pictures are the only JPEG files the application serves. */
    private static final String PRODUCT_IMAGES = "\\.jpg$";

    private final UiSession ui;
    private String pdfText;

    public BrowserControlSteps(UiSession ui) {
        this.ui = ui;
    }

    @Given("the product images answer with status {int}")
    public void theProductImagesAnswerWithStatus(int status) {
        ui.browser().answerWithStatus(URI.create(Env.BASE_URL).getHost(), PRODUCT_IMAGES, status);
    }

    @Given("the telemetry service is unreachable")
    public void theTelemetryServiceIsUnreachable() {
        ui.browser().makeUnreachable(TELEMETRY_HOST);
    }

    @When("the browser goes offline")
    public void theBrowserGoesOffline() {
        ui.browser().goOffline();
        assertThat(ui.inventory().canReachTheServer()).as("server reachable while offline").isFalse();
    }

    @When("I switch to a phone screen of {int} by {int}")
    public void iSwitchToAPhoneScreen(int width, int height) {
        ui.browser().setViewport(width, height);
    }

    @When("I open the side menu")
    public void iOpenTheSideMenu() {
        ui.header().openMenu();
    }

    @When("I choose Logout in the side menu")
    public void iChooseLogoutInTheSideMenu() {
        ui.header().chooseLogout();
    }

    @When("I print the page to PDF")
    public void iPrintThePageToPdf() {
        byte[] pdf = ui.browser().printToPdf();
        ui.attach(pdf, "application/pdf", "page.pdf");
        pdfText = PdfText.of(pdf);
    }

    @Then("no product image is displayed, only its product name")
    public void noProductImageIsDisplayedOnlyItsProductName() {
        ui.inventory().waitUntilImagesLoaded();
        ui.browser().requireEveryRequestAnswered();
        assertThat(ui.inventory().images()).as("product images")
                .allSatisfy(image -> assertThat(image.displayed()).as("%s displayed", image.alternativeText()).isFalse())
                .extracting(ProductImage::alternativeText)
                .containsExactlyInAnyOrder(Arrays.stream(Product.values()).map(Product::displayName).toArray(String[]::new));
    }

    @Then("no telemetry call got through")
    public void noTelemetryCallGotThrough() {
        ui.recorder().requireAvailable();
        ui.browser().requireEveryRequestAnswered();
        Eventually.assertThat(() -> ui.recorder().failuresMatching(TELEMETRY_HOST), failures ->
                assertThat(failures).as("failed telemetry calls").isNotEmpty());
        assertThat(ui.recorder().responsesMatching(TELEMETRY_HOST)).as("answered telemetry calls").isEmpty();
    }

    @Then("the products are listed in {int} column(s)")
    public void theProductsAreListedInColumns(int columns) {
        Eventually.assertThat(() -> ui.inventory().itemRects().stream().map(rect -> rect.x).distinct().count(),
                found -> assertThat(found).as("columns of the product list").isEqualTo(columns));
    }

    @Then("the side menu covers the whole page width")
    public void theSideMenuCoversTheWholePageWidth() {
        Eventually.assertThat(() -> ui.header().menuRect(), menu -> {
            assertThat(menu.x).as("left edge of the side menu").isZero();
            assertThat(menu.width).as("width of the side menu").isEqualTo(ui.header().pageWidth());
        });
    }

    @Then("the PDF contains {string}")
    public void thePdfContains(String text) {
        assertThat(pdfText).as("text of the PDF").contains(text);
    }
}
