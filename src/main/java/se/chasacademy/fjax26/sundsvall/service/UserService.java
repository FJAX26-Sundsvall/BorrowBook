package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.*;

/// Service layer for managing [User]s and their equipment favorites.
///
/// Persistence goes through a [UserRepository]; favorites are resolved against [EquipmentService].
public class UserService {

    private final UserRepository repository;
    private final EquipmentService equipmentService;

    /// Creates a new service backed by the given repository and equipment service.
    ///
    /// @param repository       Storage for users.
    /// @param equipmentService Used to validate and resolve favorite equipment.
    public UserService(UserRepository repository, EquipmentService equipmentService) {
        this.repository = repository;
        this.equipmentService = equipmentService;
    }

    /// Guard helper that rejects a null user.
    ///
    /// @param user User to modify Favorite on
    /// @throws IllegalArgumentException if User is null
    private static void checkUserNotNull(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }
    }

    /// Creates a new user with a generated ID and stores it in the repository.
    ///
    /// @param name        Display name of the user.
    /// @param contactInfo Free-text contact details (e.g. email and phone).
    /// @param role        Role controlling the user's permissions and booking limit.
    public void createUser(String name, String contactInfo, UserRole role) {
        repository.saveUser(new User(repository.generateRandomId(), name, contactInfo, role));
    }

    /// Returns all users as an immutable copy.
    ///
    /// @return Immutable list of all users.
    public List<User> getAll() {
        return List.copyOf(repository.getAll());
    }

    /// Looks up a user by ID.
    ///
    /// @param uuid Unique identifier of the user.
    /// @return The matching user.
    /// @throws IllegalArgumentException if no user has the given ID (including when uuid is null).
    public User getUserById(UUID uuid) {
        User foundUser = repository.getUserById(uuid);
        if (foundUser == null) {
            throw new IllegalArgumentException("Could not find user with ID: " + uuid);
        }

        return foundUser;
    }

    /// Finds users whose name contains the given text (case-insensitive).
    ///
    /// @param name Partial or full name to search for.
    /// @return List of matching users; empty if nothing matches.
    /// @throws IllegalArgumentException if name is null or blank.
    public List<User> getUsersByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cant be null or blank");
        }

        List<User> users = getAll();

        return users.stream()
                .filter(e -> e.getName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /// Removes the user with the given ID. Does nothing if no such user exists.
    ///
    /// @param id Unique identifier of the user to remove.
    public void removeUser(UUID id) {
        repository.removeUser(id);
    }

    /// Resolves the user's favorite equipment IDs into [Equipment] instances.
    ///
    /// Favorites pointing at equipment that no longer exists are silently skipped.
    ///
    /// @param user User to get Favorites for
    /// @return List of the user's favorite equipment that currently exists; empty if none.
    /// @throws IllegalArgumentException if User is null
    public List<Equipment> getUserFavorites(User user) {
        checkUserNotNull(user);
        Set<UUID> favorites = user.getEquipmentFavorites();
        return equipmentService.getAll().stream()
                .filter(e -> favorites.contains(e.getId()))
                .toList();
    }

    /// Adds an existing piece of equipment to the user's favorites. Adding the same equipment twice has no effect.
    ///
    /// @param uuid UUID of Equipment
    /// @param user User to modify Favorite on
    /// @throws IllegalArgumentException if any of above is null or if equipment dont exist
    public void addEquipmentUUIDToFavorite(UUID uuid, User user) {
        checkUserNotNull(user);

        if (equipmentService.getEquipmentById(uuid) == null) {
            throw new IllegalArgumentException("Equipment dont exist");
        }

        user.addEquipmentFavorite(uuid);
    }

    /// Equipment does not have to exist, so a favorite of removed Equipment can still be removed.
    ///
    /// @param uuid UUID of Equipment
    /// @param user User to modify Favorite on
    /// @throws IllegalArgumentException if any of above is null and if equipment not in favorites
    public void removeEquipmentFavorite(UUID uuid, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }
        user.removeEquipmentFavorite(uuid);
    }

    /// Removes the given equipment ID from every user's favorites. Requires an `ADMIN` caller.
    ///
    /// Typically called after [EquipmentService#removeEquipment(UUID)] so that no user keeps a dangling favorite.
    ///
    /// @param uuid UUID of the equipment to remove from all favorite lists.
    /// @param user The user performing the operation; must have role `ADMIN`.
    /// @throws IllegalArgumentException if user is null or is not an `ADMIN`.
    public void removeFavoriteFromAllUsers(UUID uuid, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Must be admin to use this");
        }

        getAll().stream()
                .filter(u -> u.getEquipmentFavorites().contains(uuid))
                .forEach(u -> u.removeEquipmentFavorite(uuid));
    }

    public Optional<User> findUserByEmail(String email) {
        return repository.findUserByEmail(email);
    }
}
