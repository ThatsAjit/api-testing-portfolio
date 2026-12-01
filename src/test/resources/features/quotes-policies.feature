@quotes @policies
Feature: Quotes and policies
  A quote prices the cover; a policy is bought from a quote and can be cancelled.

  Scenario: A comprehensive quote for an experienced driver uses the base premium
    When I request a "COMPREHENSIVE" quote for a driver aged 40
    Then the response status is 201
    And the response matches the schema "quote.json"
    And the "quoteId" starts with "QT-"
    And the response contains the fields:
      | basePremium          | 1200.0 |
      | youngDriverSurcharge | 0.0    |
      | premium              | 1200.0 |

  Scenario: A young driver pays a surcharge
    When I request a "COMPREHENSIVE" quote for a driver aged 22
    Then the response status is 201
    And the response contains the fields:
      | youngDriverSurcharge | 600.0  |
      | premium              | 1800.0 |

  Scenario: Third-party cover is cheaper
    When I request a "THIRD_PARTY" quote for a driver aged 40
    Then the response status is 201
    And the response contains the fields:
      | coverage | THIRD_PARTY |
      | premium  | 450.0       |

  Scenario: A quote without a coverage type is rejected
    When I request a quote without a coverage for a driver aged 40
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"

  Scenario: A policy is issued from a fresh quote
    When I request a "THIRD_PARTY" quote for a driver aged 35
    Then the response status is 201
    And I remember "quoteId" from the response as "quoteId"
    When I buy a policy from the remembered quote for "Meera Krishnan"
    Then the response status is 201
    And the response matches the schema "policy.json"
    And the "policyNumber" starts with "POL-"
    And the response contains the fields:
      | status  | ACTIVE    |
      | quoteId | {quoteId} |

  Scenario: A policy cannot be issued from an expired quote
    When I buy a policy from quote "QT-EXPIRED" for "Meera Krishnan"
    Then the response status is 410
    And the error code is "QUOTE_EXPIRED"

  Scenario: A policy can be fetched by number
    When I fetch policy "POL-7001"
    Then the response status is 200
    And the response matches the schema "policy.json"
    And the response contains the fields:
      | holder | Meera Krishnan |
      | status | ACTIVE         |

  Scenario: Cancelling a policy changes its status
    When I cancel policy "POL-7001"
    Then the response status is 200
    And the response contains the fields:
      | status | CANCELLED |
    When I fetch policy "POL-7001"
    Then the response contains the fields:
      | status | CANCELLED |

  Scenario: Calls without an API key are rejected
    Given I call the API without an API key
    When I fetch policy "POL-7001"
    Then the response status is 401
    And the error code is "UNAUTHORIZED"
