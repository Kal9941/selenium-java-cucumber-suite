@ui
Feature: Advanced interaction
  The store is used through the keyboard, the mouse wheel, the position of the elements and
  several tabs. Expected results are the behavior measured on SauceDemo.

  Rule: Keyboard only

    Scenario: Should log in using only the keyboard
      Given I am on the login page
      When I log in as the "standard" user using only the keyboard
      Then I land on the inventory page titled "Products"

    @authenticated
    Scenario: Should add a product to the cart using only the keyboard
      Given I am logged in on the inventory page
      When I add "Sauce Labs Backpack" to the cart using only the keyboard
      Then the cart badge shows 1
      And the cart button of "Sauce Labs Backpack" reads "Remove"

    # Starts on the cart page: the cart icon cannot be reached with Tab (known SauceDemo defect).
    @authenticated
    Scenario: Should complete the checkout using only the keyboard
      Given I am logged in on the inventory page
      And the cart holds these products:
        | Sauce Labs Backpack |
      And I open the cart
      When I start the checkout from the cart using only the keyboard
      And I submit valid customer information using only the keyboard
      And I finish the order using only the keyboard
      Then the order confirmation reads "Thank you for your order!"
      And the cart badge is hidden

  @authenticated
  Rule: Mouse and position

    Scenario: Should highlight the product name under the mouse
      Given I am logged in on the inventory page
      And no product name is highlighted
      When I move the mouse over the name of "Sauce Labs Bike Light"
      Then only the name of "Sauce Labs Bike Light" is highlighted

    Scenario: Should reach the footer with the mouse wheel
      Given I am logged in on the inventory page
      And the footer is out of view
      When I scroll down to the footer with the mouse wheel
      Then the whole footer is in view

    Scenario: Should show each price below its name and the cart button beside it
      Given I am logged in on the inventory page
      Then below each product name is its catalog price, with its cart button to the right

  @authenticated
  Rule: Several tabs

    Scenario Outline: Should open <network> in a new tab and keep the store open
      Given I am logged in on the inventory page
      When I open the "<network>" link in the footer
      Then a new tab shows the "<network>" site
      When I close the new tab
      Then I land on the inventory page titled "Products"

      Examples:
        | network  |
        | X        |
        | Facebook |
        | LinkedIn |

    Scenario: Should show in one tab the cart changed in another
      Given I am logged in on the inventory page
      And the cart holds these products:
        | Sauce Labs Backpack   |
        | Sauce Labs Bike Light |
      When I open the cart in a second tab
      And I remove "Sauce Labs Backpack" on the cart page
      And I go back to the first tab
      And I reload the page
      Then the cart badge shows 1
      And the cart button of "Sauce Labs Backpack" reads "Add to cart"

    Scenario: Should require a new login in every tab after logging out in one
      Given I am logged in on the inventory page
      When I open the inventory in a second tab
      And I log out
      And I go back to the first tab
      And I open the inventory page directly
      Then the login error reads "Epic sadface: You can only access '/inventory.html' when you are logged in."
