package com.freight.api.bdd.steps;

import com.freight.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class FreightSteps {

    private final ScenarioContext ctx;

    public FreightSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I request a rate for {double} kg to the {string} zone")
    public void iRequestARateForKgToTheZone(double weightKg, String zone) {
        ctx.lastResponse(ctx.api().quoteRate(weightKg, zone));
    }

    @When("I request a rate without a weight for the {string} zone")
    public void iRequestARateWithoutAWeight(String zone) {
        ctx.lastResponse(ctx.api().quoteRate(null, zone));
    }

    @When("I create a shipment with:")
    public void iCreateAShipmentWith(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((k, v) -> body.put(k, k.equals("weightKg") ? Double.parseDouble(v) : v));
        ctx.lastResponse(ctx.api().createShipment(body));
    }

    @When("I fetch shipment {string}")
    public void iFetchShipment(String trackingNumber) {
        ctx.lastResponse(ctx.api().shipment(trackingNumber));
    }

    @When("I set shipment {string} to {string}")
    public void iSetShipmentTo(String trackingNumber, String status) {
        ctx.lastResponse(ctx.api().updateStatus(trackingNumber, status));
    }

    @When("I list the events of shipment {string}")
    public void iListTheEventsOfShipment(String trackingNumber) {
        ctx.lastResponse(ctx.api().events(trackingNumber));
    }

    @Then("the {string} starts with {string}")
    public void theFieldStartsWith(String path, String prefix) {
        String value = ctx.lastResponse().path(path);
        assertTrue(value != null && value.startsWith(prefix), path + " was " + value);
    }

    @Then("the event list has {int} events in chronological order")
    public void theEventListHasEventsInChronologicalOrder(int count) {
        List<String> times = ctx.lastResponse().path("events.occurredAt");
        assertEquals(times.size(), count, "events.size");
        for (int i = 1; i < times.size(); i++) {
            assertTrue(times.get(i).compareTo(times.get(i - 1)) >= 0, "Events out of order: " + times);
        }
    }

    @Then("the last event status is {string}")
    public void theLastEventStatusIs(String status) {
        List<String> statuses = ctx.lastResponse().path("events.status");
        assertEquals(statuses.get(statuses.size() - 1), status, "last event");
    }
}
