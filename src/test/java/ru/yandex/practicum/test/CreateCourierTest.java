package ru.yandex.practicum.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.practicum.client.CourierClient;
import ru.yandex.practicum.model.Courier;
import ru.yandex.practicum.model.CourierLogin;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;

public class CreateCourierTest {

    private CourierClient courierClient;

    private boolean isCourierCreated;
    private Integer courierId;

    private static final String COURIER_LOGIN = "qwe123qwe";
    private static final String COURIER_PASSWORD = "qwe123qwe";
    private static final String COURIER_NAME = "Абоба";

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        courierClient = new CourierClient();
        isCourierCreated = false;
    }


    @Test
    @DisplayName("Создание курьера")
    public void createCourier() {
        Courier courier = new Courier(COURIER_LOGIN, COURIER_PASSWORD, COURIER_NAME);
        Response response = courierClient.createCourier(courier);

        response.then().assertThat()
                .body("ok", equalTo(true))
                .and()
                .statusCode(201);

        isCourierCreated = true;
    }


    @Test
    @DisplayName("Создание курьера с уже существующим логином")
    public void createDuplicateCourier() {
        Courier courier = new Courier(COURIER_LOGIN, COURIER_PASSWORD, COURIER_NAME);
        courierClient.createCourier(courier);
        Response response2 = courierClient.createCourier(courier);

        //Неактуальное описание текста ошибки в доке
        response2.then().assertThat()
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."))
                .and()
                .statusCode(409);

        isCourierCreated = true;
    }

    @ParameterizedTest
    @MethodSource("createInvalidCourier")
    @DisplayName("Создание курьера без обязательных полей")
    public void createCourierWithMissingFields(Courier invalidCourier) {
        Response response = courierClient.createCourier(invalidCourier);

        //Неактуальное описание текста ошибки в доке
        response.then().assertThat()
                .body("message", equalTo("Недостаточно данных для создания учетной записи"))
                .and()
                .statusCode(400);
    }

    @AfterEach
    public void cleanUp() {
        if (isCourierCreated) {
            CourierLogin courierLogin = new CourierLogin(COURIER_LOGIN, COURIER_PASSWORD);
            Response loginBody = courierClient.loginCourier(courierLogin);
            if (loginBody.statusCode() == 200) {
                courierId = loginBody.path("id");
                courierClient.deleteCourier(courierId);
            }
        }
    }

    private static Stream<Arguments> createInvalidCourier() {
        return Stream.of(
                Arguments.of(new Courier(null, COURIER_PASSWORD, COURIER_NAME)),
                Arguments.of(new Courier(COURIER_LOGIN, null, COURIER_NAME)),
                Arguments.of(new Courier(null, null, COURIER_NAME)),
                Arguments.of(new Courier(null, null, null))
        );
    }
}
