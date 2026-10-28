package se.chasacademy.fjax26.sundsvall.model;

import se.chasacademy.fjax26.sundsvall.model.search.SearchableByName;
import se.chasacademy.fjax26.sundsvall.model.search.SearchableByRole;

import java.util.UUID;

public class User implements SearchableByName, SearchableByRole {

    private final UUID id;
    private String name;
    private String contactInfo;
    private UserRole role;


    public User(UUID id, String name, String contactInfo, UserRole role) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.role = role;
    }


    public UUID getId() { return id; }

    public String getName() { return name; }

    public String getContactInfo() { return contactInfo; }

    @Override
    public UserRole getRole() { return role; }

    @Override
    public String toString() {
        return String.format("User: %s\n\tContact info: %s\n\tRole: %s", name, contactInfo, role);
    }

}
