package com.insurance.api.bdd.hooks;

import com.insurance.api.bdd.support.ScenarioContext;
import com.insurance.api.config.ConfigReader;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Starts the WireMock stub of the API once per run (when base.url is "embedded"), resets its scenario states
 * before every Cucumber scenario and attaches each scenario's HTTP transcript to the report.
 * Stub mappings live in src/test/resources/wiremock/mappings and use response templating.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);
    private static WireMockServer server;
    private final ScenarioContext ctx;

    public Hooks(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @BeforeAll
    public static void startStub() {
        if (!ConfigReader.isEmbedded()) {
            log.info("Testing against {}", ConfigReader.baseUrl());
            return;
        }
        server = new WireMockServer(WireMockConfiguration.options()
                .dynamicPort()
                .usingFilesUnderClasspath("wiremock")
                .globalTemplating(true));
        server.start();
        System.setProperty("base.url", server.baseUrl());
        log.info("WireMock stub started at {} with {} mappings", server.baseUrl(), server.getStubMappings().size());
    }

    @AfterAll
    public static void stopStub() {
        if (server != null) {
            server.stop();
        }
    }

    @Before
    public void resetStates() {
        if (server != null) {
            server.resetScenarios();
            server.resetRequests();
        }
    }

    @After
    public void attachTraffic(Scenario scenario) {
        String transcript = ctx.traffic().transcript();
        if (!transcript.isEmpty()) {
            scenario.attach(transcript, "text/plain", "http-transcript");
        }
    }
}
