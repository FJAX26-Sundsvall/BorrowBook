package se.chasacademy.fjax26.sundsvall.model;

import java.util.Objects;
import java.util.UUID;

public class Equipment {
    private final UUID    id;
    private final String  name;
    private final String  description;
    private boolean available;
    private final String  categoryId;

    public Equipment(UUID id, String name, String description, String categoryId) {
        Objects.requireNonNull(categoryId, "Category cannot be null");

        this.id          = id;
        this.name        = name;
        this.description = description;
        this.available   = true;
        this.categoryId  = categoryId;
    }

    @Override
    public String toString() {
        return String.format("Equipment: %s\n\tDescription: %s\n\tAvailable: %s\n\tCategory: %s",
                name,
                description,
                available ? "For rent" : "Not in stock",
                categoryId);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
