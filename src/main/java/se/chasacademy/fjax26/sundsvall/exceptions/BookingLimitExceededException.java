package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class BookingLimitExceededException extends RuntimeException {

    public BookingLimitExceededException(UUID customerId, int maxActiveBookings) {
        super("Customer " + customerId +
                " has reached the maximum limit of " + maxActiveBookings + " active bookings.");
    }
}


