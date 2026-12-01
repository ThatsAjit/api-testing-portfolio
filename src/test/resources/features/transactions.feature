@transactions
Feature: Transaction history
  The statement of an account can be listed in full or filtered by type.

  Scenario: The full statement lists every transaction
    When I list the transactions of account "ACC-1001"
    Then the response status is 200
    And the transaction list has 3 entries
    And every transaction has an id, a type, an amount and a date

  Scenario: The statement can be filtered to debits
    When I list the "DEBIT" transactions of account "ACC-1001"
    Then the response status is 200
    And the transaction list has 2 entries
    And every transaction has type "DEBIT"
