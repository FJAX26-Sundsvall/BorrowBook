package se.chasacademy.fjax26.sundsvall.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record Equipment(
        UUID id, String name, String description, String categoryId, String manufacturer,
        String supplier, Map<String, Object> attributes, EquipmentStatus status, LocalDate purchaseDate,
        int warrantyDurationMonths
) {

    public static final String UNKNOWN = "Unknown";

    public Equipment(UUID id, String name, String description, String categoryId, String manufacturer, String supplier, Map<String, Object> attributes, LocalDate purchaseDate, int warrantyDurationMonths) {
        this(id, name, description, categoryId, manufacturer, supplier, attributes, EquipmentStatus.AVAILABLE, purchaseDate, warrantyDurationMonths);
    }

    public Equipment {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(categoryId, "Category cannot be null");
        Objects.requireNonNull(name, "Name cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");
        if (warrantyDurationMonths < 0) throw new IllegalArgumentException("Warranty duration cannot be negative");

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

    public Optional<LocalDate> findPurchaseDate() {
        return Optional.ofNullable(purchaseDate);
    }

    public Optional<LocalDate> warrantyExpirationDate() {
        return findPurchaseDate().map(date -> date.plusMonths(warrantyDurationMonths));
    }

    public boolean isWarrantyExpired(LocalDate date) {
        return warrantyExpirationDate()
                .map(date::isAfter)
                .orElse(false);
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
        return new Equipment(id, name, description, categoryId, manufacturer, supplier, attributes, newStatus, purchaseDate, warrantyDurationMonths);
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
