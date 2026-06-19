package ru.yandex.practicum.test;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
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
import static org.hamcrest.Matchers.notNullValue;

public class LoginCourierTest {

    private CourierClient courierClient;

    private static final String COURIER_LOGIN = "ewq321ewq";
    private static final String COURIER_PASSWORD = "ewq321ewq";
    private static final String COURIER_NAME = "Топич Молоток";


    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        courierClient = new CourierClient();

        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 6000)
                        .setParam("http.socket.timeout", 6000));

        Courier courier = new Courier(COURIER_LOGIN, COURIER_PASSWORD, COURIER_NAME);
        courierClient.createCourier(courier);
    }


    @Test
    @DisplayName("Успешный вход в систему")
    public void courierLogin() {
        CourierLogin courierLogin = new CourierLogin(COURIER_LOGIN, COURIER_PASSWORD);
        Response response = courierClient.loginCourier(courierLogin);

        response.then().assertThat()
                .body("id", notNullValue())
                .and()
                .statusCode(200);
    }

    @ParameterizedTest
    @MethodSource("getLoginMissingFields")
    @DisplayName("Логин в системе без обязательных полей")
    public void loginWithMissingFields(CourierLogin invalidCourier) {
        Response response = courierClient.loginCourier(invalidCourier);

        response.then().assertThat()
                .body("message", equalTo("Недостаточно данных для входа"))
                .and()
                .statusCode(400);
    }

    @ParameterizedTest
    @MethodSource("getWrongCredentials")
    @DisplayName("Логин в системе под несуществующими кредами")
    public void loginWithWrongCredentials(CourierLogin invalidCourier) {
        Response response = courierClient.loginCourier(invalidCourier);

        response.then().assertThat()
                .body("message", equalTo("Учетная запись не найдена"))
                .and()
                .statusCode(404);
    }


    @AfterEach
    public void cleanUp() {
        CourierLogin courierLogin = new CourierLogin(COURIER_LOGIN, COURIER_PASSWORD);
        Response loginResponse = courierClient.loginCourier(courierLogin);

        if (loginResponse.statusCode() == 200) {
            Integer id = loginResponse.path("id");
            courierClient.deleteCourier(id);
        }

    }

    private static Stream<Arguments> getLoginMissingFields() {
        return Stream.of(
                Arguments.of(new CourierLogin(null, COURIER_PASSWORD)),
                Arguments.of(new CourierLogin(COURIER_LOGIN, null)),
                Arguments.of(new CourierLogin(null, null))
        );
    }

    private static Stream<Arguments> getWrongCredentials() {
        return Stream.of(
                Arguments.of(new CourierLogin("zavoz_ww", COURIER_PASSWORD)),
                Arguments.of(new CourierLogin(COURIER_LOGIN, "zavoz_ww")),
                Arguments.of(new CourierLogin("zavoz_ww", "zavoz_www"))
        );
    }
}
