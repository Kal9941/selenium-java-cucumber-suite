package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.support.Money;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.locators.RelativeLocator;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class InventoryPage extends BasePage {

    public static final By TITLE = testId("title");
    public static final By ITEMS = testId("inventory-item");
    public static final By ITEM_NAMES = testId("inventory-item-name");
    public static final By ITEM_PRICES = testId("inventory-item-price");
    /** Each item has exactly one button (Add to cart / Remove). */
    private static final By ITEM_BUTTONS = By.cssSelector("[data-test=\"inventory-item\"] button");
    public static final By SORT_SELECT = testId("product-sort-container");

    private final HeaderComponent header;

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    @Override
    protected String path() {
        return "/inventory.html";
    }

    public HeaderComponent header() {
        return header;
    }

    public void waitUntilLoaded() {
        visible(ITEMS);
    }

    /** Same wait with a custom budget, for users whose inventory renders slowly. */
    public void waitUntilLoaded(Duration budget) {
        new WebDriverWait(driver, budget).until(ExpectedConditions.visibilityOfElementLocated(ITEMS));
    }

    public String title() {
        return text(TITLE);
    }

    public static By addToCartButton(Product product) {
        return testId("add-to-cart-" + product.slug());
    }

    public static By removeButton(Product product) {
        return testId("remove-" + product.slug());
    }

    public void addToCart(Product... products) {
        for (Product product : products) {
            click(addToCartButton(product));
            visible(removeButton(product)); // the toggle confirms the click registered
        }
    }

    /** Tab to the product's button and Enter on it. */
    public void addToCartByKeyboard(Product product) {
        new Keyboard(driver).activate(addToCartButton(product));
    }

    public void removeFromCart(Product product) {
        click(removeButton(product));
    }

    /** Text of the product's cart button, whichever state it is in ("Add to cart" or "Remove"). */
    public String cartButtonText(Product product) {
        By either = By.cssSelector("[data-test=\"add-to-cart-" + product.slug() + "\"], [data-test=\"remove-" + product.slug() + "\"]");
        return text(either);
    }

    public boolean addToCartButtonIsGone(Product product) {
        return isGone(addToCartButton(product));
    }

    /** Sorts by the option's visible label, e.g. {@code "Price (low to high)"}. */
    public void sortBy(String label) {
        new Select(visible(SORT_SELECT)).selectByVisibleText(label);
    }

    public String selectedSort() {
        return new Select(visible(SORT_SELECT)).getFirstSelectedOption().getText();
    }

    public int itemCount() {
        visible(ITEMS);
        return count(ITEMS);
    }

    public List<String> itemNames() {
        return texts(ITEM_NAMES);
    }

    public List<BigDecimal> prices() {
        return texts(ITEM_PRICES).stream().map(Money::parse).toList();
    }

    /** Waits until every product image has really finished loading ({@code img.complete}). */
    public void waitUntilImagesLoaded() {
        visible(ITEMS);
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "var imgs = document.querySelectorAll('img.inventory_item_img');"
                        + "return imgs.length > 0 && Array.prototype.every.call(imgs, function (i) { return i.complete; });")));
    }

    /** {@code src} of every product image, in list order. */
    public List<String> imageSources() {
        visible(ITEMS);
        return driver.findElements(By.cssSelector("img.inventory_item_img")).stream()
                .map(image -> image.getDomProperty("src"))
                .toList();
    }

    /** A product picture as the browser shows it: the picture itself, or only its alternative text. */
    public record ProductImage(String alternativeText, boolean displayed) {
    }

    /** Every product image, in list order. A picture that could not be loaded has no natural width. */
    public List<ProductImage> images() {
        visible(ITEMS);
        return driver.findElements(By.cssSelector("img.inventory_item_img")).stream()
                .map(image -> new ProductImage(image.getDomProperty("alt"), !"0".equals(image.getDomProperty("naturalWidth"))))
                .toList();
    }

    /** Whether the page can still fetch a file from its own server, bypassing the cache. */
    public boolean canReachTheServer() {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeAsyncScript("""
                const done = arguments[arguments.length - 1];
                fetch('/robots.txt', { cache: 'no-store' }).then(() => done(true), () => done(false));"""));
    }

    /** The {@code value} of the selected sort option ({@code az}, {@code za}, {@code lohi}, {@code hilo}). */
    public String selectedSortValue() {
        return new Select(visible(SORT_SELECT)).getFirstSelectedOption().getDomProperty("value");
    }

    /** Selects the option without asserting that the app honored it. */
    public void trySortBy(String label) {
        new Select(visible(SORT_SELECT)).selectByVisibleText(label);
    }

    /** Clicks "Add to cart" without waiting for the button to toggle to "Remove". */
    public void tryAddToCart(Product product) {
        click(addToCartButton(product));
    }

    /** Layout rectangle of every inventory item, in list order (geometry only, no CSS classes). */
    public List<Rectangle> itemRects() {
        visible(ITEMS);
        return driver.findElements(ITEMS).stream().map(WebElement::getRect).toList();
    }

    /** Layout rectangle of every item's cart button, in list order (geometry only, no CSS classes). */
    public List<Rectangle> cartButtonRects() {
        visible(ITEMS);
        return driver.findElements(ITEM_BUTTONS).stream().map(WebElement::getRect).toList();
    }

    private WebElement nameOf(Product product) {
        visible(ITEMS);
        return driver.findElements(ITEM_NAMES).stream()
                .filter(name -> name.getText().equals(product.displayName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("The inventory does not list " + product.displayName()));
    }

    public void hoverName(Product product) {
        new Actions(driver).moveToElement(nameOf(product)).perform();
    }

    /** Text color of every product name, by name, in list order. */
    public Map<String, String> nameColors() {
        visible(ITEMS);
        Map<String, String> colors = new LinkedHashMap<>();
        driver.findElements(ITEM_NAMES).forEach(name -> colors.put(name.getText(), name.getCssValue("color")));
        return colors;
    }

    /** What the screen shows around a product name: the nearest price below it and the nearest button beside that price. */
    public record PlacedAround(BigDecimal priceBelow, String buttonRightOfPrice) {
    }

    /** Found by position only (relative locators), never through the item that contains the name. */
    public PlacedAround placedAround(Product product) {
        WebElement price = driver.findElement(RelativeLocator.with(ITEM_PRICES).below(nameOf(product)));
        WebElement button = driver.findElement(RelativeLocator.with(ITEM_BUTTONS).toRightOf(price));
        return new PlacedAround(Money.parse(price.getText()), button.getDomAttribute("data-test"));
    }

    /** The price the inventory currently shows for the product. */
    public BigDecimal shownPrice(Product product) {
        visible(ITEMS);
        return driver.findElements(ITEMS).stream()
                .filter(item -> item.findElement(ITEM_NAMES).getText().equals(product.displayName()))
                .findFirst()
                .map(item -> Money.parse(item.findElement(ITEM_PRICES).getText()))
                .orElseThrow(() -> new IllegalStateException("The inventory does not list " + product.displayName()));
    }
}
