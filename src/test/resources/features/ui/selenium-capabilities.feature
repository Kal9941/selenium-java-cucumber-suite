@ui
Feature: Selenium capabilities
  What SauceDemo does not have, on the test pages of the Selenium project. Expected results are the
  behavior measured on those pages.

  Rule: Forms

    Scenario: Should submit every kind of form field
      Given I am on the web form
      When I fill every kind of field
      And I submit the web form
      Then the form was received with the values I chose

    Scenario: Should not change disabled and read-only fields
      Given I am on the web form
      When I type in the editable, the disabled and the read-only field
      Then only the editable field changes

  Rule: Page inside the page

    Scenario: Should tick a checkbox inside a shadow root
      Given I am on the shadow root page
      And an ordinary search does not find the checkbox
      When I tick the checkbox inside the shadow root
      Then the checkbox is ticked

    Scenario: Should submit a form inside a frame without leaving the page
      Given I am on the page with a frame
      When I submit the form inside the frame
      Then only the frame shows "Success!"

  Rule: Mouse gestures

    Scenario: Should drop a box on its target
      Given I am on the mouse page
      And the box is away from its target
      When I drag the box to its target
      Then the page reports the drop
      And the box is over its target

    Scenario: Should tell right click and double click apart
      Given I am on the mouse page
      When I right-click the field
      Then the page reports "context-clicked"
      When I double-click the field
      Then the page reports "double-clicked"

  Rule: Files

    Scenario: Should hand the content of a chosen file to the page
      Given I am on the web form
      When I choose a text file to upload
      Then the page reads the name and the content of that file

    Scenario: Should download files with their content intact
      Given I am on the downloads page
      When I download every file
      Then these files are downloaded, identical to the ones on the server:
        | file_1.txt                   |
        | file_2.jpg                   |
        | file-with-space 0 & _ ' ~.txt |

  Rule: Passkeys

    # Firefox never answers the registration with a virtual authenticator.
    @no-firefox
    Scenario: Should register a passkey and log in with it
      Given the browser has a virtual authenticator
      And I am on the passkey page
      When I register a passkey
      Then the authenticator holds one passkey for the site
      And the site accepts a login with that passkey
