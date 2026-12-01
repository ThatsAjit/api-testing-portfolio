@session
Feature: Session and access control
  The HR API is protected by the web session: login sets the cookie that every API call must carry.

  Scenario: Logging in with the demo credentials redirects to the dashboard and opens the API
    When I log in with the demo credentials
    Then the response status is 302
    And I am redirected to a page containing "/dashboard"
    When I request my own employee record
    Then the response status is 200
    And the response matches the schema "employee.json"

  Scenario: Logging in with a wrong password returns to the login page
    When I log in with username "Admin" and password "not-the-password"
    Then the response status is 302
    And I am redirected to a page containing "/auth/login"

  Scenario: API calls without a session are rejected
    Given I have no session
    When I list 1 employees
    Then the response status is 401
    And the response matches the schema "error.json"
    And the response contains the fields:
      | error.message | Session expired |
