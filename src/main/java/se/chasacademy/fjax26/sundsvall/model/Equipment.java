package se.chasacademy.fjax26.sundsvall.model;

import java.util.Objects;
import java.util.UUID;

public class Equipment {
    private final UUID    id;
    private final String  name;
    private final String  description;
    private       boolean available;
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
        return String.format("Material: %s\n\tBeskrivning: %s\n\tTillgänglig: %s\n\tKategori: %s",
                name,
                description,
                available ? "Tillgänlig" : "Ej tillgänglig",
                categoryId);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
