package praktikum.diplom2;


import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import praktikum.diplom2.models.User;
import praktikum.diplom2.models.UserCreds;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Epic("API. Part2")
@Feature("Пользователь")
@Story("Изменение данных пользователя")
public class UpdateUserTests extends BaseTest {

    @BeforeEach
    public void createUser() {
        user = uniqueUser();

        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode(), "Предусловие: пользователь должен быть создан");
    }

    @ParameterizedTest(name = "Изменение поля: {0}")
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("PATCH /api/auth/user с токеном позволяет изменить любое поле: email, password, name")
    @MethodSource("userUpdates")
    public void updateUserWithAuthTest(String field, User updates) {
        Response response = userClient.updateUser(accessToken, updates);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        if (updates.getEmail() != null) {
            assertEquals(updates.getEmail(), response.jsonPath().getString("user.email"));
        }
        if (updates.getName() != null) {
            assertEquals(updates.getName(), response.jsonPath().getString("user.name"));
        }
        if (updates.getPassword() != null) {
            // Пароль в ответе не возвращается, поэтому проверяем логином с новым паролем
            Response loginResponse = userClient.loginUser(
                    UserCreds.creds(user.getEmail(), updates.getPassword()));
            assertEquals(200, loginResponse.statusCode());
            assertTrue(loginResponse.jsonPath().getBoolean("success"));
        }
    }

    @ParameterizedTest(name = "Изменение поля: {0}")
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("PATCH /api/auth/user без токена возвращает 401, 'You should be authorised', и данные не меняются")
    @MethodSource("userUpdates")
    public void updateUserWithoutAuthTest(String field, User updates) {
        Response response = userClient.updateUser(updates);

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));

        // Проверяем, что данные пользователя не изменились
        Response userResponse = userClient.getUser(accessToken);
        assertEquals(200, userResponse.statusCode());
        assertEquals(user.getEmail(), userResponse.jsonPath().getString("user.email"));
        assertEquals(user.getName(), userResponse.jsonPath().getString("user.name"));
    }

    @Test
    @DisplayName("Изменение email на уже используемый")
    @Description("PATCH /api/auth/user с email другого пользователя возвращает 403 и 'User with such email already exists'")
    public void updateUserWithExistingEmailTest() {
        User otherUser = uniqueUser();
        Response registerResponse = userClient.createUser(otherUser);
        assertEquals(200, registerResponse.statusCode());

        String otherUserToken = registerResponse.jsonPath().getString("accessToken");

        try {
            Response response = userClient.updateUser(accessToken,
                    new User().setEmail(otherUser.getEmail()));

            assertEquals(403, response.statusCode());
            assertFalse(response.jsonPath().getBoolean("success"));
            assertEquals("User with such email already exists", response.jsonPath().getString("message"));
        } finally {
            // Удаляем второго пользователя, чтобы не оставлять данные на сервере
            if (otherUserToken != null) {
                userClient.deleteUser(otherUserToken);
            }
        }
    }

    static Stream<Arguments> userUpdates() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return Stream.of(
                Arguments.of("email", new User()
                        .setEmail("updated_" + unique + "@yandex.ru")),
                Arguments.of("password", new User()
                        .setPassword("newPassword456")),
                Arguments.of("name", new User()
                        .setName("Updated User"))
        );
    }
}
