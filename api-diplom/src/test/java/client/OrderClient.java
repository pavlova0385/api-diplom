package client;

import io.restassured.response.Response;
import model.Order;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String BASE_URL =
            "https://stellarburgers.education-services.ru";

    public Response createOrder(Order order) {

        return given()
                .header("Content-Type", "application/json")
                .body(order)
                .post(BASE_URL + "/api/orders");
    }

    public Response createOrderAuth(Order order, String token) {

        return given()
                .header("Authorization", token)
                .header("Content-Type", "application/json")
                .body(order)
                .post(BASE_URL + "/api/orders");
    }
}
