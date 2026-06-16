package ru.yandex.practicum.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.client.OrderClient;

import java.util.List;

import static org.hamcrest.Matchers.*;

public class GetOrdersTest {

    private OrderClient orderClient;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Успешное получение списка заказов")
    public void getOrdersListSuccess() {
        Response response = orderClient.getOrdersList();

        response.then().assertThat()
                .body("orders", isA(List.class))
                .body("orders", not(empty()))
                .and()
                .statusCode(200);
    }
}
