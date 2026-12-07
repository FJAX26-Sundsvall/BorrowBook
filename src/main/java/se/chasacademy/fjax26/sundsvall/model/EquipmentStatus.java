package se.chasacademy.fjax26.sundsvall.model;

public enum EquipmentStatus {
    AVAILABLE("Available"),
    BOOKED("Booked"),
    MAINTENANCE("Maintenance"),
    RETIRED("Retired"),
    DECOMMISSIONED("Decommissioned"); // warranty expired

    private final String displayName;

    EquipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

}
