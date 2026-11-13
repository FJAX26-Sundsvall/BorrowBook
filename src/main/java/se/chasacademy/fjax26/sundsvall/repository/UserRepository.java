package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    List<User> getAll();

    void saveUser(User user);

    User getUserById(UUID id);

    void removeUser(UUID id);

    Optional<User> findUserByEmail(String email);
}
