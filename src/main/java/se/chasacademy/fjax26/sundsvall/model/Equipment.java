package se.chasacademy.fjax26.sundsvall.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record Equipment(UUID id, String name, String description, String categoryId, String manufacturer,
                         String supplier, Map<String, Object> attributes, EquipmentStatus status) {

    public static final String UNKNOWN = "Unknown";

    public Equipment(UUID id, String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes) {
        this(id, name, description, categoryId, manufacturer, supplier, attributes, EquipmentStatus.AVAILABLE);
    }

    public Equipment {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(categoryId, "Category cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");

        status = status != null ? status : EquipmentStatus.AVAILABLE;

        manufacturer = (manufacturer == null || manufacturer.isBlank())
                ? UNKNOWN : manufacturer;

        supplier = (supplier == null || supplier.isBlank())
                ? UNKNOWN : supplier;

        attributes = attributes != null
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

    @JsonIgnore
    public String getCategory() {
        return categoryId;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public Equipment withStatus(EquipmentStatus newStatus) {
        Objects.requireNonNull(newStatus, "Status cannot be null");
        return new Equipment(id, name, description, categoryId, manufacturer, supplier, attributes, newStatus);
    }

    @JsonIgnore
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
