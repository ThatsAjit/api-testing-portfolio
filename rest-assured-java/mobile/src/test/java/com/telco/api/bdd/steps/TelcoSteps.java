package com.telco.api.bdd.steps;

import com.telco.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class TelcoSteps {

    private final ScenarioContext ctx;

    public TelcoSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I fetch subscriber {string}")
    public void iFetchSubscriber(String msisdn) {
        ctx.lastResponse(ctx.api().subscriber(msisdn));
    }

    @When("I list the plans")
    public void iListThePlans() {
        ctx.lastResponse(ctx.api().plans());
    }

    @When("I fetch plan {string}")
    public void iFetchPlan(String code) {
        ctx.lastResponse(ctx.api().plan(code));
    }

    @When("I top up subscriber {string} by {double}")
    public void iTopUpSubscriberBy(String msisdn, double amount) {
        ctx.lastResponse(ctx.api().topUp(msisdn, amount));
    }

    @When("I change subscriber {string} to plan {string}")
    public void iChangeSubscriberToPlan(String msisdn, String planCode) {
        ctx.lastResponse(ctx.api().changePlan(msisdn, planCode));
    }

    @When("I activate SIM {string}")
    public void iActivateSim(String iccid) {
        ctx.lastResponse(ctx.api().activateSim(iccid));
    }

    @When("I fetch the {string} usage of subscriber {string}")
    public void iFetchTheUsageOfSubscriber(String period, String msisdn) {
        ctx.lastResponse(ctx.api().usage(msisdn, period));
    }

    @Then("the plan list has {int} plans each with a code, a name and a monthly price")
    public void thePlanListHasPlans(int count) {
        Response r = ctx.lastResponse();
        List<String> codes = r.path("plans.code");
        List<String> names = r.path("plans.name");
        List<Number> prices = r.path("plans.monthlyPrice");
        assertEquals(codes.size(), count, "plans.size");
        assertTrue(codes.stream().noneMatch(String::isBlank) && names.stream().noneMatch(String::isBlank)
                && prices.stream().allMatch(p -> p.doubleValue() > 0), "Incomplete plan in " + r.asString());
    }

    @Then("the data used is within the data allowance")
    public void theDataUsedIsWithinTheDataAllowance() {
        Response r = ctx.lastResponse();
        int used = r.path("dataUsedMb");
        int allowance = r.path("dataAllowanceMb");
        assertTrue(used <= allowance, "used " + used + " MB of " + allowance + " MB");
    }
}
