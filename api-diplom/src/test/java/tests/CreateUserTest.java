package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.User;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import utils.RandomUser;

import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;

public class CreateUserTest {

    private static final String USER_EXISTS_MESSAGE =
            "User already exists";

    private static final String REQUIRED_FIELDS_MESSAGE =
            "Email, password and name are required fields";

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = RandomUser.getRandomUser();
    }

    @After
    public void tearDown() {
        deleteUser();
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверяем успешное создание нового пользователя")
    public void createUniqueUser() {

        Response response = userClient.create(user);

        accessToken = response.path("accessToken");

        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать уже существующего пользователя")
    @Description("Проверяем ошибку при повторной регистрации")
    public void createExistingUser() {

        Response response = userClient.create(user);

        accessToken = response.path("accessToken");

        userClient.create(user)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(USER_EXISTS_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без email")
    @Description("Проверяем обязательность поля email")
    public void createUserWithoutEmail() {

        User userWithoutEmail =
                new User(
                        null,
                        user.getPassword(),
                        user.getName()
                );

        userClient.create(userWithoutEmail)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без пароля")
    @Description("Проверяем обязательность поля password")
    public void createUserWithoutPassword() {

        User userWithoutPassword =
                new User(
                        user.getEmail(),
                        null,
                        user.getName()
                );

        userClient.create(userWithoutPassword)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS_MESSAGE));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без имени")
    @Description("Проверяем обязательность поля name")
    public void createUserWithoutName() {

        User userWithoutName =
                new User(
                        user.getEmail(),
                        user.getPassword(),
                        null
                );

        userClient.create(userWithoutName)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS_MESSAGE));
    }

    @Step("Удаление пользователя")
    private void deleteUser() {

        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }
}