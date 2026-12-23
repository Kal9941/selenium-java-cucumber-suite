@ui
Feature: Visual comparison
  A page is compared with a reference image of the same browser. The visual user, whose pages are
  broken on purpose, proves that the comparison sees a real defect.

  Scenario: Should match the reference image of the inventory
    Given I log in as the "standard" user
    And the screen has the size of the reference images
    Then the inventory page looks like its reference image

  Scenario: Should match the reference image of the cart
    Given I log in as the "standard" user
    And the screen has the size of the reference images
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    Then the cart page looks like its reference image

  Scenario: Should tell the visual user's inventory from the reference
    Given I log in as the "visual" user
    And the screen has the size of the reference images
    Then the inventory page does not look like its reference image

  Scenario: Should tell the visual user's cart from the reference
    Given I log in as the "visual" user
    And the screen has the size of the reference images
    When I add "Sauce Labs Backpack" to the cart
    And I open the cart
    Then the cart page does not look like its reference image
