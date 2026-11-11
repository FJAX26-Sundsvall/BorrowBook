package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class UserService {

    private final UserRepository repository;
    private final EquipmentService equipmentService;

    public UserService(UserRepository repository, EquipmentService equipmentService) {
        this.repository = repository;
        this.equipmentService = equipmentService;
    }

    /// @param user User to modify Favorite on
    /// @throws IllegalArgumentException if User is null
    private static void checkUserNotNull(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }
    }

    public void createUser(String name, String contactInfo, UserRole role) {
        repository.saveUser(new User(repository.generateRandomId(), name, contactInfo, role));
    }

    public List<User> getAll() {
        return List.copyOf(repository.getAll());
    }

    public User getUserById(UUID uuid) {
        User gettedUser = repository.getUserById(uuid);
        if (gettedUser == null) {
            throw new IllegalArgumentException("Could not find user with ID: " + uuid);
        }

        return gettedUser;
    }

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

    public void removeUser(UUID id) {
        repository.removeUser(id);
    }

    /// @param user User to get Favorites for
    /// @throws IllegalArgumentException if User is null
    public List<Equipment> getUserFavorites(User user) {
        checkUserNotNull(user);
        Set<UUID> favorites = user.getEquipmentFavorites();
        return equipmentService.getAll().stream()
                .filter(e -> favorites.contains(e.getId()))
                .toList();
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
}
