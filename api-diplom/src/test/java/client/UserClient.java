package client;

import io.restassured.response.Response;
import model.User;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String BASE_URL =
            "https://stellarburgers.education-services.ru";

    public Response create(User user) {

        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .post(BASE_URL + "/api/auth/register");
    }

    public Response login(User user) {

        return given()
                .header("Content-Type", "application/json")
                .body(user)
                .post(BASE_URL + "/api/auth/login");
    }

    public Response delete(String token) {

        return given()
                .header("Authorization", token)
                .delete(BASE_URL + "/api/auth/user");
    }
}