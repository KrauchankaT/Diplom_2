package praktikum.diplom2;


import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import praktikum.diplom2.models.Order;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("API. Part2")
@Feature("Заказ")
@Story("Получение заказов пользователя")
public class GetOrdersTests extends BaseTest {

    @BeforeEach
    public void createUser() {
        user = uniqueUser();

        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");

        assertEquals(200, response.statusCode(), "Предусловие: пользователь должен быть создан");
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("GET /api/orders с токеном возвращает 200, success=true и только заказы этого пользователя")
    public void getUserOrdersWithAuthTest() {
        List<String> ingredientIds = validIngredientIds(1);

        Response createResponse = orderClient.createOrder(accessToken,
                new Order().setIngredients(ingredientIds));
        assertEquals(200, createResponse.statusCode(), "Предусловие: заказ должен быть создан");

        int orderNumber = createResponse.jsonPath().getInt("order.number");

        Response response = orderClient.getOrders(accessToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        List<Integer> orderNumbers = response.jsonPath().getList("orders.number");
        assertEquals(1, orderNumbers.size(), "Пользователь должен видеть только свои заказы");
        assertTrue(orderNumbers.contains(orderNumber), "В списке должен быть созданный заказ");
    }

    @Test
    @DisplayName("Получение заказов без авторизации")
    @Description("GET /api/orders без токена возвращает 401 и 'You should be authorised'")
    public void getUserOrdersWithoutAuthTest() {
        Response response = orderClient.getOrders();

        assertEquals(401, response.statusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }
}
