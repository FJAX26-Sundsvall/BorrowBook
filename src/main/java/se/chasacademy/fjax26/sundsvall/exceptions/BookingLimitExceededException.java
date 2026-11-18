package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class BookingLimitExceededException extends RuntimeException {

    public BookingLimitExceededException(UUID customerId, int maxActiveBookings) {
        super("Customer " + customerId +
                " has reached the maximum limit of " + maxActiveBookings + " active bookings.");
    }
}
//hur vi testar? --> vi kontrolerar inte excepton
// vi kontrolerear att affärsregeln fungerar och kastar rätt exception
//varje exception har ett eget klass
//istället för att testa varje exception klass, testar vi business logic
//field getter -->om vi använder exception bara för att skicka fel meddelande vi behöver inte de
//vilket businesss logic bör sönder vi kontrolera och spesirerar våran info
//Vi sköter fel meddelande med super constructor
