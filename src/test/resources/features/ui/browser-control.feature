@ui
Feature: Browser control
  The browser itself is changed through WebDriver BiDi: failing services, no network, a phone
  screen, a printed page. Expected results are the behavior measured on SauceDemo.

  Rule: Failing network

    Scenario: Should keep the catalog usable when the product images are unavailable
      Given I am on the login page
      And the product images answer with status 503
      When I log in as the "standard" user with the valid password
      Then no product image is displayed, only its product name
      When I add "Sauce Labs Backpack" to the cart
      Then the cart badge shows 1

    Scenario: Should log in while the telemetry service is unreachable
      Given the telemetry service is unreachable
      And I am on the login page
      When I log in as the "standard" user with the valid password
      Then I land on the inventory page titled "Products"
      And no telemetry call got through

    @authenticated
    Scenario: Should keep the cart working while the browser is offline
      Given I am logged in on the inventory page
      When the browser goes offline
      And I add "Sauce Labs Backpack" to the cart
      And I open the cart
      Then the cart badge shows 1
      And the cart contains exactly:
        | Sauce Labs Backpack |

  @authenticated
  Rule: Phone screen

    Scenario: Should list the products in one column on a phone screen
      Given I am logged in on the inventory page
      And the products are listed in 2 columns
      When I switch to a phone screen of 390 by 844
      Then the products are listed in 1 column

    Scenario: Should open the side menu over the whole phone screen and log out from it
      Given I am logged in on the inventory page
      When I switch to a phone screen of 390 by 844
      And I open the side menu
      Then the side menu covers the whole page width
      When I choose Logout in the side menu
      Then the login button is visible

  @authenticated
  Rule: Printing

    Scenario: Should print the order confirmation to PDF
      Given I am logged in on the inventory page
      And the cart holds these products:
        | Sauce Labs Backpack |
      And I start the checkout
      When I submit valid customer information
      And I finish the order
      And the order confirmation reads "Thank you for your order!"
      And I print the page to PDF
      Then the PDF contains "Checkout: Complete!"
      And the PDF contains "Thank you for your order!"
