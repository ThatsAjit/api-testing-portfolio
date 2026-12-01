package com.shop.api.bdd.hooks;

import com.shop.api.bdd.support.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

/** Attaches the HTTP transcript of every scenario to the Cucumber report. DummyJSON never persists writes, so there is nothing to clean up. */
public class Hooks {

    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @After
    public void attachTraffic(Scenario scenario) {
        String transcript = ctx.traffic().transcript();
        if (!transcript.isEmpty()) {
            scenario.attach(transcript, "text/plain", "http-transcript");
        }
    }
}
