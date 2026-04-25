package tests;

import com.google.gson.Gson;
import models.CreateOrder;
import models.CreateUser;
import models.LoginUser;
import models.UserUpdate;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class UserSteps {

    public final static String BASE_URL = "https://stellarburgers.education-services.ru/api/auth";

    @Step("Создание пользователя с получением тела")
    public static Response CreateUser(CreateUser user){
        Gson gson = new Gson();
        String jsonBody = gson.toJson(user);

        return given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post(BASE_URL + "/register")
                .then()
                .extract().response();
    }

    @Step("Вход пользователя и получение {accessToken}")
    public static String loginAndGetUserAccessToken(String email, String password) {
        LoginUser loginRequest = new LoginUser(email, password);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(loginRequest);

        Response response = given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post(BASE_URL + "/login")
                .then()
                .extract()
                .response();

        String tokenWithBearer = response.path("accessToken");

        String accessToken = tokenWithBearer.substring(7);

        return accessToken;
    }

    @Step("Вход пользователя и получение {accessToken}")
    public static Response loginAndGetUserBody(String email, String password) {
        LoginUser loginRequest = new LoginUser(email, password);
        Gson gson = new Gson();
        String jsonBody = gson.toJson(loginRequest);

        Response response = given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post(BASE_URL + "/login")
                .then()
                .extract()
                .response();

        return response;
    }

    @Step("Обновление данных пользователя с авторизацией")
    public static Response updateUser(String accessToken, UserUpdate userUpdate) {
        Gson gson = new Gson();
        String jsonBody = gson.toJson(userUpdate);

        return given()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .patch(BASE_URL + "/user")
                .then()
                .extract().response();
    }

    @Step("Обновление данных пользователя без авторизации")
    public static Response updateUserWithoutAuth(UserUpdate userUpdate) {
        Gson gson = new Gson();
        String jsonBody = gson.toJson(userUpdate);

        return given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .patch(BASE_URL + "/user")
                .then()
                .extract().response();
    }

    @Step("Создание заказа с авторизацией")
    public static Response createOrder(String accessToken, CreateOrder order) {
        Gson gson = new Gson();
        String jsonBody = gson.toJson(order);

        return given()
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("https://stellarburgers.education-services.ru/api/orders")
                .then()
                .extract().response();
    }

    @Step("Создание заказа без авторизации")
    public static Response createOrderWithoutAuth(CreateOrder order) {
        Gson gson = new Gson();
        String jsonBody = gson.toJson(order);

        return given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("https://stellarburgers.education-services.ru/api/orders")
                .then()
                .extract().response();
    }

    @Step("Получение заказов авторизованного пользователя")
    public static Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("https://stellarburgers.education-services.ru/api/orders")
                .then()
                .extract().response();
    }

    @Step("Получение заказов неавторизованного пользователя")
    public static Response getOrdersWithoutAuth() {
        return given()
                .when()
                .get("https://stellarburgers.education-services.ru/api/orders")
                .then()
                .extract().response();
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken) {

        return given()
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .delete(BASE_URL + "/user")
                .then()
                .extract().response();
    }
}
