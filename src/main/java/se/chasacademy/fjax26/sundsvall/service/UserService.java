package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.*;

public class UserService {

    private final UserRepository repository;
    private final EquipmentService equipmentService;
    private final ActivityService activityService;

    public UserService(UserRepository repository, EquipmentService equipmentService, ActivityService activityService) {
        this.repository = repository;
        this.equipmentService = equipmentService;
        this.activityService = activityService;
    }

    /// @param user User to modify Favorite on
    /// @throws IllegalArgumentException if User is null
    private static void checkUserNotNull(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }
    }

    public User createUser(User performedBy, String name, String contactInfo, UserRole role) {
        Objects.requireNonNull(performedBy, "Performed by cannot be null");
        UUID performedByID = performedBy.getId();

        requireUserPermission(performedBy, "Attempt at creating new user");

        User createdUser = new User(repository.generateRandomId(), name, contactInfo, role);
        repository.save(createdUser);
        activityService.logActivity(performedByID, ActivityType.USER_CREATED, "User successfully created");
        return createdUser;
    }

    public List<User> getAll() {
        return List.copyOf(repository.findAll());
    }

    public User getUserById(UUID uuid) {
        Optional<User> foundUser = repository.findById(uuid);
        return foundUser.orElseThrow(() -> new IllegalArgumentException("Could not find user with ID: " + uuid));
    }

    public List<User> getUsersByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cant be null or blank");
        }

        List<User> users = getAll();

        return List.copyOf(users.stream()
                .filter(e -> e.getName().toLowerCase(Locale.ROOT)
                        .contains(name.toLowerCase(Locale.ROOT)))
                .toList());
    }

    /// @param user User to get Favorites for
    /// @throws IllegalArgumentException if User is null
    public List<Equipment> getUserFavorites(User user) {
        checkUserNotNull(user);
        Set<UUID> favorites = user.getEquipmentFavorites();
        return List.copyOf(equipmentService.getAll().stream()
                .filter(e -> favorites.contains(e.getId()))
                .toList());
    }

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


    // PRIVATE HELPERS
    private void requireUserPermission(User performedBy, String actionDescription) {
        if (!performedBy.getRole().hasPermission(Permission.MANAGE_USERS)) {
            activityService.logActivity(performedBy.getId(), ActivityType.UNAUTHORIZED_ACCESS, actionDescription);
            throw new UnauthorizedAccessException("Unauthorized " + actionDescription.toLowerCase(Locale.ROOT));
        }
    }
}
