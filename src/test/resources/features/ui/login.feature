@ui
Feature: Authentication
  Login scenarios start logged out: they do not reuse the shared session.

  Background:
    Given I am on the login page

  Scenario: Should log in with valid credentials and land on the inventory
    When I log in as the "standard" user with the valid password
    Then I land on the inventory page titled "Products"

  Scenario: Should reject a locked out user
    When I log in as the "locked out" user with the valid password
    Then the login error reads "Epic sadface: Sorry, this user has been locked out."
    And I am not on the inventory page

  Scenario: Should reject invalid credentials
    When I log in with username "invalid_user" and password "invalid_password"
    Then the login error reads "Epic sadface: Username and password do not match any user in this service"

  Scenario: Should require the username when both fields are empty
    When I submit the login form with both fields empty
    Then the login error reads "Epic sadface: Username is required"

  Scenario: Should require the password when only the username is provided
    When I log in as the "standard" user without a password
    Then the login error reads "Epic sadface: Password is required"

  Scenario: Should require the username when only the password is provided
    When I log in with only the valid password
    Then the login error reads "Epic sadface: Username is required"

  Scenario: Should block direct access to the inventory without a session
    When I open the inventory page directly
    Then the login error reads "Epic sadface: You can only access '/inventory.html' when you are logged in."
    And the login button is visible

  @security
  Rule: Authentication security
    Hostile input is rejected as plain invalid credentials, never executed or reflected.

    Scenario Outline: Should reject <payload> without executing or leaking it
      Given any JavaScript dialog on the page is being recorded
      When I log in using the "<payload>" payload as username and password
      Then the login error reads "Epic sadface: Username and password do not match any user in this service"
      And I am not on the inventory page
      And no JavaScript dialog was opened

      Examples:
        | payload                       |
        | special characters            |
        | SQL injection                 |
        | XSS script tag                |
        | oversized input (1,000 chars) |
        | whitespace only               |
