package se.chasacademy.fjax26.sundsvall.event;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingEventTest {

    private final UUID bookingId = UUID.randomUUID();
    private final UUID itemId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();
    private final Instant time = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void eventShouldIdentifyBookingAndType() {
        // Arrange
        BookingEventType type = BookingEventType.CREATED;

        // Act
        BookingEvent event = new BookingEvent(type, bookingId, List.of(itemId), customerId, List.of("Football"), time);

        // Assert
        assertEquals(type, event.type());
        assertEquals(bookingId, event.bookingId());
        assertEquals(List.of(itemId), event.itemIds());
        assertEquals(customerId, event.customerId());
        assertEquals(time, event.loggedAtTime());
        assertEquals(List.of("Football"), event.itemNames());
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
        Executable act = () -> new BookingEvent(type, null, List.of(itemId), customerId, List.of("Football"), time);

        // Assert
        assertThrows(NullPointerException.class, act);
    }

    @Test
    void listenerCanBeImplementedWithLambda() {
        // Arrange
        List<BookingEvent> received = new ArrayList<>();
        BookingEventListener listener = event -> received.add(event);
        BookingEvent event = new BookingEvent(
                BookingEventType.RETURNED, bookingId, List.of(itemId), customerId, List.of("Football"), time);

        // Act
        listener.onBookingEvent(event);

        // Assert
        assertEquals(List.of(event), received);
    }
}
