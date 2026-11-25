package se.chasacademy.fjax26.sundsvall.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record Equipment (UUID id, String name, String description, String categoryId, String manufacturer,
                         String supplier, Map<String, Object> attributes, EquipmentStatus status) {

    public Equipment(UUID id, String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes) {
        this(id, name, description, categoryId, manufacturer, supplier, attributes, EquipmentStatus.AVAILABLE);
    }

    public Equipment(UUID id, String name, String description, String categoryId, String manufacturer,
                     String supplier, Map<String, Object> attributes, EquipmentStatus status)
    {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(categoryId, "Category cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");

        this.id = id;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.status = status != null ? status : EquipmentStatus.AVAILABLE;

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
                "ID: %s%n\tEquipment: %s%n\tDescription: %s%n\tStatus: %s%n\tCategory: %s%n\tManufacturer: %s%n\tSupplier: %s",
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

    public Equipment setStatus(EquipmentStatus newStatus) {
        return new Equipment(id, name, description, categoryId, manufacturer, supplier, attributes, newStatus);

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
