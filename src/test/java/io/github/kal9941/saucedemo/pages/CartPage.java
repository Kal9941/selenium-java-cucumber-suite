package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.Product;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    public static final By TITLE = testId("title");
    public static final By ITEMS = testId("inventory-item");
    public static final By ITEM_NAMES = testId("inventory-item-name");
    public static final By CHECKOUT_BUTTON = testId("checkout");
    public static final By CONTINUE_SHOPPING_BUTTON = testId("continue-shopping");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    @Override
    protected String path() {
        return "/cart.html";
    }

    public void waitUntilLoaded() {
        visible(CHECKOUT_BUTTON);
    }

    public List<String> itemNames() {
        waitUntilLoaded();
        return texts(ITEM_NAMES);
    }

    public boolean isEmpty() {
        waitUntilLoaded();
        return isGone(ITEMS);
    }

    public void removeItem(Product product) {
        click(InventoryPage.removeButton(product));
    }

    public void checkout() {
        click(CHECKOUT_BUTTON);
    }

    public void checkoutByKeyboard() {
        new Keyboard(driver).activate(CHECKOUT_BUTTON);
    }
}
