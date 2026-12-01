package com.insurance.api.bdd.steps;

import com.insurance.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.testng.Assert.assertTrue;

public class InsuranceSteps {

    private static final Map<String, Object> VEHICLE = Map.of("make", "Honda", "model", "City", "year", 2022);

    private final ScenarioContext ctx;

    public InsuranceSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I request a {string} quote for a driver aged {int}")
    public void iRequestAQuoteForADriverAged(String coverage, int age) {
        ctx.lastResponse(ctx.api().quote(VEHICLE, age, coverage));
    }

    @When("I request a quote without a coverage for a driver aged {int}")
    public void iRequestAQuoteWithoutACoverage(int age) {
        ctx.lastResponse(ctx.api().quote(VEHICLE, age, null));
    }

    @When("I buy a policy from quote {string} for {string}")
    public void iBuyAPolicyFromQuoteFor(String quoteId, String holder) {
        ctx.lastResponse(ctx.api().buyPolicy(quoteId, holder));
    }

    @When("I buy a policy from the remembered quote for {string}")
    public void iBuyAPolicyFromTheRememberedQuoteFor(String holder) {
        ctx.lastResponse(ctx.api().buyPolicy(ctx.recall("quoteId"), holder));
    }

    @When("I fetch policy {string}")
    public void iFetchPolicy(String policyNumber) {
        ctx.lastResponse(ctx.api().policy(policyNumber));
    }

    @When("I cancel policy {string}")
    public void iCancelPolicy(String policyNumber) {
        ctx.lastResponse(ctx.api().cancelPolicy(policyNumber));
    }

    @When("I submit a claim of {double} on policy {string} for an incident on {string}")
    public void iSubmitAClaimOnPolicy(double amount, String policyNumber, String incidentDate) {
        ctx.lastResponse(ctx.api().submitClaim(policyNumber, incidentDate, amount));
    }

    @When("I submit a claim without an amount on policy {string}")
    public void iSubmitAClaimWithoutAnAmount(String policyNumber) {
        ctx.lastResponse(ctx.api().submitClaim(policyNumber, "2026-11-20", null));
    }

    @When("I fetch claim {string}")
    public void iFetchClaim(String claimId) {
        ctx.lastResponse(ctx.api().claim(claimId));
    }

    @Then("the {string} starts with {string}")
    public void theFieldStartsWith(String path, String prefix) {
        String value = ctx.lastResponse().path(path);
        assertTrue(value != null && value.startsWith(prefix), path + " was " + value);
    }
}
