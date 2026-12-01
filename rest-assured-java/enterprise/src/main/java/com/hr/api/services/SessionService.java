package com.hr.api.services;

import com.hr.api.client.ApiClient;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Web login that the API piggybacks on: GET /auth/login yields a CSRF token, POST /auth/validate sets the session
 * cookie and redirects to the dashboard (success) or back to the login page (failure).
 */
public class SessionService {

    private static final Pattern CSRF = Pattern.compile(":token=\"&quot;([^&]+)&quot;\"");

    private final ApiClient client;

    public SessionService(ApiClient client) {
        this.client = client;
    }

    public String csrfToken() {
        String html = given().spec(client.spec()).accept(ContentType.HTML).get("/auth/login").then()
                .statusCode(200).extract().asString();
        Matcher m = CSRF.matcher(html);
        if (!m.find()) {
            throw new IllegalStateException("No CSRF token on the login page");
        }
        return m.group(1);
    }

    /** Posts the login form without following the redirect so the Location header can be asserted. */
    public Response login(String username, String password) {
        return given().spec(client.spec())
                .contentType(ContentType.URLENC)
                .formParam("_token", csrfToken())
                .formParam("username", username)
                .formParam("password", password)
                .redirects().follow(false)
                .post("/auth/validate");
    }

    /** GET /api/v2/pim/myself: the employee record behind the session. */
    public Response myself() {
        return given().spec(client.spec()).get("/api/v2/pim/myself");
    }
}
