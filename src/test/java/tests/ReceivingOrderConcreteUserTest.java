package tests;

import models.CreateUser;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import tests.BaseTest;
import tests.UserSteps;
import static org.junit.Assert.*;

public class ReceivingOrderConcreteUserTest extends BaseTest {

    private String email = "saratov4@yandex.ru";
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
    @Step("Получение заказов авторизованного пользователя")
    public void testGetOrdersForAuthorizedUser() {
        Response response = UserSteps.getUserOrders(accessToken);
        assertEquals(200, response.getStatusCode());

        boolean success = response.jsonPath().getBoolean("success");
        assertTrue("Поле success должно быть true", success);

        var orders = response.jsonPath().getList("orders");
        assertNotNull("Поле orders должно присутствовать", orders);
    }

    @Test
    @Step("Получение заказов неавторизованного пользователя")
    public void getOrdersForUnauthorizedUser() {
        Response response = UserSteps.getOrdersWithoutAuth();

        assertEquals(401, response.getStatusCode());
        assertFalse(response.jsonPath().getBoolean("success"));
        assertEquals("You should be authorised", response.jsonPath().getString("message"));
    }

    @After
    @Step("Удаление пользователя")
    public void tearDown() {
        Response response = UserSteps.deleteUser(accessToken);
        assertTrue(response.jsonPath().getBoolean("success"));
    }
}