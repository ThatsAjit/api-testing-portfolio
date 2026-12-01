package com.insurance.api.bdd.steps;

import com.insurance.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/** Assertions on the last response that every feature shares: status, fields, schema, timing. */
public class CommonSteps {

    private final ScenarioContext ctx;

    public CommonSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I call the API without an API key")
    public void iCallTheApiWithoutAnApiKey() {
        ctx.client().anonymous();
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        Response r = ctx.lastResponse();
        assertEquals(r.statusCode(), status, "Status for " + r.statusLine() + " body: " + r.asString());
    }

    @Then("the response contains the fields:")
    public void theResponseContainsTheFields(Map<String, String> expected) {
        Response r = ctx.lastResponse();
        for (Map.Entry<String, String> e : expected.entrySet()) {
            Object actual = r.path(e.getKey());
            assertNotNull(actual, "Field " + e.getKey() + " missing in " + r.asString());
            String value = e.getValue().startsWith("{") && e.getValue().endsWith("}")
                    ? ctx.recall(e.getValue().substring(1, e.getValue().length() - 1))
                    : e.getValue();
            assertEquals(String.valueOf(actual), value, "Field " + e.getKey());
        }
    }

    @Then("the response has the fields:")
    public void theResponseHasTheFields(List<String> fields) {
        Response r = ctx.lastResponse();
        for (String f : fields) {
            assertNotNull(r.path(f), "Field " + f + " missing in " + r.asString());
        }
    }

    @Then("the response matches the schema {string}")
    public void theResponseMatchesTheSchema(String schemaFile) {
        ctx.lastResponse().then().body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    @Then("the response content type is JSON")
    public void theResponseContentTypeIsJson() {
        String type = ctx.lastResponse().contentType();
        assertTrue(type != null && type.contains("json"), "Content type was " + type);
    }

    @Then("the response arrives within {int} seconds")
    public void theResponseArrivesWithinSeconds(int seconds) {
        long ms = ctx.lastResponse().time();
        assertTrue(ms <= seconds * 1000L, "Response took " + ms + " ms");
    }

    @Then("the error message is {string}")
    public void theErrorMessageIs(String message) {
        assertEquals(ctx.lastResponse().path("error.message"), message, "error.message in " + ctx.lastResponse().asString());
    }

    @Then("the error code is {string}")
    public void theErrorCodeIs(String code) {
        assertEquals(ctx.lastResponse().path("error.code"), code, "error.code in " + ctx.lastResponse().asString());
    }

    @Then("I remember {string} from the response as {string}")
    public void iRememberFromTheResponseAs(String path, String key) {
        Object value = ctx.lastResponse().path(path);
        assertNotNull(value, path + " missing in " + ctx.lastResponse().asString());
        ctx.remember(key, value);
    }
}
