package io.github.kal9941.saucedemo.data;

import java.util.Locale;
import net.datafaker.Faker;

/** Test data built at run time, so no scenario depends on a fixed record ({@code [R-TIMELESS]}). */
public final class Factories {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(() -> new Faker(Locale.US));

    private Factories() {
    }

    public record CheckoutCustomer(String firstName, String lastName, String postalCode) {

        /** Copy of this customer with one field left empty, to exercise a required-field rule. */
        public CheckoutCustomer without(String field) {
            return switch (field) {
                case "firstName" -> new CheckoutCustomer(null, lastName, postalCode);
                case "lastName" -> new CheckoutCustomer(firstName, null, postalCode);
                case "postalCode" -> new CheckoutCustomer(firstName, lastName, null);
                default -> throw new IllegalArgumentException("Unknown checkout field '" + field + "'");
            };
        }
    }

    /** Body accepted by JSONPlaceholder {@code POST/PUT /users}. */
    public record UserPayload(String name, String username, String email, String phone, String website) {
    }

    public static CheckoutCustomer checkoutCustomer() {
        Faker faker = FAKER.get();
        return new CheckoutCustomer(faker.name().firstName(), faker.name().lastName(), faker.address().zipCode());
    }

    public static UserPayload userPayload() {
        Faker faker = FAKER.get();
        String username = faker.credentials().username();
        return new UserPayload(
                faker.name().fullName(),
                username,
                faker.internet().emailAddress(),
                faker.phoneNumber().phoneNumber(),
                faker.internet().domainName());
    }
}
