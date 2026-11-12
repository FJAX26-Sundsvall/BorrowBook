package se.chasacademy.fjax26.sundsvall.model;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/// A physical item that can be borrowed. All fields are immutable except [#setStatus(EquipmentStatus)].
///
/// Attribute values are validated against the owning [Category] by the service layer, not here.
public class Equipment {
    private final UUID id;
    private final String name;
    private final String description;
    private EquipmentStatus status;
    private final String categoryId;
    private final String manufacturer;
    private final String supplier;

    private final Map<String, Object> attributes;

    /// Creates equipment with status `AVAILABLE`.
    ///
    /// Blank or null manufacturer/supplier is replaced with `"Unknown"`, and the attribute map is
    /// stored as an immutable copy (empty if null).
    ///
    /// @param id           Unique ID.
    /// @param name         Display name.
    /// @param description  Free-text description.
    /// @param categoryId   ID of the category this equipment belongs to.
    /// @param manufacturer Brand or manufacturer; may be null or blank.
    /// @param supplier     Retailer or point of purchase; may be null or blank.
    /// @param attributes   Category-specific attribute values; may be null.
    /// @throws NullPointerException if id, name, description or categoryId is null.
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

    /// Sets the lifecycle status directly, without any transition checks.
    /// Prefer the `mark*` methods on `EquipmentService`, which enforce the allowed transitions.
    ///
    /// @param status New status.
    /// @throws NullPointerException if status is null.
    public void setStatus(EquipmentStatus status) {
        this.status = Objects.requireNonNull(
                status, "Status cannot be null"
        );
    }

    /// Tells whether the equipment can currently be booked.
    ///
    /// @return `true` if the status is `AVAILABLE`.
    public boolean isAvailable() {
        return status == EquipmentStatus.AVAILABLE;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getSupplier() {
        return supplier;
    }

    /// Returns the category-specific attribute values as an immutable copy.
    ///
    /// @return Immutable map of attribute name to value; empty if none were given.
    public Map<String, Object> getAttributes() {
        return Map.copyOf(attributes);
    }

    public String getDescription() {
        return description;
    }
}
