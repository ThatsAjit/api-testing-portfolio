@carts
Feature: Shopping carts
  A cart is created from product lines; the API computes line totals, cart totals and discounts.

  Scenario: Creating a cart computes quantities and totals
    When user 1 creates a cart with:
      | product id | quantity |
      | 1          | 2        |
      | 5          | 1        |
      | 16         | 3        |
    Then the response status is 201
    And the response matches the schema "cart.json"
    And the cart has 3 product lines and 6 items in total
    And each cart line total equals price times quantity
    And the cart total equals the sum of the line totals
    And the discounted total is lower than the cart total

  Scenario: An existing cart can be fetched by id
    When I fetch cart 1
    Then the response status is 200
    And the response matches the schema "cart.json"
    And the response contains the fields:
      | id     | 1   |
      | userId | 1   |

  Scenario: A user's carts all belong to that user
    When I list the carts of user 1
    Then the response status is 200
    And every cart belongs to user 1
