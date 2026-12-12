package praktikum.diplom2;


import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import praktikum.diplom2.client.OrderClient;
import praktikum.diplom2.client.UserClient;
import praktikum.diplom2.models.User;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class BaseTest {
    protected final UserClient userClient = new UserClient();
    protected final OrderClient orderClient = new OrderClient();
    protected User user;
    protected String accessToken;

    protected User uniqueUser() {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        return new User()
                .setEmail("user_" + unique + "@yandex.ru")
                .setPassword("password123")
                .setName("User " + unique);
    }

    protected List<String> validIngredientIds(int count) {
        Response response = orderClient.getIngredients();

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        List<String> ids = response.jsonPath().getList("data._id");
        assertTrue(ids.size() >= count, "Должно быть доступно не меньше " + count + " ингредиентов");
        return ids.subList(0, count);
    }

    @AfterEach
    public void deleteCreatedUser() {
        // Удаляем созданного пользователя по accessToken, чтобы не оставлять данные на сервере
        if (accessToken != null) {
            Response response = userClient.deleteUser(accessToken);
            assertEquals(202, response.statusCode());
            assertTrue(response.jsonPath().getBoolean("success"));
        }
    }
}
