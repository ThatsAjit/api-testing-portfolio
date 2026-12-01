package com.insurance.api.client;

import com.insurance.api.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Builds request specifications with the base URL, JSON defaults, timeouts, the API key and the per-scenario log filter. */
public final class ApiClient {

    private final Filter logFilter;
    private boolean sendApiKey = true;

    public ApiClient(Filter logFilter) {
        this.logFilter = logFilter;
    }

    /** Later requests go out without the X-Api-Key header, to exercise the 401 path. */
    public void anonymous() {
        this.sendApiKey = false;
    }

    public RequestSpecification spec() {
        int timeoutMs = ConfigReader.timeoutSeconds() * 1000;
        RestAssuredConfig config = RestAssured.config().httpClient(HttpClientConfig.httpClientConfig()
                .setParam("http.connection.timeout", timeoutMs)
                .setParam("http.socket.timeout", timeoutMs));
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.baseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .setConfig(config)
                .addFilter(logFilter);
        if (sendApiKey) {
            builder.addHeader("X-Api-Key", ConfigReader.apiKey());
        }
        return builder.build();
    }
}
