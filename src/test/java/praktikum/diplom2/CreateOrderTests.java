package praktikum.diplom2;


import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import praktikum.diplom2.models.Order;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("API. Part2")
@Feature("Заказ")
@Story("Создание заказа")
public class CreateOrderTests extends BaseTest {

    @BeforeEach
    public void createUser() {
        user = uniqueUser();

        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode(), "Предусловие: пользователь должен быть создан");
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("POST /api/orders с токеном и валидными хешами ингредиентов возвращает 200, success=true, name и номер заказа")
    public void createOrderWithAuthTest() {
        List<String> ingredientIds = validIngredientIds(2);

        Response response = orderClient.createOrder(accessToken, new Order().setIngredients(ingredientIds));

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertNotNull(response.jsonPath().getString("name"));
        assertFalse(response.jsonPath().getString("name").isEmpty());
        assertTrue(response.jsonPath().getInt("order.number") > 0);
        assertEquals(ingredientIds.size(), response.jsonPath().getList("order.ingredients").size());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("POST /api/orders без токена в этой версии API тоже создаёт заказ: возвращает 200, success=true и номер заказа")
    public void createOrderWithoutAuthTest() {
        List<String> ingredientIds = validIngredientIds(1);

        Response response = orderClient.createOrder(new Order().setIngredients(ingredientIds));

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertTrue(response.jsonPath().getInt("order.number") > 0);
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("POST /api/orders с пустым списком или без поля ingredients возвращает 400 и 'Ingredient ids must be provided'")
    public void createOrderWithoutIngredientsTest() {
        Response emptyListResponse = orderClient.createOrder(accessToken,
                new Order().setIngredients(Collections.emptyList()));
        assertMissingIngredients(emptyListResponse);

        Response noFieldResponse = orderClient.createOrder(accessToken, new Order());
        assertMissingIngredients(noFieldResponse);
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("POST /api/orders с невалидным хешем ингредиента возвращает 500 и тело 'Internal Server Error'")
    public void createOrderWithInvalidIngredientHashTest() {
        Response response = orderClient.createOrder(accessToken,
                new Order().setIngredients(Collections.singletonList("61c0c5a71d1f82001bdaaa6f_INVALID")));

        assertEquals(500, response.statusCode());
        assertTrue(response.asString().contains("Internal Server Error"),
                "В теле ответа должна быть ошибка сервера");
    }

    private void assertMissingIngredients(Response response) {
        assertEquals(400, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("Ingredient ids must be provided", response.jsonPath().getString("message"));
    }
}
