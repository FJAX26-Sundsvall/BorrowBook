package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.*;

/// [UserRepository] backed by an in-memory `HashMap` keyed by user ID. Not thread-safe; data is lost when the JVM exits.
public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    /// Returns the user with the given ID, or `null` if the map has no such key.
    ///
    /// @param id User ID.
    /// @return The matching user, or `null`.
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

    /// Inserts or replaces the user under its own ID (upsert).
    ///
    /// @param user User to store.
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
