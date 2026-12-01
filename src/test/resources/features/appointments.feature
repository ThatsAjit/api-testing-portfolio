@appointments
Feature: Appointments
  Patients book a slot with a doctor; a slot can only be booked once and bookings can be cancelled.

  Scenario: Booking a free slot creates the appointment
    When I book patient "PAT-100" with doctor "DOC-2" at "2027-01-20T11:00"
    Then the response status is 201
    And the response matches the schema "appointment.json"
    And the "appointmentId" starts with "APT-"
    And the response contains the fields:
      | status   | BOOKED           |
      | doctorId | DOC-2            |
      | slot     | 2027-01-20T11:00 |

  Scenario: Booking a taken slot is refused
    When I book patient "PAT-100" with doctor "DOC-1" at "2027-01-15T09:00"
    Then the response status is 409
    And the error code is "SLOT_TAKEN"

  Scenario: Booking for an unknown patient fails
    When I book patient "PAT-999" with doctor "DOC-2" at "2027-01-20T11:00"
    Then the response status is 404
    And the error code is "PATIENT_NOT_FOUND"

  Scenario: An appointment can be fetched by id
    When I fetch appointment "APT-500"
    Then the response status is 200
    And the response matches the schema "appointment.json"
    And the response contains the fields:
      | patientId | PAT-100 |
      | status    | BOOKED  |

  Scenario: Cancelling an appointment changes its status
    When I cancel appointment "APT-500"
    Then the response status is 200
    And the response contains the fields:
      | status | CANCELLED |
    When I fetch appointment "APT-500"
    Then the response contains the fields:
      | status | CANCELLED |

  Scenario: Cancelling twice is refused
    When I cancel appointment "APT-500"
    Then the response status is 200
    When I cancel appointment "APT-500"
    Then the response status is 409
    And the error code is "ALREADY_CANCELLED"

  Scenario: An unknown appointment returns 404
    When I fetch appointment "APT-1"
    Then the response status is 404
    And the error code is "APPOINTMENT_NOT_FOUND"
