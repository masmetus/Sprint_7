package ru.yandex.practicum.test;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.practicum.client.OrderClient;
import ru.yandex.practicum.model.Order;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

public class CreateOrderTest {

    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        orderClient = new OrderClient();

        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 6000)
                        .setParam("http.socket.timeout", 6000));

    }


    @ParameterizedTest
    @MethodSource("getOrderColors")
    @DisplayName("Успешное создание заказа с разными цветами")
    public void createOrderWithColors(List<String> colors) {
        Order order = new Order("Валерий",
                "Жмышенко",
                "ул. Пушкина д. Колотушкина",
                4,
                "+79992281814",
                9,
                "2026-06-06",
                "У меня день рождения кста",
                colors);

        Response response = orderClient.createOrder(order);

        response.then().assertThat()
                .body("track", notNullValue())
                .and()
                .statusCode(201);

    }

    private static Stream<Arguments> getOrderColors() {
        return Stream.of(
                Arguments.of(List.of("BLACK")),
                Arguments.of(List.of("GREY")),
                Arguments.of(List.of("BLACK", "GREY")),
                Arguments.of(List.of())
        );
    }
}
