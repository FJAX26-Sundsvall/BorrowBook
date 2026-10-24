package se.chasacademy.fjax26.sundsvall.model;

public enum EquipmentStatus {
    AVAILABLE("Available"),
    BOOKED("Booked"),
    MAINTENANCE("Under Maintenance"),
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
