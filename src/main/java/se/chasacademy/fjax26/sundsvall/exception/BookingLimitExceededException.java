package se.chasacademy.fjax26.sundsvall.exception;

import java.util.UUID;

public class BookingLimitExceededException extends RuntimeException {

    private final UUID customerId;

    public BookingLimitExceededException(UUID customerId, int maxActiveBookings) {
        super("Customer " + customerId +
                " has reached the maximum limit of " + maxActiveBookings + " active bookings.");
        this.customerId = customerId;
    }

    public UUID getCustomerId() {
        return customerId;
    }
}