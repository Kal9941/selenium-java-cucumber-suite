@ui @authenticated
Feature: Shopping cart

  Background:
    Given I am logged in on the inventory page

  Scenario: Should add an item and show it in the cart
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    Then the cart badge shows 1
    And the cart contains exactly:
      | Sauce Labs Backpack |

  Scenario: Should remove an item from the cart page and clear the badge
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    And I remove "Sauce Labs Backpack" on the cart page
    Then the cart badge is hidden
    And the cart is empty

  Scenario: Should increment the badge for each item added
    When I add "Sauce Labs Backpack" to the cart
    Then the cart badge shows 1
    When I add "Sauce Labs Bike Light" to the cart
    Then the cart badge shows 2

  Scenario: Should toggle the product button to "Remove" after adding it
    When I add "Sauce Labs Backpack" to the cart
    Then the cart button of "Sauce Labs Backpack" reads "Remove"
    And the "Add to cart" button of "Sauce Labs Backpack" is gone

  Scenario: Should remove an item from the inventory and restore "Add to cart"
    When I add "Sauce Labs Backpack" to the cart
    And I remove "Sauce Labs Backpack" on the inventory page
    Then the cart badge is hidden
    And the cart button of "Sauce Labs Backpack" reads "Add to cart"

  Scenario: Should keep the cart after a page reload
    When I add "Sauce Labs Backpack" to the cart
    And I add "Sauce Labs Onesie" to the cart
    And I reload the page
    Then the cart badge shows 2
    When I open the cart
    Then the cart contains exactly:
      | Sauce Labs Backpack |
      | Sauce Labs Onesie   |
