package se.chasacademy.fjax26.sundsvall.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Equipment {
    private final UUID    id;
    private final String  name;
    private final String  description;
    private boolean available;
    private final String  categoryId;

    private final String manufacturer;
    private final String supplier;

    private final Map<String, Object> attributes;

    public Equipment(UUID id, String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes) {
        Objects.requireNonNull(categoryId, "Category cannot be null");

        this.id          = id;
        this.name        = name;
        this.description = description;
        this.available   = true;
        this.categoryId  = categoryId;
        this.manufacturer = manufacturer;
        this.supplier = supplier;

        this.attributes = attributes != null ? attributes : Map.of();
    }


    @Override
    public String toString() {
        return String.format(
                "ID: %s\n\tEquipment: %s\n\tDescription: %s\n\tAvailability: %s\n\tCategory: %s\n\tManufacturer: %s\n\tSupplier: %s",
                id,
                name,
                description,
                available ? "Available" : "Unavailable",
                categoryId,
                manufacturer,
                supplier
        );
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

    public String getManufacturer() { return manufacturer; }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
