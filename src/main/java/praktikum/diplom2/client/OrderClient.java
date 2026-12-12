package praktikum.diplom2.client;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import praktikum.diplom2.models.Order;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class OrderClient {
    private static final String API_INGREDIENTS = "/api/ingredients";
    private static final String API_ORDERS = "/api/orders";

    public OrderClient() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get(API_INGREDIENTS);

    }

    @Step("Создание заказа")
    public Response createOrder(String accessToken, Order order) {
        return given()
                .contentType(JSON)
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(API_ORDERS);

    }

    @Step("Создание заказа без авторизации")
    public Response createOrder(Order order) {
        return given()
                .contentType(JSON)
                .body(order)
                .when()
                .post(API_ORDERS);

    }

    @Step("Получение заказов пользователя")
    public Response getOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(API_ORDERS);

    }

    @Step("Получение заказов без авторизации")
    public Response getOrders() {
        return given()
                .when()
                .get(API_ORDERS);

    }
}
