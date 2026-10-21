package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public class User {

    private final UUID id;
    private String name;
    private String contactInfo;
    private UserRole role;
    private int activeLoans;


    public User(UUID id, String name, String contactInfo, UserRole role) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.role = role;
        activeLoans = 0;
    }


    public UUID getId() { return id; }

    public String getName() { return name; }

    public String getContactInfo() { return contactInfo; }

    public UserRole getRole() { return role; }

    public int getActiveLoans(){ return activeLoans; }

    public void incrementActiveLoans(){ activeLoans += 1; }

    public void decrementActiveLoans(){ activeLoans -= 1; }

    @Override
    public String toString() {
        return String.format("User: %s\n\tContact info: %s\n\tRole: %s", name, contactInfo, role);
    }
}
