package tests;

import io.restassured.RestAssured;
import io.qameta.allure.Step;
import org.junit.Before;

public class BaseTest {

    @Before
    @Step("Настройка окружения")
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }
}