package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CartSteps {

    private final ScenarioContext ctx;

    public CartSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** Table columns: product id, quantity. */
    @When("user {int} creates a cart with:")
    public void userCreatesACartWith(int userId, List<Map<String, String>> rows) {
        List<Map<String, Object>> lines = new ArrayList<>();
        for (Map<String, String> row : rows) {
            lines.add(Map.of("id", Integer.parseInt(row.get("product id")), "quantity", Integer.parseInt(row.get("quantity"))));
        }
        ctx.lastResponse(ctx.carts().add(userId, lines));
    }

    @When("I fetch cart {int}")
    public void iFetchCart(int id) {
        ctx.lastResponse(ctx.carts().get(id));
    }

    @When("I list the carts of user {int}")
    public void iListTheCartsOfUser(int userId) {
        ctx.lastResponse(ctx.carts().forUser(userId));
    }

    @Then("the cart has {int} product lines and {int} items in total")
    public void theCartHasProductLinesAndItems(int lines, int items) {
        Response r = ctx.lastResponse();
        assertEquals((int) r.path("totalProducts"), lines, "totalProducts");
        assertEquals((int) r.path("totalQuantity"), items, "totalQuantity");
        List<Object> products = r.path("products");
        assertEquals(products.size(), lines, "products.size");
    }

    @Then("each cart line total equals price times quantity")
    public void eachCartLineTotalEqualsPriceTimesQuantity() {
        List<Map<String, Object>> products = ctx.lastResponse().path("products");
        for (Map<String, Object> p : products) {
            double price = ((Number) p.get("price")).doubleValue();
            int quantity = ((Number) p.get("quantity")).intValue();
            double total = ((Number) p.get("total")).doubleValue();
            assertEquals(total, price * quantity, 0.011, "line total of " + p.get("title"));
        }
    }

    @Then("the cart total equals the sum of the line totals")
    public void theCartTotalEqualsTheSumOfTheLineTotals() {
        Response r = ctx.lastResponse();
        List<Float> lineTotals = r.path("products.total");
        double sum = lineTotals.stream().mapToDouble(Float::doubleValue).sum();
        double total = ((Number) r.path("total")).doubleValue();
        assertEquals(total, sum, 0.011, "cart total");
    }

    @Then("the discounted total is lower than the cart total")
    public void theDiscountedTotalIsLowerThanTheCartTotal() {
        Response r = ctx.lastResponse();
        double total = ((Number) r.path("total")).doubleValue();
        double discounted = ((Number) r.path("discountedTotal")).doubleValue();
        assertTrue(discounted < total, "discountedTotal " + discounted + " vs total " + total);
    }

    @Then("every cart belongs to user {int}")
    public void everyCartBelongsToUser(int userId) {
        List<Integer> users = ctx.lastResponse().path("carts.userId");
        assertTrue(!users.isEmpty() && users.stream().allMatch(u -> u == userId), "userIds: " + users);
    }
}
