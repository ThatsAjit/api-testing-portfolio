@doctors @patients
Feature: Doctors and patients
  The clinic lists its doctors and registers patients before appointments can be booked.

  Scenario: All doctors are listed
    When I list all doctors
    Then the response status is 200
    And the doctor list has 3 doctors

  Scenario: Doctors can be filtered by specialty
    When I list doctors with specialty "Cardiology"
    Then the response status is 200
    And every listed doctor has specialty "Cardiology"

  Scenario: A patient can be fetched by id
    When I fetch patient "PAT-100"
    Then the response status is 200
    And the response matches the schema "patient.json"
    And the response contains the fields:
      | firstName   | Sunita     |
      | dateOfBirth | 1988-04-12 |

  Scenario: An unknown patient returns 404
    When I fetch patient "PAT-999"
    Then the response status is 404
    And the error code is "PATIENT_NOT_FOUND"
    And the error message is "Patient PAT-999 not found"

  Scenario: A new patient is registered with an id
    When I register a patient with:
      | firstName   | Arjun      |
      | lastName    | Pillai     |
      | dateOfBirth | 1995-09-30 |
      | phone       | +91 98000 22222 |
    Then the response status is 201
    And the response matches the schema "patient.json"
    And the "patientId" starts with "PAT-"
    And the response contains the fields:
      | firstName | Arjun |

  Scenario: Registering without a date of birth is rejected
    When I register a patient with:
      | firstName | Arjun  |
      | lastName  | Pillai |
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | dateOfBirth |

  Scenario: Calls without an API key are rejected
    Given I call the API without an API key
    When I list all doctors
    Then the response status is 401
    And the error code is "UNAUTHORIZED"
