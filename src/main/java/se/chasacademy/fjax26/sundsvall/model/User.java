package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public class User {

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

    public UserRole getRole() { return role; }

    @Override
    public String toString() {
        return String.format("Användare: %s\n\tKontaktinfo: %s\n\tRoll: %s", name, contactInfo, role);
    }
}
