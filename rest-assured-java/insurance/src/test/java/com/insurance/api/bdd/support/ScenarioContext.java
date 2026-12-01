package com.insurance.api.bdd.support;

import com.insurance.api.client.ApiClient;
import com.insurance.api.client.TrafficLogFilter;
import com.insurance.api.services.InsuranceService;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/** Per-scenario state injected into step classes by PicoContainer: the service, the last response and remembered values. */
public class ScenarioContext {

    private final TrafficLogFilter traffic = new TrafficLogFilter();
    private final ApiClient client = new ApiClient(traffic);
    private final InsuranceService api = new InsuranceService(client);
    private final Map<String, Object> remembered = new HashMap<>();
    private Response lastResponse;

    public TrafficLogFilter traffic() {
        return traffic;
    }

    public ApiClient client() {
        return client;
    }

    public InsuranceService api() {
        return api;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request has been sent yet in this scenario");
        }
        return lastResponse;
    }

    public void lastResponse(Response response) {
        this.lastResponse = response;
    }

    public void remember(String key, Object value) {
        remembered.put(key, value);
    }

    public String recall(String key) {
        Object value = remembered.get(key);
        if (value == null) {
            throw new IllegalStateException("Nothing remembered as '" + key + "' in this scenario");
        }
        return String.valueOf(value);
    }
}
