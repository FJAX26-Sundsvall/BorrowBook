package se.chasacademy.fjax26.sundsvall.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingEventTest {

    private final UUID bookingId = UUID.randomUUID();
    private final UUID itemId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();
    private final LocalDateTime time = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Test
    void eventShouldIdentifyBookingAndType() {
        // Arrange
        BookingEventType type = BookingEventType.CREATED;

        // Act
        BookingEvent event = new BookingEvent(type, bookingId, itemId, customerId, "Football", time);

        // Assert
        assertEquals(type, event.type());
        assertEquals(bookingId, event.bookingId());
        assertEquals(itemId, event.itemId());
        assertEquals(customerId, event.customerId());
        assertEquals(time, event.loggedAtTime());
    }

    @Test
    void eventTypeShouldSupportAllRequiredTypes() {
        // Arrange
        BookingEventType[] expected = {
                BookingEventType.CREATED,
                BookingEventType.RETURNED,
                BookingEventType.CANCELLED,
                BookingEventType.OVERDUE
        };

        // Act
        BookingEventType[] actual = BookingEventType.values();

        // Assert
        assertArrayEquals(expected, actual);
    }

    @Test
    void eventShouldRejectNullBookingId() {
        // Arrange
        BookingEventType type = BookingEventType.CREATED;

        // Act
        Executable act = () -> new BookingEvent(type, null, itemId, customerId, "Football", time);

        // Assert
        assertThrows(NullPointerException.class, act);
    }

    @Test
    void listenerCanBeImplementedWithLambda() {
        // Arrange
        List<BookingEvent> received = new ArrayList<>();
        BookingEventListener listener = event -> received.add(event);
        BookingEvent event = new BookingEvent(
                BookingEventType.RETURNED, bookingId, itemId, customerId, "Football", time);

        // Act
        listener.onBookingEvent(event);

        // Assert
        assertEquals(List.of(event), received);
    }
}
