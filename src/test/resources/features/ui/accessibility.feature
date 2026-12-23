@ui
Feature: Accessibility
  Every page is checked against the rules of axe-core. A serious or critical violation fails; the
  moderate ones are known defects of the app and go to the report.

  Scenario: Should have no serious or critical violation on the login page
    Given I am on the login page
    Then the page has no serious or critical accessibility violation

  @authenticated
  Scenario Outline: Should have no serious or critical violation on the <page> page
    Given I go to the "<page>" page with a product in the cart
    Then the page has no serious or critical accessibility violation

    Examples:
      | page                 |
      | inventory            |
      | product details      |
      | cart                 |
      | customer information |
      | order overview       |
      | order confirmation   |
