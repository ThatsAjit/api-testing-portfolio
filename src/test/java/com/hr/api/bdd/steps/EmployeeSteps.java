package com.hr.api.bdd.steps;

import com.hr.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class EmployeeSteps {

    private final ScenarioContext ctx;

    public EmployeeSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** Employee ids are at most 10 characters and must be unique on the shared demo: a short time-based suffix. */
    private static String unique(String value) {
        return value.replace("{unique}", Long.toString(System.currentTimeMillis() % 100_000_000L, 36).toUpperCase());
    }

    private static Map<String, Object> payload(Map<String, String> row) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("firstName", unique(row.getOrDefault("first name", "")));
        body.put("middleName", row.getOrDefault("middle name", ""));
        body.put("lastName", unique(row.getOrDefault("last name", "")));
        body.put("employeeId", unique(row.getOrDefault("employee id", "")));
        return body;
    }

    private void create(Map<String, String> row) {
        Map<String, Object> body = payload(row);
        ctx.employeePayload(body);
        Response r = ctx.employees().create(body);
        ctx.lastResponse(r);
        if (r.statusCode() == 200 && r.path("data.empNumber") != null) {
            ctx.employeeNumber(r.path("data.empNumber"));
        }
    }

    @Given("an employee exists with:")
    public void anEmployeeExistsWith(Map<String, String> row) {
        create(row);
        assertEquals(ctx.lastResponse().statusCode(), 200, "Could not create employee: " + ctx.lastResponse().asString());
    }

    @When("I create an employee with:")
    public void iCreateAnEmployeeWith(Map<String, String> row) {
        create(row);
    }

    @When("I create an employee with the same employee id")
    public void iCreateAnEmployeeWithTheSameEmployeeId() {
        Map<String, Object> body = new LinkedHashMap<>(ctx.employeePayload());
        body.put("firstName", "Duplicate");
        ctx.lastResponse(ctx.employees().create(body));
    }

    @When("I create an employee without a first name")
    public void iCreateAnEmployeeWithoutAFirstName() {
        ctx.lastResponse(ctx.employees().create(Map.of("lastName", "NoFirstName", "employeeId", unique("NF{unique}"))));
    }

    @When("I list {int} employees")
    public void iListEmployees(int limit) {
        ctx.lastResponse(ctx.employees().list(limit));
    }

    @When("I search employees by that employee id")
    public void iSearchEmployeesByThatEmployeeId() {
        ctx.lastResponse(ctx.employees().search((String) ctx.employeePayload().get("employeeId")));
    }

    @When("I fetch that employee")
    public void iFetchThatEmployee() {
        ctx.lastResponse(ctx.employees().get(ctx.employeeNumber()));
    }

    @When("I fetch employee number {int}")
    public void iFetchEmployeeNumber(int n) {
        ctx.lastResponse(ctx.employees().get(n));
    }

    @When("I fetch that employee's personal details")
    public void iFetchThatEmployeesPersonalDetails() {
        ctx.lastResponse(ctx.employees().personalDetails(ctx.employeeNumber()));
    }

    @When("I update that employee's personal details with:")
    public void iUpdateThatEmployeesPersonalDetailsWith(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("firstName", fields.getOrDefault("first name", String.valueOf(ctx.employeePayload().get("firstName"))));
        body.put("middleName", fields.getOrDefault("middle name", ""));
        body.put("lastName", fields.getOrDefault("last name", String.valueOf(ctx.employeePayload().get("lastName"))));
        body.put("otherId", fields.getOrDefault("other id", ""));
        body.put("drivingLicenseNo", fields.getOrDefault("driving licence", ""));
        if (fields.containsKey("gender")) {
            body.put("gender", fields.get("gender").equalsIgnoreCase("male") ? 1 : 2);
        }
        ctx.lastResponse(ctx.employees().updatePersonalDetails(ctx.employeeNumber(), body));
    }

    @When("I delete that employee")
    public void iDeleteThatEmployee() {
        ctx.lastResponse(ctx.employees().delete(List.of(ctx.employeeNumber())));
        ctx.createdEmployees().remove(Integer.valueOf(ctx.employeeNumber()));
    }

    @Then("the response contains an employee number")
    public void theResponseContainsAnEmployeeNumber() {
        Integer n = ctx.lastResponse().path("data.empNumber");
        assertTrue(n != null && n > 0, "No empNumber in " + ctx.lastResponse().asString());
    }

    @Then("the returned employee matches what was sent")
    public void theReturnedEmployeeMatchesWhatWasSent() {
        Response r = ctx.lastResponse();
        Map<String, Object> expected = ctx.employeePayload();
        for (String key : List.of("firstName", "lastName", "employeeId")) {
            assertEquals(r.path("data." + key), expected.get(key), "Field " + key);
        }
    }

    @Then("the employee list has {int} rows and reports a total of at least {int}")
    public void theEmployeeListHasRows(int rows, int minTotal) {
        List<Object> data = ctx.lastResponse().path("data");
        int total = ctx.lastResponse().path("meta.total");
        assertEquals(data.size(), rows, "rows");
        assertTrue(total >= minTotal, "total was " + total);
    }

    @Then("the search result is exactly that employee")
    public void theSearchResultIsExactlyThatEmployee() {
        List<Integer> numbers = ctx.lastResponse().path("data.empNumber");
        assertEquals(numbers, List.of(ctx.employeeNumber()), "search result");
    }

    @Then("the invalid parameters are:")
    public void theInvalidParametersAre(List<String> keys) {
        List<String> actual = ctx.lastResponse().path("error.data.invalidParamKeys");
        assertEquals(actual, keys, "invalidParamKeys in " + ctx.lastResponse().asString());
    }

    @Then("fetching that employee returns {int}")
    public void fetchingThatEmployeeReturns(int status) {
        assertEquals(ctx.employees().get(ctx.employeeNumber()).statusCode(), status);
    }
}
