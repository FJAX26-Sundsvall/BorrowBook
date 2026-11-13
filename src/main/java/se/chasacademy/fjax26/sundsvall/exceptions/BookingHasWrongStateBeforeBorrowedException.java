package se.chasacademy.fjax26.sundsvall.exceptions;

/// Thrown by `BookingService.setBookingStatusBorrowed` when the booking is not `PENDING`,
/// i.e. it has already been borrowed, returned or cancelled.
public class BookingHasWrongStateBeforeBorrowedException extends RuntimeException {
    /// Creates the exception with a fixed message describing the required `PENDING` state.
    public BookingHasWrongStateBeforeBorrowedException() {
        String message = "Status of booking must be PENDING before change to BORROWED";
        super(message);
    }
}
