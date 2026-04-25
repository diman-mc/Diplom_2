package tests;

import models.CreateOrder;
import models.CreateUser;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import tests.BaseTest;
import tests.UserSteps;
import static org.junit.Assert.*;

public class CreateOrderTest extends BaseTest {

    private String email = "saratov2@yandex.ru";
    private String password = "123456";
    private String name = "Dima";
    private String accessToken;

    @Before
    @Step("Регистрация пользователя перед тестом")
    public void setUpUser() {
        CreateUser createUser = new CreateUser(email, password, name);
        UserSteps.CreateUser(createUser);
        accessToken = UserSteps.loginAndGetUserAccessToken(email, password);
    }

    @Test
    @Step("Создание заказа с авторизацией")
    public void createOrderWithAuthorization() {
        String ingredientId1 = "61c0c5a71d1f82001bdaaa6d";
        String ingredientId2 = "61c0c5a71d1f82001bdaaa6f";
        String ingredientId3 = "61c0c5a71d1f82001bdaaa72";

        CreateOrder order = new CreateOrder(new String[]{ingredientId1, ingredientId2, ingredientId3});
        Response response = UserSteps.createOrder(accessToken, order);

        assertEquals(200, response.getStatusCode());
        assertTrue("Ожидалось, что ответ будет успешным", response.jsonPath().getBoolean("success"));
        assertNotNull("Номер заказа не должен быть null", response.jsonPath().getString("order.number"));
    }

    @Test
    @Step("Создание заказа без авторизации")
    public void createOrderWithoutAuthorization() {
        String ingredientId1 = "61c0c5a71d1f82001bdaaa6d";
        String ingredientId2 = "61c0c5a71d1f82001bdaaa6f";
        String ingredientId3 = "61c0c5a71d1f82001bdaaa72";

        CreateOrder order = new CreateOrder(new String[]{ingredientId1, ingredientId2, ingredientId3});
        Response response = UserSteps.createOrderWithoutAuth(order);

        assertEquals(200, response.getStatusCode());
        assertTrue("Ожидалось, что ответ будет успешным", response.jsonPath().getBoolean("success"));
        assertNotNull("Номер заказа не должен быть null", response.jsonPath().getString("order.number"));
    }

    @Test
    @Step("Создание заказа с ингредиентами")
    public void createOrderWithIngredients() {
        String ingredientId1 = "61c0c5a71d1f82001bdaaa6d";
        String ingredientId2 = "61c0c5a71d1f82001bdaaa6f";
        String ingredientId3 = "61c0c5a71d1f82001bdaaa72";

        CreateOrder order = new CreateOrder(new String[]{ingredientId1, ingredientId2, ingredientId3});
        Response response = UserSteps.createOrder(accessToken, order);

        assertEquals(200, response.getStatusCode());
        assertTrue("Ожидалось, что ответ будет успешным", response.jsonPath().getBoolean("success"));
        assertNotNull("Номер заказа не должен быть null", response.jsonPath().getString("order.number"));
    }

    @Test
    @Step("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredients() {
        CreateOrder order = new CreateOrder(new String[]{});
        Response response = UserSteps.createOrder(accessToken, order);

        assertEquals(400, response.getStatusCode());
        assertFalse("Ожидалось, что ответ будет неуспешным", response.jsonPath().getBoolean("success"));
        assertEquals("Сообщение об ошибке должно соответствовать", "Ingredient ids must be provided", response.jsonPath().getString("message"));
    }

    @Test
    @Step("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHash() {
        String invalidIngredientId = "invalid_hash";

        CreateOrder order = new CreateOrder(new String[]{invalidIngredientId});
        Response response = UserSteps.createOrder(accessToken, order);

        assertEquals(500, response.getStatusCode());
        assertFalse("Ожидалось, что ответ будет неуспешным", response.jsonPath().getBoolean("success"));

        System.out.println("Ответ с неверным хешем: " + response.asString());
    }

    @After
    @Step("Удаление пользователя")
    public void tearDown() {
        Response response = UserSteps.deleteUser(accessToken);
        assertTrue(response.jsonPath().getBoolean("success"));
    }
}