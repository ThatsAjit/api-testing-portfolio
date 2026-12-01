@shipments
Feature: Shipments
  Shipments are created with a tracking number and move through CREATED, IN_TRANSIT and DELIVERED.

  Scenario: Creating a shipment returns a tracking number
    When I create a shipment with:
      | sender    | Acme Parts  |
      | recipient | Blue Motors |
      | weightKg  | 3.2         |
      | service   | EXPRESS     |
    Then the response status is 201
    And the response matches the schema "shipment.json"
    And the "trackingNumber" starts with "SHP-"
    And the response contains the fields:
      | status  | CREATED |
      | service | EXPRESS |

  Scenario: Creating a shipment without a recipient is rejected
    When I create a shipment with:
      | sender   | Acme Parts |
      | weightKg | 3.2        |
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"

  Scenario: A shipment can be tracked by its number
    When I fetch shipment "SHP-1000"
    Then the response status is 200
    And the response matches the schema "shipment.json"
    And the response contains the fields:
      | status    | CREATED     |
      | recipient | Blue Motors |

  Scenario: An unknown tracking number returns 404
    When I fetch shipment "SHP-0000"
    Then the response status is 404
    And the error code is "SHIPMENT_NOT_FOUND"

  Scenario: A created shipment can be marked in transit and then delivered
    When I set shipment "SHP-1000" to "IN_TRANSIT"
    Then the response status is 200
    When I fetch shipment "SHP-1000"
    Then the response contains the fields:
      | status | IN_TRANSIT |
    When I set shipment "SHP-1000" to "DELIVERED"
    Then the response status is 200
    When I fetch shipment "SHP-1000"
    Then the response contains the fields:
      | status | DELIVERED |

  Scenario: A shipment cannot be delivered before it is in transit
    When I set shipment "SHP-1000" to "DELIVERED"
    Then the response status is 409
    And the error code is "INVALID_TRANSITION"

  Scenario: Tracking events are listed in order
    When I list the events of shipment "SHP-1000"
    Then the response status is 200
    And the event list has 3 events in chronological order
    And the last event status is "IN_TRANSIT"
