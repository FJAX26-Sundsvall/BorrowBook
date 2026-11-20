package se.chasacademy.fjax26.sundsvall.event;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a BookingEvent promises the ones who listen: it always says what
 * happened, to which booking, which item and which customer, and when. The
 * name of the item is there for the reader's sake and may be missing.
 *
 * <p>BookingEventTest holds the first tests of the model; these go through
 * the rest of it, field by field.
 */
class BookingEventContractTest {

    private static final UUID BOOKING_ID = UUID.randomUUID();
    private static final UUID ITEM_ID = UUID.randomUUID();
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final Instant TIME = Instant.parse("2026-01-01T12:00:00Z");

    /** What is required of an event, one field at a time. */
    @Nested
    class TheRequiredFields {

        @Test
        void aTypeIsRequired() {
            // Arrange
            Executable act = () -> new BookingEvent(
                    null, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            NullPointerException thrown = assertThrows(NullPointerException.class, act);

            // Assert
            assertEquals("Event type cannot be null", thrown.getMessage());
        }

        @Test
        void aBookingIdIsRequired() {
            // Arrange
            Executable act = () -> new BookingEvent(
                    null, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            NullPointerException thrown = assertThrows(NullPointerException.class, act);

            // Assert
            assertEquals("Event type cannot be null", thrown.getMessage());
        }

        @Test
        void anItemIdIsRequired() {
            // Arrange
            Executable act = () -> new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    null, CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            NullPointerException thrown = assertThrows(NullPointerException.class, act);

            // Assert
            assertEquals("Item IDs cannot be null", thrown.getMessage());
        }

        @Test
        void aCustomerIdIsRequired() {
            // Arrange
            Executable act = () -> new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    List.of(ITEM_ID), null,
                    List.of("Football"), TIME);
            // Act
            NullPointerException thrown = assertThrows(NullPointerException.class, act);

            // Assert
            assertEquals("Customer id cannot be null", thrown.getMessage());
        }

        @Test
        void aTimeIsRequired() {
            // Arrange
            Executable act = () -> new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), null);
            // Act
            NullPointerException thrown = assertThrows(NullPointerException.class, act);

            // Assert
            assertEquals("loggedAtTime cannot be null", thrown.getMessage());
        }

        @Test
        void theNameOfTheItemMayBeMissing() {
            // Arrange
            BookingEventType type = BookingEventType.CREATED;

            // Act
            BookingEvent event = new BookingEvent(
                    type, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of(), TIME);

            // Assert
            assertTrue(event.itemNames().isEmpty());
        }
    }

    @Nested
    class TheData {

        @Test
        void theNameOfTheItemIsKeptAsGiven() {
            // Arrange
            String name = "Gibson Guitar";

            // Act
            BookingEvent event = new BookingEvent(
                    BookingEventType.OVERDUE, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of(name), TIME);

            // Assert
            assertEquals(List.of("Gibson Guitar"), event.itemNames());
        }

        @Test
        void theThreeIdsAreKeptApart() {
            // Arrange
            BookingEventType type = BookingEventType.RETURNED;

            // Act
            BookingEvent event = new BookingEvent(
                    type, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Assert
            // Three UUIDs in a row are easy to put in the wrong order.
            assertEquals(BOOKING_ID, event.bookingId());
            assertEquals(List.of(ITEM_ID), event.itemIds());
            assertEquals(CUSTOMER_ID, event.customerId());
        }

        @Test
        void twoEventsWithTheSameDataAreEqual() {
            // Arrange
            BookingEvent first = new BookingEvent(
                    BookingEventType.CANCELLED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            BookingEvent second = new BookingEvent(
                    BookingEventType.CANCELLED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Assert
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        void theTypeTellsTwoEventsOfTheSameBookingApart() {
            // Arrange
            BookingEvent created = new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            BookingEvent returned = new BookingEvent(
                    BookingEventType.RETURNED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Assert
            assertNotEquals(created, returned);
        }

        @Test
        void theTimeTellsTwoEventsOfTheSameKindApart() {
            // Arrange
            BookingEvent first = new BookingEvent(
                    BookingEventType.OVERDUE, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            BookingEvent second = new BookingEvent(
                    BookingEventType.OVERDUE, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME.plusSeconds(1));

            // Assert
            assertNotEquals(first, second);
        }
    }

    @Nested
    class TheTypes {

        @Test
        void thereAreFourOfThem() {
            // Arrange
            int expected = 4;

            // Act
            int count = BookingEventType.values().length;

            // Assert
            assertEquals(expected, count);
        }

        @Test
        void theyAreFoundByTheNamesOfTheTask() {
            // Arrange
            List<String> names = List.of("CREATED", "RETURNED", "CANCELED", "OVERDUE");

            // Act
            List<BookingEventType> found = new ArrayList<>();
            for (String name : names) {
                found.add(BookingEventType.valueOf(name));
            }

            // Assert
            assertEquals(List.of(
                    BookingEventType.CREATED,
                    BookingEventType.RETURNED,
                    BookingEventType.CANCELED,
                    BookingEventType.OVERDUE), found);
        }

        @Test
        void canceledIsSpelledLikeBookingStatus() {
            // Arrange
            // BookingStatus.CANCELED and ActivityType.BOOKING_CANCELED use one L;
            // the event type follows the same spelling so logs and filters line up.
            String oneL = "CANCELED";

            // Act
            BookingEventType found = BookingEventType.valueOf(oneL);

            // Assert
            assertEquals(BookingEventType.CANCELED, found);
            assertEquals(BookingStatus.CANCELED.name(), found.name());
        }
    }

    @Nested
    class TheListenerInterface {

        @Test
        void itIsMarkedAsAFunctionalInterface() {
            // Arrange
            Class<BookingEventListener> type = BookingEventListener.class;

            // Act
            boolean marked = type.isAnnotationPresent(FunctionalInterface.class);

            // Assert
            assertTrue(marked);
        }

        @Test
        void itHasOneMethodToImplement() {
            // Arrange
            Class<BookingEventListener> type = BookingEventListener.class;

            // Act
            int methods = type.getDeclaredMethods().length;

            // Assert
            assertEquals(1, methods);
            assertEquals("onBookingEvent", type.getDeclaredMethods()[0].getName());
        }

        @Test
        void aListenerIsAnEventListener() {
            // Arrange
            BookingEventListener listener = event -> { };

            // Act
            Object asObject = listener;

            // Assert
            assertInstanceOf(EventListener.class, asObject);
        }

        @Test
        void aMethodReferenceCanBeAListener() {
            // Arrange
            List<BookingEvent> received = new ArrayList<>();
            BookingEventListener listener = received::add;
            BookingEvent event = new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);

            // Act
            listener.onBookingEvent(event);

            // Assert
            assertEquals(List.of(event), received);
        }

        @Test
        void aListenerCanChooseWhichTypesItCaresAbout() {
            // Arrange
            List<BookingEvent> overdueOnly = new ArrayList<>();
            BookingEventListener listener = event -> {
                if (event.type() == BookingEventType.OVERDUE) {
                    overdueOnly.add(event);
                }
            };
            BookingEvent created = new BookingEvent(
                    BookingEventType.CREATED, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);
            BookingEvent overdue = new BookingEvent(
                    BookingEventType.OVERDUE, BOOKING_ID,
                    List.of(ITEM_ID), CUSTOMER_ID,
                    List.of("Football"), TIME);
            listener.onBookingEvent(created);

            // Act
            listener.onBookingEvent(overdue);

            // Assert
            assertEquals(List.of(overdue), overdueOnly);
        }
    }
}
