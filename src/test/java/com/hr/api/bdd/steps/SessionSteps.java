package com.hr.api.bdd.steps;

import com.hr.api.bdd.support.ScenarioContext;
import com.hr.api.config.ConfigReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class SessionSteps {

    private final ScenarioContext ctx;

    public SessionSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am logged in as the demo administrator")
    public void iAmLoggedInAsTheDemoAdministrator() {
        Response r = ctx.session().login(ConfigReader.get("demo.username"), ConfigReader.get("demo.password"));
        assertEquals(r.statusCode(), 302, "Login did not redirect: " + r.asString());
        assertTrue(r.header("Location").contains("/dashboard"), "Login failed, redirected to " + r.header("Location"));
    }

    @Given("I have no session")
    public void iHaveNoSession() {
        ctx.forgetSession();
    }

    @When("I log in with the demo credentials")
    public void iLogInWithTheDemoCredentials() {
        ctx.lastResponse(ctx.session().login(ConfigReader.get("demo.username"), ConfigReader.get("demo.password")));
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        ctx.lastResponse(ctx.session().login(username, password));
    }

    @When("I request my own employee record")
    public void iRequestMyOwnEmployeeRecord() {
        ctx.lastResponse(ctx.session().myself());
    }

    @Then("I am redirected to a page containing {string}")
    public void iAmRedirectedToAPageContaining(String fragment) {
        String location = ctx.lastResponse().header("Location");
        assertTrue(location != null && location.contains(fragment), "Location was " + location);
    }
}
