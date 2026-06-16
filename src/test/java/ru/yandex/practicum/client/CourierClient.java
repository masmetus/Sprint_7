package ru.yandex.practicum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.practicum.model.Courier;
import ru.yandex.practicum.model.CourierLogin;

import static io.restassured.RestAssured.given;

public class CourierClient {

    private static final String BASE_PATH = "/api/v1/courier/";
    private static final String LOGIN_PATH = "/api/v1/courier/login";


    @Step("Создание курьера с логином: {courier.login}")
    public Response createCourier(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(courier)
                .when()
                .post(BASE_PATH);
    }

    //Нужно для тестов логина. Чтобы нагляднее понять, какие падают. А так, показывать пароли - плохо
    @Step("Вход в систему под логином: {0.login} и паролем {0.password}")
    public Response loginCourier(CourierLogin login) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(login)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Удаление курьера с id = {0}")
    public Response deleteCourier(Integer courierId) {
        return given()
                .when().delete(BASE_PATH + courierId);
    }

    @Step("Удаление курьера без указания id")
    public Response deleteCourierWithoutId() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete("/api/v1/courier/");
    }
}
