package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.UUID;

public interface UserRepository {
    void saveUser(User user);
    User getUserById(UUID id);

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }
}
