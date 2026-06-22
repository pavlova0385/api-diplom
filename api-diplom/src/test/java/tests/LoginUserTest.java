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

import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.hamcrest.Matchers.equalTo;

public class LoginUserTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {

        userClient = new UserClient();
        user = RandomUser.getRandomUser();

        Response response = userClient.create(user);
        accessToken = response.path("accessToken");
    }

    @After
    public void tearDown() {
        deleteUser();
    }

    @Test
    @DisplayName("Логин существующего пользователя")
    @Description("Проверяем успешную авторизацию пользователя")
    public void loginExistingUser() {

        userClient.login(user)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Логин с неверным email")
    @Description("Проверяем ошибку авторизации при неверном email")
    public void loginWithWrongEmail() {

        User wrongEmailUser =
                new User(
                        "wrong@mail.ru",
                        user.getPassword(),
                        user.getName()
                );

        userClient.login(wrongEmailUser)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Проверяем ошибку авторизации при неверном пароле")
    public void loginWithWrongPassword() {

        User wrongPasswordUser =
                new User(
                        user.getEmail(),
                        "wrongPassword123",
                        user.getName()
                );

        userClient.login(wrongPasswordUser)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false));
    }

    @Step("Удаление пользователя")
    private void deleteUser() {

        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }
}