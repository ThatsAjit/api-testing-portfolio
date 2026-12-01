package com.hr.api.bdd.steps;

import com.hr.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class AdminSteps {

    private final ScenarioContext ctx;
    private String jobTitle;

    public AdminSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I list {int} job titles")
    public void iListJobTitles(int limit) {
        ctx.lastResponse(ctx.admin().jobTitles(limit));
    }

    @When("I create a job title {string}")
    public void iCreateAJobTitle(String title) {
        jobTitle = title.replace("{unique}", Long.toString(System.currentTimeMillis() % 100_000_000L, 36).toUpperCase());
        Response r = ctx.admin().createJobTitle(jobTitle, "Created by the API test suite");
        ctx.lastResponse(r);
        if (r.statusCode() == 200 && r.path("data.id") != null) {
            ctx.createdJobTitles().add(r.path("data.id"));
        }
    }

    @When("I create a job title with the same name again")
    public void iCreateAJobTitleWithTheSameNameAgain() {
        ctx.lastResponse(ctx.admin().createJobTitle(jobTitle, ""));
    }

    @When("I delete that job title")
    public void iDeleteThatJobTitle() {
        List<Integer> ids = List.copyOf(ctx.createdJobTitles());
        ctx.lastResponse(ctx.admin().deleteJobTitles(ids));
        ctx.createdJobTitles().clear();
    }

    @When("I list {int} system users")
    public void iListSystemUsers(int limit) {
        ctx.lastResponse(ctx.admin().users(limit));
    }

    @When("I look up the system user {string}")
    public void iLookUpTheSystemUser(String username) {
        ctx.lastResponse(ctx.admin().usersNamed(username));
    }

    @Then("the job title list is not empty and every entry has an id and a title")
    public void theJobTitleListIsNotEmpty() {
        List<Integer> ids = ctx.lastResponse().path("data.id");
        List<String> titles = ctx.lastResponse().path("data.title");
        assertTrue(!ids.isEmpty(), "No job titles");
        assertTrue(titles.stream().allMatch(t -> t != null && !t.isBlank()), "Blank titles in " + titles);
    }

    @Then("the response echoes the created job title")
    public void theResponseEchoesTheCreatedJobTitle() {
        assertEquals(ctx.lastResponse().path("data.title"), jobTitle);
    }

    @Then("the deleted ids are returned")
    public void theDeletedIdsAreReturned() {
        List<String> ids = ctx.lastResponse().path("data");
        assertTrue(!ids.isEmpty(), "No ids in " + ctx.lastResponse().asString());
    }

    @Then("the user list contains a user named {string} with role {string}")
    public void theUserListContainsAUserNamedWithRole(String username, String role) {
        List<String> names = ctx.lastResponse().path("data.userName");
        List<String> roles = ctx.lastResponse().path("data.userRole.name");
        int i = names.indexOf(username);
        assertTrue(i >= 0, username + " not in " + names);
        assertEquals(roles.get(i), role, "role of " + username);
    }
}
