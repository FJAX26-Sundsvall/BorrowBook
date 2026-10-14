package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public abstract class User {

    private final UUID id;
    private String name;
    private String contactInfo;

    public User(UUID id, String name, String contactInfo) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
    }


    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getContactInfo() { return contactInfo; }

}
