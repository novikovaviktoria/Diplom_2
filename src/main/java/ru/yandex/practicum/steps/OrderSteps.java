package ru.yandex.practicum.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.practicum.osnova.Order;

import java.util.List;

import static io.restassured.RestAssured.given;
import static ru.yandex.practicum.url.ApiHand.GET_INGREDIENTS;
import static ru.yandex.practicum.url.ApiHand.POST_ORDERS;
import static ru.yandex.practicum.steps.UserSteps.getSpec;

public class OrderSteps {

    @Step("Создание заказа с авторизацией")
    public ValidatableResponse creationOrder(Order order, String bearerAndToken) {
        return given()
                .spec(getSpec(bearerAndToken))
                .body(order)
                .when()
                .post(POST_ORDERS)
                .then();
    }

    @Step("Создание заказа без авторизации")
    public ValidatableResponse creationOrderWithoutAuthorization(Order order) {
        return given()
                .spec(getSpec()) // без токена
                .body(order)
                .when()
                .post(POST_ORDERS)
                .then();
    }

    @Step("Получение списка ингредиентов")
    public static ValidatableResponse getIngredients() {
        return given()
                .spec(getSpec())
                .when()
                .get(GET_INGREDIENTS)
                .then();
    }

    @Step("Получение списка валидных ID ингредиентов")
    public static List<String> getValidIngredientIds() {
        return getIngredients().extract().path("data._id");
    }
}
