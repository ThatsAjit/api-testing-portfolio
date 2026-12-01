package com.shop.api.services;

import com.shop.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** /carts: create a cart for a user from product lines, read a cart, list a user's carts. */
public class CartService {

    private final ApiClient client;

    public CartService(ApiClient client) {
        this.client = client;
    }

    public Response add(int userId, List<Map<String, Object>> products) {
        return given().spec(client.spec())
                .body(Map.of("userId", userId, "products", products))
                .post("/carts/add");
    }

    public Response get(int id) {
        return given().spec(client.spec()).get("/carts/{id}", id);
    }

    public Response forUser(int userId) {
        return given().spec(client.spec()).get("/carts/user/{userId}", userId);
    }
}
