@accounts
Feature: Accounts
  Accounts are read by id or listed per customer. Every call carries the X-Api-Key header.

  Scenario: An account can be fetched by id
    When I fetch account "ACC-1001"
    Then the response status is 200
    And the response content type is JSON
    And the response matches the schema "account.json"
    And the response contains the fields:
      | accountId | ACC-1001 |
      | holder    | Priya Sen |
      | type      | SAVINGS  |
      | currency  | INR      |
      | balance   | 2500.0   |

  Scenario: An unknown account returns 404 with an error code
    When I fetch account "ACC-9999"
    Then the response status is 404
    And the response matches the schema "error.json"
    And the error code is "ACCOUNT_NOT_FOUND"
    And the error message is "Account ACC-9999 not found"

  Scenario: A customer's accounts are listed
    When I list the accounts of customer "CUST-1"
    Then the response status is 200
    And the account list has 2 accounts all owned by "CUST-1"

  Scenario: Calls without an API key are rejected
    Given I call the API without an API key
    When I fetch account "ACC-1001"
    Then the response status is 401
    And the error code is "UNAUTHORIZED"
