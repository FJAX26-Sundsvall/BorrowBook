package se.chasacademy.fjax26.sundsvall.model;

public enum BookingStatus {
    PENDING,
    SHIPPED,
    CANCELED,
    RETURNED;

    public boolean isActive() {
        return this == PENDING || this == SHIPPED;
    }
}
