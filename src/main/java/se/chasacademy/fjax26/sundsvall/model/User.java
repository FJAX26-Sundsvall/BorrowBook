package se.chasacademy.fjax26.sundsvall.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class User implements SearchableByName, SearchableByRole {

    private final UUID id;
    private String name;
    private String contactInfo;
    private UserRole role;
    private final Set<UUID> equipmentFavorites;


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

    @Override
    public UserRole getRole() { return role; }

    public Set<UUID> getEquipmentFavorites() {
        return Set.copyOf(equipmentFavorites);
    }

    public void addEquipmentFavorite(UUID equipmentUUIDAddAsFavorite) {
        equipmentFavorites.add(equipmentUUIDAddAsFavorite);
    }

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
