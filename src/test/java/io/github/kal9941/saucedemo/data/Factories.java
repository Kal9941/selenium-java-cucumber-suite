package io.github.kal9941.saucedemo.data;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    /** An option of the web form's list: the label a person sees and the value the form sends. */
    public record SelectOption(String label, String value) {
    }

    /** One value for each kind of field of the Selenium web form; {@code level} goes from 0 to 10. */
    public record WebFormData(String text, String password, String lines, SelectOption option, String city, String color,
                              String date, int level) {
    }

    private static <T> T anyOf(List<T> values) {
        return values.get(FAKER.get().number().numberBetween(0, values.size()));
    }

    public static WebFormData webFormData() {
        Faker faker = FAKER.get();
        return new WebFormData(
                faker.name().fullName(),
                faker.credentials().password(),
                faker.lorem().sentence() + "\n" + faker.lorem().sentence(),
                anyOf(List.of(new SelectOption("One", "1"), new SelectOption("Two", "2"), new SelectOption("Three", "3"))),
                anyOf(List.of("San Francisco", "New York", "Seattle", "Los Angeles", "Chicago")),
                faker.color().hex().toLowerCase(Locale.ROOT),
                LocalDate.now().plusDays(faker.number().numberBetween(1, 300)).format(DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US)),
                anyOf(List.of(0, 1, 2, 3, 4, 6, 7, 8, 9, 10))); // never 5, the value the page starts with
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
