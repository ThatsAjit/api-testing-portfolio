@auth
Feature: Customer authentication
  Login returns a JWT; the profile endpoint needs it as a bearer token.

  Scenario: Logging in with the demo credentials returns tokens and the user
    When I log in with the demo credentials
    Then the response status is 200
    And the response matches the schema "login.json"
    And the response contains an access token and a refresh token
    And the response contains the fields:
      | username  | emilys |
      | firstName | Emily  |

  Scenario: Logging in with a wrong password is rejected
    When I log in with username "emilys" and password "not-the-password"
    Then the response status is 400
    And the response contains the fields:
      | message | Invalid credentials |

  Scenario: The profile endpoint returns the logged-in user
    Given I am logged in as the demo user
    When I request my profile
    Then the response status is 200
    And the profile belongs to the demo user

  Scenario: The profile endpoint rejects anonymous calls
    Given I am not logged in
    When I request my profile
    Then the response status is 401
    And the response contains the fields:
      | message | Access Token is required |
