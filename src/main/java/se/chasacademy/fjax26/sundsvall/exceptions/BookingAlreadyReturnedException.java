package se.chasacademy.fjax26.sundsvall.exceptions;

public class BookingAlreadyReturnedException extends IllegalStateException {
    public BookingAlreadyReturnedException(String message) {
        super(message);
    }
}
