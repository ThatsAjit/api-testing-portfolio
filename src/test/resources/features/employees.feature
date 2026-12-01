@employees
Feature: Employee records (PIM)
  Administrators create, find, update and delete employee records. The demo is shared, so every
  scenario creates its own employee with a unique id and deletes it afterwards.

  Background:
    Given I am logged in as the demo administrator

  Scenario: The employee list is paged and reports the total
    When I list 3 employees
    Then the response status is 200
    And the response matches the schema "employee-list.json"
    And the employee list has 3 rows and reports a total of at least 3

  Scenario: Creating an employee returns the record with an employee number
    When I create an employee with:
      | first name  | Asha       |
      | last name   | Verma      |
      | employee id | AV{unique} |
    Then the response status is 200
    And the response matches the schema "employee.json"
    And the response contains an employee number
    And the returned employee matches what was sent

  Scenario: A created employee can be found by employee id
    Given an employee exists with:
      | first name  | Kiran      |
      | last name   | Nair       |
      | employee id | KN{unique} |
    When I search employees by that employee id
    Then the response status is 200
    And the search result is exactly that employee

  Scenario: Personal details can be read and updated
    Given an employee exists with:
      | first name  | Dev        |
      | last name   | Menon      |
      | employee id | DM{unique} |
    When I fetch that employee's personal details
    Then the response status is 200
    And the response has the fields:
      | data.empNumber |
      | data.firstName |
      | data.lastName  |
    When I update that employee's personal details with:
      | first name | Devika |
      | gender     | female |
    Then the response status is 200
    And the response contains the fields:
      | data.firstName | Devika |
      | data.gender    | 2      |

  Scenario: Deleting an employee removes the record
    Given an employee exists with:
      | first name  | Temp       |
      | last name   | Worker     |
      | employee id | TW{unique} |
    When I delete that employee
    Then the response status is 200
    And fetching that employee returns 422

  Scenario: An unknown employee number is reported as an invalid parameter
    When I fetch employee number 99999999
    Then the response status is 422
    And the invalid parameters are:
      | empNumber |
