@employees @validation
Feature: Employee validation
  The API answers 422 Invalid Parameter and names the offending fields.

  Background:
    Given I am logged in as the demo administrator

  Scenario: A duplicate employee id is rejected
    Given an employee exists with:
      | first name  | First      |
      | last name   | Holder     |
      | employee id | FH{unique} |
    When I create an employee with the same employee id
    Then the response status is 422
    And the response contains the fields:
      | error.message | Invalid Parameter |
    And the invalid parameters are:
      | employeeId |

  Scenario: A missing first name is rejected
    When I create an employee without a first name
    Then the response status is 422
    And the invalid parameters are:
      | firstName |

  Scenario: An employee id longer than ten characters is rejected
    When I create an employee with:
      | first name  | Long            |
      | last name   | Identifier      |
      | employee id | TOOLONG{unique} |
    Then the response status is 422
    And the invalid parameters are:
      | employeeId |
