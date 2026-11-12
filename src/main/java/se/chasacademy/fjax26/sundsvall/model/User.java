package se.chasacademy.fjax26.sundsvall.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/// A person who can borrow equipment. Holds identity, contact details, a [UserRole]
/// and a mutable set of favorite equipment IDs.
public class User {

    private final UUID id;
    private String name;
    private String contactInfo;
    private UserRole role;
    private final Set<UUID> equipmentFavorites;


    /// Creates a user with an empty favorites set. No validation is performed.
    ///
    /// @param id          Unique ID.
    /// @param name        Display name.
    /// @param contactInfo Free-text contact details (e.g. email and phone).
    /// @param role        Role controlling permissions and booking limit.
    public User(UUID id, String name, String contactInfo, UserRole role) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.role = role;
        this.equipmentFavorites = new HashSet<>();
    }


    public UUID getId() { return id; }

    public String getName() { return name; }

    public String getContactInfo() { return contactInfo; }

    public UserRole getRole() { return role; }

    /// Returns the IDs of the user's favorite equipment as an immutable copy.
    ///
    /// @return Immutable set of equipment IDs; empty if none.
    public Set<UUID> getEquipmentFavorites() {
        return Set.copyOf(equipmentFavorites);
    }

    /// Adds an equipment ID to the favorites. Adding an ID that is already present has no effect.
    ///
    /// @param equipmentUUIDAddAsFavorite ID of the equipment to add.
    public void addEquipmentFavorite(UUID equipmentUUIDAddAsFavorite) {
        equipmentFavorites.add(equipmentUUIDAddAsFavorite);
    }

    /// Removes an equipment ID from the favorites.
    ///
    /// @param equipmentUUIDRemoveAsFavorite ID of the equipment to remove.
    /// @throws IllegalArgumentException if the ID is not in the favorites.
    public void removeEquipmentFavorite(UUID equipmentUUIDRemoveAsFavorite) {
        if (equipmentFavorites.contains(equipmentUUIDRemoveAsFavorite)) {
            equipmentFavorites.remove(equipmentUUIDRemoveAsFavorite);
        } else {
            throw new IllegalArgumentException("Equipment not in Favorite List");
        }
    }

    @Override
    public String toString() {
        return String.format("User: %s\n\tContact info: %s\n\tRole: %s", name, contactInfo, role);
    }

}
