package praktikum.diplom2.client;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import praktikum.diplom2.models.User;
import praktikum.diplom2.models.UserCreds;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class UserClient {
    // https://qa-stellarburgers.education-services.ru/
    //POST https://stellarburgers.education-services.ru/api/auth/register

    private static final String API_AUTH_REGISTER = "/api/auth/register";
    private static final String API_AUTH_LOGIN = "/api/auth/login";
    private static final String API_AUTH_USER = "/api/auth/user";

    public UserClient(){
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    };

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .contentType(JSON)
                .and()
                .body(user)
                .when()
                .post(API_AUTH_REGISTER);

    }

    @Step("Авторизация пользователя")
    public Response loginUser(UserCreds creds) {
        return given()
                .contentType(JSON)
                .and()
                .body(creds)
                .when()
                .post(API_AUTH_LOGIN);

    }

    @Step("Получение данных пользователя")
    public Response getUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(API_AUTH_USER);

    }

    @Step("Обновление данных пользователя")
    public Response updateUser(String accessToken, User user) {
        return given()
                .contentType(JSON)
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(API_AUTH_USER);

    }

    @Step("Обновление данных пользователя без авторизации")
    public Response updateUser(User user) {
        return given()
                .contentType(JSON)
                .body(user)
                .when()
                .patch(API_AUTH_USER);

    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .delete(API_AUTH_USER);

    }

}
