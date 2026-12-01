package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import com.shop.api.config.ConfigReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class AuthSteps {

    private final ScenarioContext ctx;

    public AuthSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I am logged in as the demo user")
    public void iAmLoggedInAsTheDemoUser() {
        ctx.token(ctx.auth().accessToken(ConfigReader.get("demo.username"), ConfigReader.get("demo.password")));
    }

    @Given("I am not logged in")
    public void iAmNotLoggedIn() {
        ctx.token(null);
    }

    @When("I log in with the demo credentials")
    public void iLogInWithTheDemoCredentials() {
        ctx.lastResponse(ctx.auth().login(ConfigReader.get("demo.username"), ConfigReader.get("demo.password")));
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        ctx.lastResponse(ctx.auth().login(username, password));
    }

    @When("I request my profile")
    public void iRequestMyProfile() {
        ctx.lastResponse(ctx.auth().me(ctx.token()));
    }

    @Then("the response contains an access token and a refresh token")
    public void theResponseContainsTokens() {
        String access = ctx.lastResponse().path("accessToken");
        String refresh = ctx.lastResponse().path("refreshToken");
        assertNotNull(access, "accessToken missing");
        assertNotNull(refresh, "refreshToken missing");
        assertTrue(access.split("\\.").length == 3, "accessToken is not a JWT: " + access);
    }

    @Then("the profile belongs to the demo user")
    public void theProfileBelongsToTheDemoUser() {
        assertEquals(ctx.lastResponse().path("username"), ConfigReader.get("demo.username"));
    }
}
