package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    public User getUserById(UUID id) {
        return users.get(id);
    }

    @Override
    public List<User> getAll() {
        return List.copyOf(users.values());
    }

    @Override
    public void removeUser(UUID id) {
        users.remove(id);
    }

    public void saveUser(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findUserByEmail(String email) {
        if (email == null || email.isBlank() || !email.trim().contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }

        return users.values().stream()
                .filter(user -> user.getContactInfo() != null)
                .filter(user -> Arrays.stream(user.getContactInfo().split(","))
                        .map(String::trim)
                        .filter(contact -> contact.contains("@"))
                        .anyMatch(contact -> contact.equalsIgnoreCase(email.trim())))
                .findFirst();
    }

}
