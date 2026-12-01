package com.hr.api.bdd.hooks;

import com.hr.api.bdd.support.ScenarioContext;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Deletes employees and job titles a scenario created and attaches the HTTP transcript to the report. */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);
    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @After(order = 10)
    public void cleanUp() {
        try {
            if (!ctx.createdEmployees().isEmpty()) {
                int status = ctx.employees().delete(ctx.createdEmployees()).statusCode();
                log.info("Cleanup: deleted employees {} -> HTTP {}", ctx.createdEmployees(), status);
            }
            if (!ctx.createdJobTitles().isEmpty()) {
                int status = ctx.admin().deleteJobTitles(ctx.createdJobTitles()).statusCode();
                log.info("Cleanup: deleted job titles {} -> HTTP {}", ctx.createdJobTitles(), status);
            }
        } catch (RuntimeException e) {
            log.warn("Cleanup failed: {}", e.getMessage());
        }
    }

    @After(order = 0)
    public void attachTraffic(Scenario scenario) {
        String transcript = ctx.traffic().transcript();
        if (!transcript.isEmpty()) {
            scenario.attach(transcript, "text/plain", "http-transcript");
        }
    }
}
