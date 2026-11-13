package se.chasacademy.fjax26.sundsvall.repository;

import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/// Storage contract for [User]s, keyed by the user's UUID.
public interface UserRepository {

    /// Generates a new random ID for a user.
    ///
    /// @return A fresh random UUID.
    default UUID generateRandomId() {
        return UUID.randomUUID();
    }

    /// Returns all stored users.
    ///
    /// @return All users.
    List<User> getAll();

    /// Stores a user. Saving a user whose ID already exists replaces the previous version.
    ///
    /// @param user User to store.
    void saveUser(User user);

    /// Looks up a user by ID.
    ///
    /// @param id User ID.
    /// @return The matching user, or `null` if none exists.
    User getUserById(UUID id);

    /// Removes the user with the given ID. Does nothing if none exists.
    ///
    /// @param id User ID.
    void removeUser(UUID id);

    Optional<User> findUserByEmail(String email);
}
