package com.insurance.api.services;

import com.insurance.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** Motor insurance API: quotes, policies and claims. */
public class InsuranceService {

    private final ApiClient client;

    public InsuranceService(ApiClient client) {
        this.client = client;
    }

    public Response quote(Map<String, Object> vehicle, int driverAge, String coverage) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("vehicle", vehicle);
        body.put("driver", Map.of("age", driverAge));
        if (coverage != null) {
            body.put("coverage", coverage);
        }
        return given().spec(client.spec()).body(body).post("/api/quotes");
    }

    public Response buyPolicy(String quoteId, String holder) {
        return given().spec(client.spec())
                .body(Map.of("quoteId", quoteId, "holder", holder))
                .post("/api/policies");
    }

    public Response policy(String policyNumber) {
        return given().spec(client.spec()).get("/api/policies/{n}", policyNumber);
    }

    public Response cancelPolicy(String policyNumber) {
        return given().spec(client.spec()).delete("/api/policies/{n}", policyNumber);
    }

    public Response submitClaim(String policyNumber, String incidentDate, Double amount) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("policyNumber", policyNumber);
        body.put("incidentDate", incidentDate);
        if (amount != null) {
            body.put("amount", amount);
        }
        return given().spec(client.spec()).body(body).post("/api/claims");
    }

    public Response claim(String claimId) {
        return given().spec(client.spec()).get("/api/claims/{id}", claimId);
    }
}
