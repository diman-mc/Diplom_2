package tests;

import models.CreateUser;
import models.LoginUser;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import tests.BaseTest;
import tests.UserSteps;
import static org.junit.Assert.*;

public class LoginUserTest extends BaseTest {

    private String email = "saratov3@yandex.ru";
    private String password = "123456";
    private String name = "Dima";

    @Before
    @Step("Регистрация пользователя перед тестом")
    public void setUpLogin() {
        CreateUser createUser = new CreateUser(email, password, name);
        UserSteps.CreateUser(createUser);
    }

    @Test
    @Step("Логин пользователя с существующим почтой/паролем")
    public void userLoginTest(){
        LoginUser loginUser = new LoginUser(email, password);
        Response response = UserSteps.loginAndGetUserBody(email, password);

        assertEquals(200, response.getStatusCode());
        boolean success = response.jsonPath().getBoolean("success");
        assertTrue(success);

        String accessToken = response.jsonPath().getString("accessToken");
        assertNotNull(accessToken);
    }

    @Test
    @Step("Логин пользователя с неверным логином и паролем")
    public void userIncorrectLoginTest(){
        LoginUser loginUser = new LoginUser(email, password);
        Response response = UserSteps.loginAndGetUserBody("yandex@test.com", "nonono");

        assertEquals(401, response.getStatusCode());
        boolean success = response.jsonPath().getBoolean("success");
        assertFalse(success);

        String message = response.jsonPath().getString("message");
        assertEquals("email or password are incorrect", message);
    }

    @After
    @Step("Удаление пользователя")
    public void tearDown() {
        String accessToken = UserSteps.loginAndGetUserAccessToken(email, password);
        Response response = UserSteps.deleteUser(accessToken);
        boolean success = response.jsonPath().getBoolean("success");
        assertTrue(success);
    }
}
