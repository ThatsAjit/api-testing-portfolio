package com.telco.api.services;

import com.telco.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Mobile operator API: subscribers, plans, top-ups, SIM activation and usage. */
public class TelcoService {

    private final ApiClient client;

    public TelcoService(ApiClient client) {
        this.client = client;
    }

    public Response subscriber(String msisdn) {
        return given().spec(client.spec()).get("/api/subscribers/{msisdn}", msisdn);
    }

    public Response plans() {
        return given().spec(client.spec()).get("/api/plans");
    }

    public Response plan(String code) {
        return given().spec(client.spec()).get("/api/plans/{code}", code);
    }

    public Response topUp(String msisdn, double amount) {
        return given().spec(client.spec())
                .body(Map.of("amount", amount, "channel", "API"))
                .post("/api/subscribers/{msisdn}/topups", msisdn);
    }

    public Response changePlan(String msisdn, String planCode) {
        return given().spec(client.spec())
                .body(Map.of("planCode", planCode))
                .put("/api/subscribers/{msisdn}/plan", msisdn);
    }

    public Response activateSim(String iccid) {
        return given().spec(client.spec()).put("/api/sims/{iccid}/activate", iccid);
    }

    public Response usage(String msisdn, String period) {
        return given().spec(client.spec()).queryParam("period", period).get("/api/subscribers/{msisdn}/usage", msisdn);
    }
}
