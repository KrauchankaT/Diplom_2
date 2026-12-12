package praktikum.diplom2;


import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import praktikum.diplom2.models.User;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Epic("API. Part2")
@Feature("Пользователь")
@Story("Создание пользователя")
public class CreateUserTests extends BaseTest {

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("POST /api/auth/register с уникальными данными возвращает 200, success=true и токены accessToken/refreshToken")
    public void createUniqueUserTest() {
        user = uniqueUser();

        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(user.getEmail(), response.jsonPath().getString("user.email"));
        assertEquals(user.getName(), response.jsonPath().getString("user.name"));
        assertNotNull(accessToken, "В ответе должен быть accessToken");
        assertTrue(accessToken.startsWith("Bearer "), "accessToken должен иметь формат 'Bearer ...'");
        assertNotNull(response.jsonPath().getString("refreshToken"), "В ответе должен быть refreshToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Повторная регистрация с тем же email возвращает 403, success=false и сообщение 'User already exists'")
    public void createDuplicateUserTest() {
        user = uniqueUser();

        Response firstResponse = userClient.createUser(user);
        accessToken = firstResponse.jsonPath().getString("accessToken");
        assertEquals(200, firstResponse.statusCode());

        Response response = userClient.createUser(user);

        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("User already exists", response.jsonPath().getString("message"));
    }

    @ParameterizedTest(name = "Без обязательного поля: {0}")
    @DisplayName("Создание пользователя без обязательного поля")
    @Description("Если не заполнено одно из обязательных полей (email, password, name), возвращается 403 и сообщение об обязательных полях")
    @MethodSource("usersWithMissingField")
    public void createUserWithMissingFieldTest(String missingField, User userWithMissingField) {
        Response response = userClient.createUser(userWithMissingField);

        assertEquals(403, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Email, password and name are required fields",
                response.jsonPath().getString("message"));
    }

    static Stream<Arguments> usersWithMissingField() {
        return Stream.of(
                Arguments.of("email", new User()
                        .setPassword("password123")
                        .setName("User")),
                Arguments.of("password", new User()
                        .setEmail("user_" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru")
                        .setName("User")),
                Arguments.of("name", new User()
                        .setEmail("user_" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru")
                        .setPassword("password123"))
        );
    }
}
