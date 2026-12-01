@topups @sims
Feature: Top-ups, plan changes and SIM activation

  Scenario: A top-up increases the balance
    When I top up subscriber "919800000001" by 200.0
    Then the response status is 201
    And the response matches the schema "topup.json"
    And the response contains the fields:
      | amount       | 200.0 |
      | balanceAfter | 320.0 |
    When I fetch subscriber "919800000001"
    Then the response contains the fields:
      | balance | 320.0 |

  Scenario: A top-up of zero is rejected
    When I top up subscriber "919800000001" by 0.0
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | amount |

  Scenario: A plan change is scheduled for the next day
    When I change subscriber "919800000001" to plan "PLAN-UNL"
    Then the response status is 200
    And the response contains the fields:
      | planCode | PLAN-UNL  |
      | status   | SCHEDULED |

  Scenario: Changing to an unknown plan fails
    When I change subscriber "919800000001" to plan "PLAN-X"
    Then the response status is 404
    And the error code is "PLAN_NOT_FOUND"

  Scenario: A new SIM is activated once
    When I activate SIM "8991000000000000001"
    Then the response status is 200
    And the response contains the fields:
      | status | ACTIVE       |
      | msisdn | 919800000777 |
    When I activate SIM "8991000000000000001"
    Then the response status is 409
    And the error code is "ALREADY_ACTIVE"
