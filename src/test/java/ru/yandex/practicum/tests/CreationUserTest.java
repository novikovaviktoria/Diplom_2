package ru.yandex.practicum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.practicum.osnova.User;
import ru.yandex.practicum.steps.UserSteps;

import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.*;
import static org.junit.Assert.*;

@DisplayName("API: Тесты на создание пользователя")
public class CreationUserTest extends BasementTest {

    private static final String REQUIRED_FIELDS = "Email, password and name are required fields";
    private static final String USER_EXISTS = "User already exists";

    private final UserSteps userSteps = new UserSteps();
    private User user;
    private String createdAccessToken;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        String unique = UUID.randomUUID().toString().substring(0, 8);

        String email = "test+" + unique + "@google.com";

        user = new User()
                .setEmail(email)
                .setPassword(faker.internet().password(8, 16))
                .setName(faker.name().firstName() + "_" + unique);

        createdAccessToken = null;
    }

    @Test
    @DisplayName("Создание пользователя с обязательными полями")
    @Description("Регистрация нового пользователя")
    public void creationUserTest() {
        ValidatableResponse response = userSteps.createUser(user)
                .statusCode(SC_OK)
                .body("accessToken", notNullValue());

        String token = userSteps.extractAccessToken(response);
        assertNotNull("Access token должен быть в ответе", token);
        createdAccessToken = token;
    }

    @Test
    @DisplayName("Cоздание двух одинаковых пользователей")
    @Description("Повторная регистрация одного и того же email должна вернуть ошибку")
    public void impossibleCreationIdenticalUsersTest() {
        ValidatableResponse first = userSteps.createUser(user)
                .statusCode(SC_OK);

        String token = userSteps.extractAccessToken(first);
        assertNotNull("После первой регистрации должен вернуться токен", token);
        createdAccessToken = token;

        userSteps.createUser(user)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(USER_EXISTS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Cоздание пользователя без обязательного поля - name")
    @Description("Обязательное поле - name - пустое")
    public void impossibleCreationUserWithoutName() {
        // СОЗДАЕМ НОВОГО пользователя с пустым именем
        User userWithoutName = new User()
                .setEmail(user.getEmail())
                .setPassword(user.getPassword())
                .setName("");

        userSteps.createUser(userWithoutName)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Cоздание пользователя без обязательного поля - email")
    @Description("Обязательное поле - email - пустое")
    public void impossibleCreationUserWithoutEmail() {
        // СОЗДАЕМ НОВОГО пользователя с пустым email
        User userWithoutEmail = new User()
                .setEmail("")
                .setPassword(user.getPassword())
                .setName(user.getName());

        userSteps.createUser(userWithoutEmail)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Cоздание пользователя без обязательного поля - password")
    @Description("Обязательное поле - password - пустое")
    public void impossibleCreationUserWithoutPassword() {
        // СОЗДАЕМ НОВОГО пользователя с пустым паролем
        User userWithoutPassword = new User()
                .setEmail(user.getEmail())
                .setPassword("")
                .setName(user.getName());

        userSteps.createUser(userWithoutPassword)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание пользователя без всех обязательных полей - email, password, name")
    @Description("Все обязательные поля для регистрации пользователя - пустые")
    public void impossibleCreationUserWithEmptyFields() {
        // СОЗДАЕМ НОВОГО пользователя со всеми пустыми полями
        User emptyUser = new User()
                .setEmail("")
                .setPassword("")
                .setName("");

        userSteps.createUser(emptyUser)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo(REQUIRED_FIELDS))
                .body("success", equalTo(false));
    }

    @After
    public void tearDown() {
        if (createdAccessToken != null && !createdAccessToken.isEmpty()) {
            try {
                ValidatableResponse delResp = userSteps.deleteUser(createdAccessToken);
                int status = delResp.extract().statusCode();
                if (status == SC_ACCEPTED || status == SC_OK) {
                    System.out.println("Пользователь успешно удалён, статус: " + status);
                    createdAccessToken = null;
                } else {
                    System.out.println("Удаление пользователя вернуло статус: " + status +
                            ", тело: " + delResp.extract().asString());
                }
            } catch (Exception e) {
                System.out.println("Ошибка при удалении пользователя: " + e.getMessage());
            }
        } else {
            System.out.println("Пользователь не был создан или токен отсутствует. Удаление не требуется.");
        }
    }
}