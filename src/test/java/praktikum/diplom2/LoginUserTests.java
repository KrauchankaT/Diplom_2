package praktikum.diplom2;


import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import praktikum.diplom2.models.UserCreds;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Epic("API. Part2")
@Feature("Пользователь")
@Story("Логин пользователя")
public class LoginUserTests extends BaseTest {

    @BeforeEach
    public void createUser() {
        user = uniqueUser();

        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode(), "Предусловие: пользователь должен быть создан");
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("POST /api/auth/login с валидными email и паролем возвращает 200, success=true, токены accessToken/refreshToken и данные пользователя")
    public void loginExistingUserTest() {
        Response response = userClient.loginUser(UserCreds.credsFromUser(user));

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(user.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(user.getName(), response.jsonPath().getString("user.name"));

        String loginAccessToken = response.jsonPath().getString("accessToken");
        assertNotNull(loginAccessToken, "В ответе должен быть accessToken");
        assertTrue(loginAccessToken.startsWith("Bearer "), "accessToken должен иметь формат 'Bearer ...'");
        assertNotNull(response.jsonPath().getString("refreshToken"), "В ответе должен быть refreshToken");
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Неверный пароль, неверный логин или незаполненное обязательное поле возвращают 401 и 'email or password are incorrect'")
    public void loginWithInvalidCredentialsTest() {
        // Существующий логин, неверный пароль
        assertUnauthorized(userClient.loginUser(
                UserCreds.creds(user.getEmail(), "wrongPassword123")));

        // Неверный логин, верный пароль
        assertUnauthorized(userClient.loginUser(
                UserCreds.creds("wrong_" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru",
                        user.getPassword())));

        // Не заполнен пароль
        assertUnauthorized(userClient.loginUser(
                UserCreds.creds(user.getEmail(), null)));
    }

    private void assertUnauthorized(Response response) {
        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("email or password are incorrect", response.jsonPath().getString("message"));
    }
}
