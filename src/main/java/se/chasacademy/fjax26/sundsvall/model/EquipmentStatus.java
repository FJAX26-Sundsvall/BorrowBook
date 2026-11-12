package se.chasacademy.fjax26.sundsvall.model;

/// Lifecycle status of [Equipment]. Only `AVAILABLE` equipment can be booked, and `RETIRED` is final.
/// `toString()` returns the human-readable display name.
public enum EquipmentStatus {
    AVAILABLE("Available"),
    BOOKED("Booked"),
    MAINTENANCE("Maintenance"),
    RETIRED("Retired");

    private final String displayName;

    EquipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

}
