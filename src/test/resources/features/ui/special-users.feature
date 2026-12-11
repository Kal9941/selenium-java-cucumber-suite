@ui
Feature: Special SauceDemo users

  Scenario: Should show the 404 placeholder image for every product to the problem user
    Given I log in as the "problem" user
    Then every product image is the 404 placeholder
    And the 404 placeholder image was served with status 200

  Scenario: Should ignore every sort order for the problem user without any error
    Given I log in as the "problem" user
    And any JavaScript dialog on the page is being recorded
    When I try to sort the products by "Name (Z to A)"
    Then the sort selection is still "az"
    And the inventory lists every catalog product in name order
    And the page raised no error
    When I try to sort the products by "Price (low to high)"
    Then the sort selection is still "az"
    And the inventory lists every catalog product in name order
    And the page raised no error
    When I try to sort the products by "Price (high to low)"
    Then the sort selection is still "az"
    And the inventory lists every catalog product in name order
    And no JavaScript dialog was opened
    And the page raised no error

  Scenario: Should silently drop the add-to-cart clicks of odd inventory ids for the problem user
    Given I log in as the "problem" user
    When I try to add every catalog product to the cart
    Then the cart badge counts only the products with an even inventory id
    And the products with an odd inventory id still offer "Add to cart"
    And the page raised no error

  Scenario: Should not keep the typed last name of the problem user and block the checkout
    Given I log in as the "problem" user
    When I start the checkout with "Sauce Labs Backpack" in the cart
    And I type a full customer information once
    Then the "lastName" field is empty
    When I continue the customer information form
    Then the checkout error reads "Error: Last Name is required"
    And I am still on the customer information step

  Scenario: Should warn that sorting is broken when the error user sorts the products
    Given I log in as the "error" user
    And any JavaScript dialog on the page is being recorded
    When I try to sort the products by "Name (Z to A)"
    Then a JavaScript dialog was opened saying "Sorting is broken! This error has been reported to Backtrace."
    And the sort selection is still "az"

  Scenario: Should raise a page error for every add-to-cart click of an odd inventory id for the error user
    Given I log in as the "error" user
    When I try to add every catalog product to the cart
    Then the page raised as many "Error: Failed to add item to the cart." errors as there are products with an odd inventory id
    And the cart badge counts only the products with an even inventory id

  Scenario: Should let the error user continue the checkout without a last name
    Given I log in as the "error" user
    When I start the checkout with "Sauce Labs Backpack" in the cart
    And I type a full customer information once
    Then the "lastName" field is empty
    When I continue the customer information form
    Then the order overview is shown

  Scenario: Should not complete the order for the error user
    Given I log in as the "error" user
    When I start the checkout with "Sauce Labs Backpack" in the cart
    And I type a full customer information once
    And I continue the customer information form
    And I finish the order trying to complete it
    Then I am still on the order overview
    And no order confirmation is shown
    And the page raised a "TypeError" error

  Scenario: Should log the performance glitch user in at least 3 seconds slower than the standard user
    When I time the login of the "standard" user
    And I log out
    And I time the login of the "performance glitch" user
    Then the login of the "performance glitch" user took at least 3000 ms longer than the one of the "standard" user

  Scenario: Should show inventory prices that are not the catalog prices to the visual user
    Given I log in as the "visual" user
    Then the inventory prices are not the catalog prices

  Scenario: Should charge the catalog price at checkout even though the visual user sees another price
    Given I log in as the "visual" user
    When I note the price the inventory shows for "Sauce Labs Backpack"
    And I start the checkout with "Sauce Labs Backpack" in the cart
    And I type a full customer information once
    And I continue the customer information form
    Then the item total is the catalog price of "Sauce Labs Backpack"
    And the item total is not the price the inventory showed for "Sauce Labs Backpack"

  Scenario: Should show the 404 placeholder image only for the first product to the visual user
    Given I log in as the "visual" user
    Then only the first product image is the 404 placeholder

  Scenario: Should misalign the add-to-cart button of the last product for the visual user
    Given I log in as the "visual" user
    Then the add-to-cart button of the last product is out of line with the other button in its column

  Scenario: Should move the cart icon out of line with the menu button for the visual user
    Given I log in as the "visual" user
    Then the cart icon is more than 2 px away from the vertical center of the menu button
