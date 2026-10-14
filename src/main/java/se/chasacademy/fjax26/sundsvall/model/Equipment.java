package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public class Equipment {
    private final UUID id;
    private String name;
    private String description;
    private boolean available;
    private String category;

    public Equipment(UUID id, String name, String description, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.available = true;
        this.category = category;
    }

    public UUID getId(){
        return id;
    }

}
