@ui @authenticated
Feature: Checkout

  Background:
    Given I am logged in on the inventory page
    And the cart holds these products:
      | Sauce Labs Backpack   |
      | Sauce Labs Bike Light |
    And I start the checkout

  Scenario: Should complete a purchase from cart to order confirmation
    When I submit valid customer information
    And I finish the order
    Then the order confirmation reads "Thank you for your order!"
    And the cart badge is hidden

  Scenario: Should calculate item total, 8% tax and grand total correctly
    When I submit valid customer information
    Then the overview lists the products in the cart
    # Independent oracle: expected values come from the catalog, not from the screen.
    And the item total, tax and grand total match the catalog prices

  Scenario Outline: Should require <field> before continuing
    When I submit customer information without the <field>
    Then the checkout error reads "<message>"
    And I am still on the customer information step

    Examples:
      | field      | message                        |
      | firstName  | Error: First Name is required  |
      | lastName   | Error: Last Name is required   |
      | postalCode | Error: Postal Code is required |
