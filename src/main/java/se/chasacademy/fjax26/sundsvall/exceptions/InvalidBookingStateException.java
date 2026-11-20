package se.chasacademy.fjax26.sundsvall.exceptions;

public class InvalidBookingStateException extends IllegalStateException {
    public InvalidBookingStateException(String message) {
        super(message);
    }
}
