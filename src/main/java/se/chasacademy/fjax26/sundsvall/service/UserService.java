package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class UserService implements Service<User> {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    /// @param equipmentService Needed for fault handling
    /// @param user             User to modify Favorite on
    /// @throws IllegalArgumentException if any of above is null
    private static void checkUserAndServiceNotNull(EquipmentService equipmentService, User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cant be null");
        }

        if (equipmentService == null) {
            throw new IllegalArgumentException("Service cant be null");
        }
    }

    public void createUser(String name, String contactInfo, UserRole role) {
        repository.saveUser(new User(repository.generateRandomId(), name, contactInfo, role));
    }

    public List<User> getAll() {
        return List.copyOf(repository.getAll());
    }

    public void removeUser(UUID id) {
        repository.removeUser(id);
    }

    /// @param equipmentService Service to look up the favorite Equipment in
    /// @param user             User to get Favorites for
    /// @throws IllegalArgumentException if any of above is null
    public List<Equipment> getUserFavorites(EquipmentService equipmentService, User user) {
        checkUserAndServiceNotNull(equipmentService, user);
Set<UUID> favorites = user.getEquipmentFavorites();
return equipmentService.getAll().stream()
        .filter(e -> favorites.contains(e.getId()))
        .toList();
                .filter(e -> user.getEquipmentFavorites().contains(e.getId()))
                .toList());
    }

    /// @param equipmentService Needed for fault handling
    /// @param uuid             UUID of Equipment
    /// @param user             User to modify Favorite on
    /// @throws IllegalArgumentException if any of above is null or if equipment dont exist
    public void addEquipmentUUIDToFavorite(EquipmentService equipmentService, UUID uuid, User user) {
        checkUserAndServiceNotNull(equipmentService, user);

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
