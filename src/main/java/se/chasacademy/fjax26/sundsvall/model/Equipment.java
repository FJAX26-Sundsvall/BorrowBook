package se.chasacademy.fjax26.sundsvall.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class Equipment {
    private final UUID id;
    private final String name;
    private final String description;
    private EquipmentStatus status;
    private final String categoryId;
    private final String manufacturer;
    private final String supplier;

    private final Map<String, Object> attributes;

    public Equipment(
            UUID id,
            String name,
            String description,
            String categoryId,
            String manufacturer,
            String supplier,
            Map<String, Object> attributes
    ) {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(categoryId, "Category cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");

        this.id = id;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.status = EquipmentStatus.AVAILABLE;

        this.manufacturer = (manufacturer == null || manufacturer.isBlank())
                ? "Unknown" : manufacturer;

        this.supplier = (supplier == null || supplier.isBlank())
                ? "Unknown" : supplier;

        this.attributes = attributes != null
                ? Map.copyOf(attributes)
                : Map.of();
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %s%n\tEquipment: %s%n\tDescription: %s%n\tStatus: %s%n\tCategory: %s%n\tManufacturer: %s%n\tSupplier: %s", //bytte till %n for new line
                id,
                name,
                description,
                status,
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

    public String getCategory() {
        return categoryId;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = Objects.requireNonNull(
                status, "Status cannot be null"
        );
    }

    public boolean isAvailable() {
        return status == EquipmentStatus.AVAILABLE;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getSupplier() {
        return supplier;
    }

    public Map<String, Object> getAttributes() {
        return Map.copyOf(attributes);
    }

    public String getDescription() {
        return description;
    }
}
