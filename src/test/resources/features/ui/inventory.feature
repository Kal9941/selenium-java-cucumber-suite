@ui @authenticated
Feature: Inventory

  Background:
    Given I am logged in on the inventory page

  Scenario: Should list the full product catalog
    Then the inventory lists every catalog product in name order

  Scenario: Should sort products by price from low to high
    When I sort the products by "Price (low to high)"
    Then the product prices are in ascending order
    And every catalog product is still listed

  Scenario: Should sort products by price from high to low
    When I sort the products by "Price (high to low)"
    Then the product prices are in descending order
    And every catalog product is still listed

  Scenario: Should sort products by name from Z to A
    When I sort the products by "Name (Z to A)"
    Then the product names are in reverse alphabetical order

  Scenario: Should log out and return to the login page
    When I log out
    Then the login button is visible
    And I am not on the inventory page
    # The session must be gone, not just hidden: protected pages redirect again.
    When I open the inventory page directly
    Then the login error mentions "when you are logged in"
