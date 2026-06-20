package utils;

import model.User;

import java.util.UUID;

public class RandomUser {

    public static User getRandomUser() {

        return new User(
                UUID.randomUUID() + "@yandex.ru",
                "password",
                UUID.randomUUID().toString()
        );
    }
}
