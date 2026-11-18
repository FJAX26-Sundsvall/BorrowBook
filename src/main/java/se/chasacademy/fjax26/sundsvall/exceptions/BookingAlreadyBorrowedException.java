package se.chasacademy.fjax26.sundsvall.exceptions;

public class BookingAlreadyBorrowedException extends IllegalStateException {
    public BookingAlreadyBorrowedException(String message) {
        super(message);
    }
}
