package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.Product;
import io.github.kal9941.saucedemo.support.Money;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class InventoryPage extends BasePage {

    public static final By TITLE = testId("title");
    public static final By ITEMS = testId("inventory-item");
    public static final By ITEM_NAMES = testId("inventory-item-name");
    public static final By ITEM_PRICES = testId("inventory-item-price");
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
}
