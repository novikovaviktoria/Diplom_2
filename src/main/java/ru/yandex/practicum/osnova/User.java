//package ru.yandex.practicum.osnova;
//
//import com.fasterxml.jackson.annotation.JsonProperty;
//import com.fasterxml.jackson.annotation.JsonInclude;
//
//@JsonInclude(JsonInclude.Include.NON_NULL)
//public class User {
//
//    @JsonProperty("email")
//    private String email;
//
//    @JsonProperty("password")
//    private String password;
//
//    @JsonProperty("name")
//    private String name;
//
//    private String accessToken;
//
//    public User() {
//    }
//
//    public User(String email, String password, String name) {
//        this.email = email;
//        this.password = password;
//        this.name = name;
//
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public User setEmail(String email) {
//        this.email = email;
//        return this;
//    }

//    public String getPassword() {
//        return password;
//    }
//
//    public User setPassword(String password) {
//        this.password = password;
//        return this;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public User setName(String name) {
//        this.name = name;
//        return this;
//    }
//
//    public String getAccessToken() {
//        return accessToken;
//    }
//
//    public void setAccessToken(String accessToken) {
//        this.accessToken = accessToken;
//    }
//}


package ru.yandex.practicum.osnova;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class User {

    @JsonProperty("email")
    private String email;

    @JsonProperty("password")
    private String password;

    @JsonProperty("name")
    private String name;

    @JsonProperty("accessToken")
    private String accessToken;

    // Дополнительный конструктор без accessToken (если нужно сохранить старую логику)
    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }
}