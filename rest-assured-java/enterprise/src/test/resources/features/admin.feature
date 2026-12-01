@admin
Feature: Administration
  Job titles and system users under /api/v2/admin.

  Background:
    Given I am logged in as the demo administrator

  Scenario: Job titles are listed with ids and names
    When I list 5 job titles
    Then the response status is 200
    And the job title list is not empty and every entry has an id and a title

  Scenario: A job title can be created and deleted
    When I create a job title "API Automation Lead {unique}"
    Then the response status is 200
    And the response echoes the created job title
    When I delete that job title
    Then the response status is 200
    And the deleted ids are returned

  Scenario: A duplicate job title is rejected
    When I create a job title "Duplicate Title {unique}"
    Then the response status is 200
    When I create a job title with the same name again
    Then the response status is 422
    And the invalid parameters are:
      | title |

  Scenario: The administrator account is listed with the Admin role
    When I look up the system user "Admin"
    Then the response status is 200
    And the user list contains a user named "Admin" with role "Admin"
