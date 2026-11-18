package se.chasacademy.fjax26.sundsvall.exceptions;

public class BookingHasWrongStateBeforeBorrowedException extends RuntimeException {
    public BookingHasWrongStateBeforeBorrowedException() {
        String message = "Status of booking must be PENDING before change to BORROWED";
        super(message);
    }
}
