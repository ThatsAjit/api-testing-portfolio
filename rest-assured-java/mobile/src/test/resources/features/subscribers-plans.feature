@subscribers @plans
Feature: Subscribers and plans
  Subscribers are looked up by mobile number; plans are listed and read by code.

  Scenario: A subscriber can be fetched by number
    When I fetch subscriber "919800000001"
    Then the response status is 200
    And the response matches the schema "subscriber.json"
    And the response contains the fields:
      | name      | Tanvi Mehta |
      | plan.code | PLAN-STD    |
      | balance   | 120.0       |

  Scenario: An unknown number returns 404
    When I fetch subscriber "919800009999"
    Then the response status is 404
    And the error code is "SUBSCRIBER_NOT_FOUND"

  Scenario: A malformed number is rejected
    When I fetch subscriber "12AB"
    Then the response status is 400
    And the error code is "INVALID_MSISDN"

  Scenario: The plan catalogue is listed
    When I list the plans
    Then the response status is 200
    And the plan list has 3 plans each with a code, a name and a monthly price

  Scenario: A plan can be fetched by code
    When I fetch plan "PLAN-UNL"
    Then the response status is 200
    And the response contains the fields:
      | name            | Unlimited |
      | dataAllowanceMb | 102400    |
      | monthlyPrice    | 799.0     |

  Scenario: An unknown plan returns 404
    When I fetch plan "PLAN-NOPE"
    Then the response status is 404
    And the error code is "PLAN_NOT_FOUND"

  Scenario: Monthly usage stays within the plan allowance
    When I fetch the "2026-11" usage of subscriber "919800000001"
    Then the response status is 200
    And the response contains the fields:
      | period | 2026-11 |
    And the data used is within the data allowance

  Scenario: Calls without an API key are rejected
    Given I call the API without an API key
    When I list the plans
    Then the response status is 401
    And the error code is "UNAUTHORIZED"
