package se.chasacademy.fjax26.sundsvall.exceptions;

public class BookingCanceledException extends IllegalStateException {
    public BookingCanceledException(String message) {
        super(message);
    }
}
