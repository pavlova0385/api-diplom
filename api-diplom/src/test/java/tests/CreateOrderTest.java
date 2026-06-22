package tests;

import client.OrderClient;
import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.Order;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.RandomUser;

import java.util.Arrays;
import java.util.Collections;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;

public class CreateOrderTest {

    private static final String FLUORESCENT_BUN =
            "61c0c5a71d1f82001bdaaa6d";

    private static final String BIO_CUTLET =
            "61c0c5a71d1f82001bdaaa6f";

    private UserClient userClient;
    private OrderClient orderClient;

    private String accessToken;

    @Before
    public void setUp() {

        userClient = new UserClient();
        orderClient = new OrderClient();
    }

    @After
    public void tearDown() {
        deleteUser();
    }

    @Test
    @DisplayName("Создание заказа авторизованным пользователем")
    @Description("Проверяем успешное создание заказа")
    public void createOrderWithAuthorization() {

        User user = RandomUser.getRandomUser();

        Response response = userClient.create(user);

        accessToken = response.path("accessToken");

        Order order =
                new Order(Arrays.asList(
                        FLUORESCENT_BUN,
                        BIO_CUTLET));

        orderClient.createOrderAuth(order, accessToken)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверяем создание заказа без токена")
    public void createOrderWithoutAuthorization() {

        Order order =
                new Order(Arrays.asList(
                        FLUORESCENT_BUN,
                        BIO_CUTLET));

        orderClient.createOrder(order)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверяем успешное создание заказа")
    public void createOrderWithIngredients() {

        Order order =
                new Order(Arrays.asList(
                        FLUORESCENT_BUN,
                        BIO_CUTLET));

        orderClient.createOrder(order)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверяем ошибку при пустом списке ингредиентов")
    public void createOrderWithoutIngredients() {

        Order order =
                new Order(Collections.emptyList());

        orderClient.createOrder(order)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверяем ошибку сервера")
    public void createOrderWithWrongHash() {

        Order order =
                new Order(
                        Collections.singletonList("wrong_hash")
                );

        orderClient.createOrder(order)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Step("Удаление пользователя")
    private void deleteUser() {

        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }
}
