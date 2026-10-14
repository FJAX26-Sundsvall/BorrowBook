package se.chasacademy.fjax26.sundsvall.model;

import java.util.UUID;

public class Equipment {
    private final UUID id;
    private String name;
    private String description;
    private boolean available;
    private Category category;

    public Equipment(String name, String description, Category category) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.available = true;
        this.category = category;
    }


}
