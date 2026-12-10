package io.github.kal9941.saucedemo.steps;

import io.cucumber.java.DataTableType;
import io.cucumber.java.ParameterType;
import io.github.kal9941.saucedemo.data.Product;

/** Turns product names written in the features into catalog entries, failing fast on a typo. */
public class ParameterTypes {

    @ParameterType(name = "product", value = "\"([^\"]+)\"")
    public Product product(String name) {
        return Product.byName(name);
    }

    @DataTableType
    public Product productRow(String name) {
        return Product.byName(name);
    }
}
