package tests;

import models.CreateUser;
import models.UserUpdate;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import tests.BaseTest;
import tests.UserSteps;
import static org.junit.Assert.*;

public class ChangeUserDataTest extends BaseTest {

    private String email = "saratov1@yandex.ru";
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
    @Step("Изменение данных пользователя с авторизацией")
    public void updateUserDataWithAuthorization() {
        UserUpdate updatedData = new UserUpdate("saratov55@yandex.ru", "Dmitriy");

        Response response = UserSteps.updateUser(accessToken, updatedData);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.jsonPath().getBoolean("success"));

        assertEquals("saratov55@yandex.ru", response.jsonPath().getString("user.email"));
        assertEquals("Dmitriy", response.jsonPath().getString("user.name"));
    }

    @Test
    @Step("Изменение данных пользователя без авторизации")
    public void updateUserDataWithoutAuthorization() {
        UserUpdate updatedData = new UserUpdate("testnew@yandex.ru", "Dmitriy");

        Response response = UserSteps.updateUserWithoutAuth(updatedData);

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
