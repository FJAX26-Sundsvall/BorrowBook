package se.chasacademy.fjax26.sundsvall.model;

public enum BookingStatus {
    PENDING,
    BORROWED, // or ACTIVE?
    CANCELED,
    RETURNED;

    public boolean isActive() {
        return this == PENDING || this == BORROWED;
    }
}
