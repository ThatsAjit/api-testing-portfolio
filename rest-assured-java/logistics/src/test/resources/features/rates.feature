@rates
Feature: Rate quotes
  A quote prices a parcel by weight and zone.

  Scenario: A domestic quote is priced per kilogram
    When I request a rate for 5.0 kg to the "DOMESTIC" zone
    Then the response status is 200
    And the response matches the schema "rate.json"
    And the response contains the fields:
      | zone        | DOMESTIC |
      | ratePerKg   | 4.5      |
      | price       | 22.5     |
      | transitDays | 2        |

  Scenario: An international quote uses the international rate
    When I request a rate for 5.5 kg to the "INTERNATIONAL" zone
    Then the response status is 200
    And the response contains the fields:
      | zone        | INTERNATIONAL |
      | price       | 68.75         |
      | transitDays | 7             |

  Scenario: A quote without a weight is rejected
    When I request a rate without a weight for the "DOMESTIC" zone
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | weightKg |

  Scenario: Calls without an API key are rejected
    Given I call the API without an API key
    When I request a rate for 5.0 kg to the "DOMESTIC" zone
    Then the response status is 401
    And the error code is "UNAUTHORIZED"
