package tests;

import models.CreateUser;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import tests.BaseTest;
import tests.UserSteps;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CreateUserTest extends BaseTest {

    private boolean isUserCreated = false;
    private String email = "saratov2@yandex.ru";
    private String password = "123456";
    private String name = "Dima";

    @Test
    @Step("Создание уникального пользователя")
    public void testCreateUniqueUser() {
        CreateUser user = new CreateUser(email, password, name);
        Response response = UserSteps.CreateUser(user);

        assertEquals(200, response.getStatusCode());
        boolean success = response.jsonPath().getBoolean("success");
        assertTrue(success);
        isUserCreated = true;
    }

    @Test
    @Step("Создание пользователя с уже зарегистрированным email")
    public void testCreateAlreadyRegisteredUser() {
        CreateUser user = new CreateUser(email, password, name);
        UserSteps.CreateUser(user);

        Response response = UserSteps.CreateUser(user);

        assertEquals(403, response.getStatusCode());
        boolean success = response.jsonPath().getBoolean("success");
        assertTrue(!success);
        assertEquals("User already exists", response.jsonPath().getString("message"));
        isUserCreated = true;
    }

    @Test
    @Step("Создание пользователя с отсутствующим обязательным полем")
    public void testCreateUserWithMissingField() {
        CreateUser user = new CreateUser(email, password, null);
        Response response = UserSteps.CreateUser(user);

        assertEquals(403, response.getStatusCode());
        boolean success = response.jsonPath().getBoolean("success");
        assertTrue(!success);
        assertEquals("Email, password and name are required fields", response.jsonPath().getString("message"));
    }

    @After
    @Step("Удаление пользователя")
    public void tearDown() {
        if (isUserCreated) {
            String accessToken = UserSteps.loginAndGetUserAccessToken(email, password);
            Response response = UserSteps.deleteUser(accessToken);
            boolean success = response.jsonPath().getBoolean("success");
            assertTrue(success);
        }
    }
}