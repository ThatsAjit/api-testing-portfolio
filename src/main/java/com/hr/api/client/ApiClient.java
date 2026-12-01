package com.hr.api.client;

import com.hr.api.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Builds request specifications with the base URL, JSON defaults, timeouts, the per-scenario log filter and a
 * cookie jar. OrangeHRM authenticates API calls with the session cookie issued by the web login, so the same
 * CookieFilter is attached to every request of a scenario.
 */
public final class ApiClient {

    private final Filter logFilter;
    private final CookieFilter cookies = new CookieFilter();

    public ApiClient(Filter logFilter) {
        this.logFilter = logFilter;
    }

    public RequestSpecification spec() {
        int timeoutMs = ConfigReader.timeoutSeconds() * 1000;
        RestAssuredConfig config = RestAssured.config().httpClient(HttpClientConfig.httpClientConfig()
                .setParam("http.connection.timeout", timeoutMs)
                .setParam("http.socket.timeout", timeoutMs));
        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.baseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .setConfig(config)
                .addFilter(cookies)
                .addFilter(logFilter)
                .build();
    }

    /** A fresh client without the session cookie, for anonymous calls. */
    public ApiClient anonymous() {
        return new ApiClient(logFilter);
    }
}
