@payments
Feature: Deposits, withdrawals and transfers
  Money movements are validated: positive amounts, sufficient funds, known accounts.

  Scenario: A deposit is booked and increases the balance
    When I deposit 500.0 into account "ACC-1001"
    Then the response status is 201
    And the response matches the schema "transaction.json"
    And the response contains the fields:
      | type         | CREDIT   |
      | amount       | 500.0    |
      | balanceAfter | 3000.0   |
    When I fetch account "ACC-1001"
    Then the response contains the fields:
      | balance | 3000.0 |

  Scenario: A deposit of zero is rejected
    When I deposit 0.0 into account "ACC-1001"
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
    And the response contains the fields:
      | error.fields[0] | amount |

  Scenario: A withdrawal within the balance is booked as a debit
    When I withdraw 300.0 from account "ACC-2002"
    Then the response status is 201
    And the response matches the schema "transaction.json"
    And the response contains the fields:
      | type   | DEBIT |
      | amount | 300.0 |

  Scenario: A withdrawal above the balance is refused
    When I withdraw 950.0 from account "ACC-2002"
    Then the response status is 422
    And the error code is "INSUFFICIENT_FUNDS"
    And the error message is "Insufficient funds: balance 800.00, requested 950.0"

  Scenario: A transfer between two accounts completes with a reference
    When I transfer 250.0 from "ACC-1001" to "ACC-2002"
    Then the response status is 201
    And the transaction reference starts with "TRF-"
    And the response contains the fields:
      | status      | COMPLETED |
      | fromAccount | ACC-1001  |
      | toAccount   | ACC-2002  |
      | amount      | 250.0     |

  Scenario: A transfer to an unknown account fails
    When I transfer 10.0 from "ACC-1001" to "ACC-9999"
    Then the response status is 404
    And the error code is "ACCOUNT_NOT_FOUND"

  Scenario: A transfer without a destination account is rejected
    When I transfer 10.0 from "ACC-1001" without a destination account
    Then the response status is 400
    And the error code is "VALIDATION_ERROR"
