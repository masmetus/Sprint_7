package ru.yandex.practicum.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.yandex.practicum.model.Order;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String ORDER_PATH = "/api/v1/orders";
    private static final String ACCEPT_PATH = "/api/v1/orders/accept/";
    private static final String TRACK_PATH = "/api/v1/orders/track";


    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .and()
                .body(order)
                .when()
                .post(ORDER_PATH);
    }

    @Step("Получение списка заказов")
    public Response getOrdersList() {
        return given()
                .when()
                .get(ORDER_PATH);
    }

}
