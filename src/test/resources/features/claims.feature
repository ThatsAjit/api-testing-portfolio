@claims
Feature: Claims
  Claims are accepted only on active policies and need a positive amount.

  Scenario: A claim on an active policy is submitted
    When I submit a claim of 2500.0 on policy "POL-7001" for an incident on "2026-11-20"
    Then the response status is 201
    And the "claimId" starts with "CLM-"
    And the response contains the fields:
      | policyNumber | POL-7001  |
      | amount       | 2500.0    |
      | status       | SUBMITTED |

  Scenario: A claim on a cancelled policy is refused
    When I cancel policy "POL-7001"
    Then the response status is 200
    When I submit a claim of 2500.0 on policy "POL-7001" for an incident on "2026-11-20"
    Then the response status is 422
    And the error code is "POLICY_INACTIVE"

  Scenario: A claim on an unknown policy fails
    When I submit a claim of 100.0 on policy "POL-0000" for an incident on "2026-11-20"
    Then the response status is 404
    And the error code is "POLICY_NOT_FOUND"

  Scenario: A claim without an amount is rejected
    When I submit a claim without an amount on policy "POL-7001"
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | amount |

  Scenario: A claim's status can be followed
    When I fetch claim "CLM-300"
    Then the response status is 200
    And the response contains the fields:
      | policyNumber | POL-7001     |
      | status       | UNDER_REVIEW |
      | amount       | 3200.0       |

  Scenario: An unknown claim returns 404
    When I fetch claim "CLM-1"
    Then the response status is 404
    And the error code is "CLAIM_NOT_FOUND"
