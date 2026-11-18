package se.chasacademy.fjax26.sundsvall.exceptions;

public class BookingLimitExceededException extends IllegalStateException {
    public BookingLimitExceededException(String message) {
        super(message);
    }
}
