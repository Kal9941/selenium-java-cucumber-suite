package io.github.kal9941.saucedemo.support;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Money helpers: exact decimal arithmetic, never floating point. */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("\\$\\s*(\\d+(?:\\.\\d{1,2})?)");

    private Money() {
    }

    /** Extracts the amount from a label such as {@code "Item total: $39.98"}. */
    public static BigDecimal parse(String label) {
        Matcher matcher = AMOUNT.matcher(label);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No $ amount in '" + label + "'");
        }
        return cents(new BigDecimal(matcher.group(1)));
    }

    /** Rounds to cents, half up (the way SauceDemo rounds the tax). */
    public static BigDecimal cents(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
