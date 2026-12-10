@api
Feature: REST API · /users
  JSONPlaceholder is a fake API: mutations answer as if they succeeded but are not persisted.
  These scenarios validate status codes, contracts and echoed data, never state across requests.

  Scenario: Should list users with a valid contract (GET)
    When I request the list of users
    Then the response status is 200
    And the response is JSON
    And the body honors the "user-list" contract
    And every user id in the list is unique

  Scenario: Should fetch a single user by id (GET)
    When I request the user with id 1
    Then the response status is 200
    And the body honors the "user" contract
    And the returned user id is 1

  Scenario: Should return 404 for a user that does not exist (GET)
    When I request a user that does not exist
    Then the response status is 404
    And the body honors the "empty-object" contract

  Scenario: Should create a user and echo the payload (POST)
    Given a new user payload
    When I create the user
    Then the response status is 201
    And the body honors the "mutated-user" contract
    And the response echoes the payload with a generated id

  Scenario: Should replace a user (PUT)
    Given a new user payload
    When I replace the user with id 1
    Then the response status is 200
    And the body honors the "mutated-user" contract
    And the response echoes the payload with id 1

  Scenario: Should partially update a user and keep the other fields (PATCH)
    Given a new username
    When I patch the username of the user with id 1
    Then the response status is 200
    And the body honors the "user" contract
    And the response carries the new username and id 1

  Scenario: Should delete a user (DELETE)
    When I delete the user with id 1
    Then the response status is 200
    And the body honors the "empty-object" contract
