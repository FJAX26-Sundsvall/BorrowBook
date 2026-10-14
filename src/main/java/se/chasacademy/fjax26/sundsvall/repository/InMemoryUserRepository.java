package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.Leader;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InMemoryUserRepository implements UserRepository {
    Map<UUID, User> users = new HashMap<>();

    public User getUserById(UUID id) {
        return users.get(id);
    }


    public void saveUser(User user) {
        UUID id = UUID.randomUUID();
        users.put(user.getId(), user);
    }

}
