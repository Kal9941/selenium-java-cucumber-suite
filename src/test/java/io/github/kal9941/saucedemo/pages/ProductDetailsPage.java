package io.github.kal9941.saucedemo.pages;

import io.github.kal9941.saucedemo.data.Product;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page of a single product. */
public class ProductDetailsPage extends BasePage {

    private static final By NAME = testId("inventory-item-name");
    private static final By BACK_BUTTON = testId("back-to-products");

    private final Product product;

    public ProductDetailsPage(WebDriver driver, Product product) {
        super(driver);
        this.product = product;
    }

    @Override
    protected String path() {
        return "/inventory-item.html?id=" + product.inventoryId();
    }

    @Override
    public void open() {
        super.open();
        visible(BACK_BUTTON);
    }

    public String productName() {
        return text(NAME);
    }
}
