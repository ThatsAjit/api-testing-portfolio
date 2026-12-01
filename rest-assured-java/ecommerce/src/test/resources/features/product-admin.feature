@products @admin
Feature: Product administration
  Add, update and delete are simulated by the demo API: it validates and echoes the change but does not persist it.

  Scenario: Adding a product returns a new id and echoes the product
    When I add a product with:
      | title    | Portfolio Test Kettle |
      | price    | 49.5                  |
      | category | kitchen-accessories   |
    Then the response status is 201
    And the response contains a product id greater than 194
    And the response contains the fields:
      | title    | Portfolio Test Kettle |
      | price    | 49.5                  |
      | category | kitchen-accessories   |

  Scenario: Updating a product changes the given fields and keeps the rest
    When I update product 1 with:
      | price | 12.5 |
    Then the response status is 200
    And the response contains the fields:
      | id    | 1                             |
      | title | Essence Mascara Lash Princess |
      | price | 12.5                          |

  Scenario: Deleting a product marks it as deleted
    When I delete product 1
    Then the response status is 200
    And the product is marked as deleted
