package io.github.kal9941.saucedemo.data;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * SauceDemo product catalog, used as the expected-value oracle for catalog, sorting and
 * checkout total assertions. The slug is the one SauceDemo uses in its {@code data-test}
 * attributes (e.g. {@code add-to-cart-sauce-labs-backpack}).
 */
public enum Product {
    BACKPACK("sauce-labs-backpack", "Sauce Labs Backpack", "29.99"),
    BIKE_LIGHT("sauce-labs-bike-light", "Sauce Labs Bike Light", "9.99"),
    BOLT_T_SHIRT("sauce-labs-bolt-t-shirt", "Sauce Labs Bolt T-Shirt", "15.99"),
    FLEECE_JACKET("sauce-labs-fleece-jacket", "Sauce Labs Fleece Jacket", "49.99"),
    ONESIE("sauce-labs-onesie", "Sauce Labs Onesie", "7.99"),
    RED_T_SHIRT("test.allthethings()-t-shirt-(red)", "Test.allTheThings() T-Shirt (Red)", "15.99");

    /** SauceDemo applies a flat 8% tax on the item total. */
    public static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private final String slug;
    private final String displayName;
    private final BigDecimal price;

    Product(String slug, String displayName, String price) {
        this.slug = slug;
        this.displayName = displayName;
        this.price = new BigDecimal(price);
    }

    public String slug() {
        return slug;
    }

    public String displayName() {
        return displayName;
    }

    public BigDecimal price() {
        return price;
    }

    /** Resolves the name written in a feature file to the catalog entry. */
    public static Product byName(String name) {
        return Arrays.stream(values())
                .filter(product -> product.displayName.equals(name.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown product '" + name + "'; check the catalog in Product.java"));
    }
}
