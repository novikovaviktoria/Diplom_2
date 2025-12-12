package ru.yandex.practicum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import net.datafaker.Faker;
import org.junit.Before;
import org.junit.Test;
import org.junit.After;
import ru.yandex.practicum.osnova.Order;
import ru.yandex.practicum.osnova.User;
import ru.yandex.practicum.steps.OrderSteps;
import ru.yandex.practicum.steps.UserSteps;

import java.util.List;
import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

@DisplayName("API: Тесты на создание заказа")
public class CreationOrderTest extends BasementTest {

    private final UserSteps userSteps = new UserSteps();
    private final OrderSteps orderSteps = new OrderSteps();

    private User user;
    private String creationAccessToken;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        String unique = UUID.randomUUID().toString().substring(0, 8);

        user = new User()
                .setEmail("test+" + unique + "@google.com")
                .setPassword(faker.internet().password(8, 16))
                .setName(faker.name().firstName() + "_" + unique);

        creationAccessToken = null;
        userSteps.createUser(user).statusCode(SC_OK);
    }

    @Test
    @DisplayName("Заказ с авторизацией и ингредиентами из меню")
    @Description("Новый заказ")
    public void creationOrderWithAuthAndIngredients() {

        List<String> validIngredients = OrderSteps.getValidIngredientIds();
        assertNotNull("Список ингредиентов не должен быть null", validIngredients);
        assertFalse("Список ингредиентов не должен быть пуст", validIngredients.isEmpty());


        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull("Должен быть получен токен после логина пользователя", token);
        creationAccessToken = token;

        Order order = new Order(validIngredients);
        ValidatableResponse response = orderSteps.creationOrder(order, creationAccessToken);
        response
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Заказ без авторизации")
    @Description("Создание публичного заказа")
    public void shouldCreateOrderWithoutAuth() {

        List<String> validIngredients = OrderSteps.getValidIngredientIds();
        assertNotNull(validIngredients);
        assertFalse(validIngredients.isEmpty());

        Order order = new Order(List.of(validIngredients.get(0)));
        ValidatableResponse response = orderSteps.creationOrderWithoutAuthorization(order);

        response
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Заказ без ингредиентов")
    @Description("Создание пустого заказа")
    public void failToCreateOrderWithoutIngredients() {


        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull(token);
        creationAccessToken = token;

        Order emptyOrder = new Order();
        ValidatableResponse response = orderSteps.creationOrder(emptyOrder, creationAccessToken);

        response
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Заказ с невалидным хешем ингредиентов")
    @Description("Нельзя создать заказ с неверным набором ингредиентов")
    public void failToCreateOrderWithInvalidHash() {

        ValidatableResponse loginResponse = userSteps.loginUser(new User().setEmail(user.getEmail()).setPassword(user.getPassword()));
        String token = userSteps.extractAccessToken(loginResponse);
        assertNotNull(token);
        creationAccessToken = token;

        List<String> invalidIngredients = List.of("invalid_ingredient_hash");
        Order fakeOrder = new Order(invalidIngredients);

        ValidatableResponse response = orderSteps.creationOrder(fakeOrder, creationAccessToken);

        int status = response.extract().statusCode();
        assertEquals("Ожидается 500 при неверных id ингредиентов, фактически: " + status, SC_INTERNAL_SERVER_ERROR, status);
    }

    @After
    public void tearDown() {
        if (creationAccessToken != null && !creationAccessToken.isEmpty()) {
            try {
                ValidatableResponse delResp = userSteps.deleteUser(creationAccessToken);
                int status = delResp.extract().statusCode();
                if (status == SC_ACCEPTED || status == SC_OK) {
                    System.out.println("Пользователь успешно удалён, статус: " + status);
                    creationAccessToken = null;
                } else {
                    System.out.println("Удаление пользователя вернуло статус: " + status +
                            ", тело: " + delResp.extract().asString());
                }
            } catch (Exception e) {
                System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
            }
        }
    }
}
