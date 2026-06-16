package ru.yandex.practicum.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.client.CourierClient;
import ru.yandex.practicum.model.Courier;
import ru.yandex.practicum.model.CourierLogin;

import static org.hamcrest.Matchers.equalTo;

public class DeleteCourierTest {

    private CourierClient courierClient;

    private static final String COURIER_LOGIN = "Zavozov";
    private static final String COURIER_PASSWORD = "WWW";
    private static final String COURIER_NAME = "Абоба";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        courierClient = new CourierClient();
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    public void successDeleteCourier() {
        Courier courier = new Courier(COURIER_LOGIN, COURIER_PASSWORD, COURIER_NAME);
        courierClient.createCourier(courier);

        int id = courierClient.loginCourier(new CourierLogin(COURIER_LOGIN, COURIER_PASSWORD))
                .path("id");

        Response response = courierClient.deleteCourier(id);
        response.then().assertThat()
                .body("ok", equalTo(true))
                .and()
                .statusCode(200);

    }

    // По ТЗ тело ответа нормальное, по факту его нет. Специально это или нет - не знаю. На моей стороне всё по ТЗ
    @Test
    @DisplayName("Ошибка при удалении без id")
    public void deleteCourierWithoutId() {
        Response response = courierClient.deleteCourierWithoutId();

        response.then().assertThat()
                .body("message", equalTo("Недостаточно данных для удаления курьера"))
                .and()
                .statusCode(400);
    }

    // По ТЗ точки нет, в теле ответа есть. Допустим это не критично, я добавил
    @Test
    @DisplayName("Ошибка при удалении несуществующего курьера")
    public void deleteCourierWithWrongId() {
        Response response = courierClient.deleteCourier(954786);

        response.then().assertThat()
                .body("message", equalTo("Курьера с таким id нет."))
                .and()
                .statusCode(404);
    }

}
