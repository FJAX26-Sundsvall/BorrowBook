package se.chasacademy.fjax26.sundsvall.model;

public enum BookingStatus {
    PENDING,
    BORROWED,
    CANCELED,
    RETURNED;

    public boolean isActive() {
        return this == PENDING || this == BORROWED;
    }
}
