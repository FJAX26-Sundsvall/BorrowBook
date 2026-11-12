package se.chasacademy.fjax26.sundsvall.model;

/// Lifecycle status of a [Booking]. `PENDING` and `BORROWED` are active; `CANCELED` and `RETURNED` are final.
public enum BookingStatus {
    PENDING,
    BORROWED, // or ACTIVE?
    CANCELED,
    RETURNED;

    /// Tells whether a booking in this status still occupies the equipment and counts toward the user's booking limit.
    ///
    /// @return `true` for `PENDING` and `BORROWED`, `false` otherwise.
    public boolean isActive() {
        return this == PENDING || this == BORROWED;
    }
}
