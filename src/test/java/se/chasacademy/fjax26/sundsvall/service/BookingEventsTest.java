package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventListener;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.NotEnoughPrivileges;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The booking events of BookingService: who hears them, what they say and
 * when they are sent. A listener is told that a booking was created,
 * cancelled, returned or has gone past its due date, and gets enough in the
 * event to find the booking again: the booking, the item, the customer, the
 * item's name and the moment it happened.
 *
 * <p>The moment comes from the injected clock as an Instant (UTC). The due
 * date of a booking is a LocalDateTime the user chose, so it is compared with
 * the same moment read in the computer's own time zone.
 *
 * <p>The clock in these tests stands still at NOW until a test moves it, so
 * every timestamp can be compared exactly.
 */
class BookingEventsTest {

    private static final Instant NOW = Instant.parse("2026-03-10T12:00:00Z");

    /** A clock that shows the time a test gives it. */
    private static final class TestClock extends Clock {
        private Instant instant;

        TestClock(Instant instant) {
            this.instant = instant;
        }

        void set(Instant newInstant) {
            instant = newInstant;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private TestClock clock;
    private BookingRepository bookingRepository;
    private EquipmentService equipmentService;
    private BookingService bookingService;
    private List<BookingEvent> receivedEvents;

    @BeforeEach
    void setup() {
        clock = new TestClock(NOW);
        bookingRepository = new InMemoryBookingRepository();
        equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                new CategoryService(new InMemoryCategoryRepository()));
        ActivityService activityService = new ActivityService(new InMemoryActivityRepository());
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, clock);
        receivedEvents = new ArrayList<>();
    }

    private Equipment createEquipment(String name) {
        return equipmentService.createEquipment(name, "Test item", "SPORT", null, null, null);
    }

    private User createUser(UserRole role) {
        return new User(UUID.randomUUID(), "Ahmet", "ahmet@example.com", role);
    }

    /** NOW as the service reads it when it looks at a due date. */
    private LocalDateTime localNow() {
        return LocalDateTime.ofInstant(NOW, ZoneId.systemDefault());
    }

    /** A booking that is not due for another three days. */
    private Booking createBooking(Equipment equipment, User user) {
        return bookingService.createBooking(
                equipment, user, localNow().minusDays(1), localNow().plusDays(3));
    }

    /** A booking of a new item by a new member, due at the given time. */
    private Booking createBookingDue(LocalDateTime dueDate) {
        return bookingService.createBooking(
                createEquipment("Football"),
                createUser(UserRole.MEMBER),
                dueDate.minusDays(7),
                dueDate);
    }

    private BookingStatus statusOf(Booking booking) {
        return bookingRepository.findById(booking.id()).orElseThrow().status();
    }

    /**
     * Listeners are added and removed while the program runs, and the service
     * knows nothing about them beyond the interface.
     */
    @Nested
    class TheListeners {

        @Test
        void everyListenerGetsTheSameEvent() {
            // Arrange
            List<BookingEvent> otherEvents = new ArrayList<>();
            bookingService.addListener(event -> receivedEvents.add(event));
            bookingService.addListener(event -> otherEvents.add(event));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(1, otherEvents.size());
            assertSame(receivedEvents.getFirst(), otherEvents.getFirst());
        }

        @Test
        void listenersAreCalledInTheOrderTheyWereAdded() {
            // Arrange
            List<String> calls = new ArrayList<>();
            bookingService.addListener(event -> calls.add("first"));
            bookingService.addListener(event -> calls.add("second"));
            bookingService.addListener(event -> calls.add("third"));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of("first", "second", "third"), calls);
        }

        @Test
        void aRemovedListenerHearsNothingMore() {
            // Arrange
            BookingEventListener listener = event -> receivedEvents.add(event);
            bookingService.addListener(listener);
            bookingService.removeListener(listener);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void removingOneListenerLeavesTheOthers() {
            // Arrange
            List<BookingEvent> removedEvents = new ArrayList<>();
            BookingEventListener removed = event -> removedEvents.add(event);
            bookingService.addListener(removed);
            bookingService.addListener(event -> receivedEvents.add(event));
            bookingService.removeListener(removed);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(removedEvents.isEmpty());
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void removingAListenerThatWasNeverAddedLeavesTheOthers() {
            // Arrange
            BookingEventListener stranger = event -> { };
            bookingService.addListener(event -> receivedEvents.add(event));
            bookingService.removeListener(stranger);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void aNullListenerIsNotAdded() {
            // Arrange
            bookingService.addListener(null);
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            // A null in the list would throw here, when the events are sent.
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertNotNull(booking);
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void removingNullLeavesTheListeners() {
            // Arrange
            bookingService.addListener(event -> receivedEvents.add(event));
            bookingService.removeListener(null);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void aListenerCanRemoveItselfWhileItIsCalled() {
            // Arrange
            List<String> calls = new ArrayList<>();
            BookingEventListener once = new BookingEventListener() {
                @Override
                public void onBookingEvent(BookingEvent event) {
                    calls.add("once");
                    bookingService.removeListener(this);
                }
            };
            bookingService.addListener(once);
            bookingService.addListener(event -> calls.add("second"));
            bookingService.addListener(event -> calls.add("third"));
            Equipment football = createEquipment("Football");
            Equipment guitar = createEquipment("Guitar");
            User user = createUser(UserRole.MEMBER);
            createBooking(football, user);

            // Act
            createBooking(guitar, user);

            // Assert
            // The one that removed itself heard the first event only; the
            // others heard both, and the first event was not cut short.
            assertEquals(List.of("once", "second", "third", "second", "third"), calls);
        }

        @Test
        void withoutListenersABookingIsStillCreated() {
            // Arrange
            Equipment football = createEquipment("Football");
            User user = createUser(UserRole.MEMBER);

            // Act
            Booking booking = createBooking(football, user);

            // Assert
            assertEquals(BookingStatus.PENDING, statusOf(booking));
        }
    }

    @Nested
    class WhenABookingIsCreated {

        @Test
        void oneCreatedEventIsSent() {
            // Arrange
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(BookingEventType.CREATED, receivedEvents.getFirst().type());
        }

        @Test
        void theEventIdentifiesTheBookingTheItemAndTheCustomer() {
            // Arrange
            Equipment football = createEquipment("Football");
            User user = createUser(UserRole.MEMBER);
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Booking booking = createBooking(football, user);

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(football.getId(), event.itemId());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Equipment guitar = createEquipment("Gibson Guitar");
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            createBooking(guitar, createUser(UserRole.MEMBER));

            // Assert
            assertEquals("Gibson Guitar", receivedEvents.getFirst().itemName());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheClock() {
            // Arrange
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(NOW, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void aLaterBookingIsStampedWithTheLaterMoment() {
            // Arrange
            Instant later = NOW.plusSeconds(90);
            User user = createUser(UserRole.MEMBER);
            createBooking(createEquipment("Football"), user);
            bookingService.addListener(event -> receivedEvents.add(event));
            clock.set(later);

            // Act
            createBooking(createEquipment("Guitar"), user);

            // Assert
            assertEquals(later, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theItemIsAlreadyBookedWhenTheListenerHearsOfIt() {
            // Arrange
            Equipment football = createEquipment("Football");
            List<Boolean> availableWhenHeard = new ArrayList<>();
            bookingService.addListener(event -> availableWhenHeard.add(
                    equipmentService.getEquipmentById(event.itemId()).isAvailable()));

            // Act
            createBooking(football, createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of(false), availableWhenHeard);
        }

        @Test
        void theBookingIsAlreadySavedWhenTheListenerHearsOfIt() {
            // Arrange
            List<Boolean> savedWhenHeard = new ArrayList<>();
            bookingService.addListener(event -> savedWhenHeard.add(
                    bookingRepository.existsById(event.bookingId())));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of(true), savedWhenHeard);
        }

        @Test
        void nothingIsSentWhenTheItemIsNotAvailable() {
            // Arrange
            Equipment football = createEquipment("Football");
            createBooking(football, createUser(UserRole.MEMBER));
            User other = createUser(UserRole.MEMBER);
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> createBooking(football, other);

            // Assert
            assertThrows(IllegalStateException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void nothingIsSentWhenTheCustomerHasTooManyBookings() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            createBooking(createEquipment("Football"), member);
            createBooking(createEquipment("Guitar"), member);
            createBooking(createEquipment("Drums"), member);
            Equipment fourth = createEquipment("Tent");
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> createBooking(fourth, member);

            // Assert
            assertThrows(IllegalStateException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }
    }

    @Nested
    class WhenABookingIsCancelled {

        @Test
        void oneCancelledEventIsSent() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(booking.id());

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(BookingEventType.CANCELLED, receivedEvents.getFirst().type());
        }

        @Test
        void theEventIdentifiesTheBookingTheItemAndTheCustomer() {
            // Arrange
            Equipment football = createEquipment("Football");
            User user = createUser(UserRole.MEMBER);
            Booking booking = createBooking(football, user);
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(booking.id());

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(football.getId(), event.itemId());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Booking booking = createBooking(createEquipment("Gibson Guitar"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(booking.id());

            // Assert
            assertEquals("Gibson Guitar", receivedEvents.getFirst().itemName());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheCancellation() {
            // Arrange
            Instant later = NOW.plusSeconds(3600);
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));
            clock.set(later);

            // Act
            bookingService.cancelBooking(booking.id());

            // Assert
            assertEquals(later, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theItemIsAvailableAgainWhenTheListenerHearsOfIt() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            List<Boolean> availableWhenHeard = new ArrayList<>();
            bookingService.addListener(event -> availableWhenHeard.add(
                    equipmentService.getEquipmentById(event.itemId()).isAvailable()));

            // Act
            bookingService.cancelBooking(booking.id());

            // Assert
            assertEquals(List.of(true), availableWhenHeard);
        }

        @Test
        void nothingIsSentForABookingThatDoesNotExist() {
            // Arrange
            UUID unknown = UUID.randomUUID();
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.cancelBooking(unknown);

            // Assert
            assertThrows(IllegalArgumentException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void nothingIsSentForABookingThatIsAlreadyReturned() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.returnBooking(booking.id());
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.cancelBooking(booking.id());

            // Assert
            assertThrows(IllegalStateException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }
    }

    @Nested
    class WhenABookingIsReturned {

        @Test
        void oneReturnedEventIsSent() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(BookingEventType.RETURNED, receivedEvents.getFirst().type());
        }

        @Test
        void theEventIdentifiesTheBookingTheItemAndTheCustomer() {
            // Arrange
            Equipment football = createEquipment("Football");
            User user = createUser(UserRole.MEMBER);
            Booking booking = createBooking(football, user);
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(football.getId(), event.itemId());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Booking booking = createBooking(createEquipment("Gibson Guitar"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            assertEquals("Gibson Guitar", receivedEvents.getFirst().itemName());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheReturn() {
            // Arrange
            Instant later = NOW.plusSeconds(7200);
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));
            clock.set(later);

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            assertEquals(later, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theItemIsAvailableAgainWhenTheListenerHearsOfIt() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            List<Boolean> availableWhenHeard = new ArrayList<>();
            bookingService.addListener(event -> availableWhenHeard.add(
                    equipmentService.getEquipmentById(event.itemId()).isAvailable()));

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            assertEquals(List.of(true), availableWhenHeard);
        }

        @Test
        void nothingIsSentForABookingThatDoesNotExist() {
            // Arrange
            UUID unknown = UUID.randomUUID();
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.returnBooking(unknown);

            // Assert
            assertThrows(IllegalArgumentException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }
    }

    /**
     * Nothing happens by itself when a due date passes, so someone asks:
     * checkOverdueBookings finds the active bookings whose due date is before
     * now, reports each of them once and sends an OVERDUE event for it.
     */
    @Nested
    class WhenABookingIsOverdue {

        @Test
        void aBookingPastItsDueDateIsReported() {
            // Arrange
            Booking late = createBookingDue(localNow().minusDays(1));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(List.of(late), overdue);
        }

        @Test
        void oneOverdueEventIsSentForIt() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.checkOverdueBookings();

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(BookingEventType.OVERDUE, receivedEvents.getFirst().type());
        }

        @Test
        void theEventIdentifiesTheBookingTheItemAndTheCustomer() {
            // Arrange
            Equipment guitar = createEquipment("Gibson Guitar");
            User user = createUser(UserRole.MEMBER);
            Booking late = bookingService.createBooking(
                    guitar, user, localNow().minusDays(8), localNow().minusDays(1));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.checkOverdueBookings();

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(late.id(), event.bookingId());
            assertEquals(guitar.getId(), event.itemId());
            assertEquals(user.getId(), event.customerId());
            assertEquals("Gibson Guitar", event.itemName());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheCheck() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.checkOverdueBookings();

            // Assert
            assertEquals(NOW, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void oneSecondLateIsOverdue() {
            // Arrange
            Booking late = createBookingDue(localNow().minusSeconds(1));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(List.of(late), overdue);
        }

        @Test
        void dueExactlyNowIsNotOverdue() {
            // Arrange
            createBookingDue(localNow());
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void dueLaterIsNotOverdue() {
            // Arrange
            createBookingDue(localNow().plusSeconds(1));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void aBookingBecomesOverdueWhenTheClockPassesItsDueDate() {
            // Arrange
            Booking booking = createBookingDue(localNow().plusHours(1));
            bookingService.checkOverdueBookings();
            bookingService.addListener(event -> receivedEvents.add(event));
            Instant twoHoursLater = NOW.plusSeconds(2 * 3600);
            clock.set(twoHoursLater);

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(List.of(booking), overdue);
            assertEquals(1, receivedEvents.size());
            assertEquals(twoHoursLater, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theSameBookingIsOnlyReportedOnce() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            bookingService.addListener(event -> receivedEvents.add(event));
            bookingService.checkOverdueBookings();

            // Act
            List<Booking> secondCheck = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(secondCheck.isEmpty());
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void aNewOverdueBookingIsReportedBesideAnOldOne() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            bookingService.checkOverdueBookings();
            Booking newlyLate = createBookingDue(localNow().minusHours(1));

            // Act
            List<Booking> secondCheck = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(List.of(newlyLate), secondCheck);
        }

        @Test
        void everyOverdueBookingGetsItsOwnEvent() {
            // Arrange
            Booking first = createBookingDue(localNow().minusDays(2));
            Booking second = createBookingDue(localNow().minusDays(1));
            createBookingDue(localNow().plusDays(1));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            Set<UUID> reported = new HashSet<>();
            for (BookingEvent event : receivedEvents) {
                reported.add(event.bookingId());
            }
            assertEquals(2, overdue.size());
            assertEquals(2, receivedEvents.size());
            assertEquals(Set.of(first.id(), second.id()), reported);
        }

        @Test
        void aBorrowedBookingCanBeOverdue() {
            // Arrange
            Booking late = createBookingDue(localNow().minusDays(1));
            bookingService.setBookingStatusBorrowed(late, createUser(UserRole.ADMIN));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(1, overdue.size());
            assertEquals(late.id(), overdue.getFirst().id());
            assertEquals(BookingStatus.BORROWED, overdue.getFirst().status());
        }

        @Test
        void aReturnedBookingIsNotOverdue() {
            // Arrange
            Booking late = createBookingDue(localNow().minusDays(1));
            bookingService.returnBooking(late.id());
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void aCancelledBookingIsNotOverdue() {
            // Arrange
            Booking late = createBookingDue(localNow().minusDays(1));
            bookingService.cancelBooking(late.id());
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void withoutBookingsNothingIsReported() {
            // Arrange
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void theBookingItselfIsNotChangedByTheCheck() {
            // Arrange
            Booking late = createBookingDue(localNow().minusDays(1));

            // Act
            bookingService.checkOverdueBookings();

            // Assert
            assertEquals(BookingStatus.PENDING, statusOf(late));
        }
    }

    /**
     * Handing the item over: a leader or an admin marks the booking as
     * borrowed, a member may not.
     */
    @Nested
    class TheBorrowedStatus {

        @Test
        void aLeaderCanMarkABookingAsBorrowed() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            User leader = createUser(UserRole.LEADER);

            // Act
            bookingService.setBookingStatusBorrowed(booking, leader);

            // Assert
            assertEquals(BookingStatus.BORROWED, statusOf(booking));
        }

        @Test
        void anAdminCanMarkABookingAsBorrowed() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            User admin = createUser(UserRole.ADMIN);

            // Act
            bookingService.setBookingStatusBorrowed(booking, admin);

            // Assert
            assertEquals(BookingStatus.BORROWED, statusOf(booking));
        }

        @Test
        void aMemberCanNot() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            User member = createUser(UserRole.MEMBER);

            // Act
            Executable act = () -> bookingService.setBookingStatusBorrowed(booking, member);

            // Assert
            assertThrows(NotEnoughPrivileges.class, act);
            assertEquals(BookingStatus.PENDING, statusOf(booking));
        }

        @Test
        void theRefusalSaysWhy() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            User member = createUser(UserRole.MEMBER);
            Executable act = () -> bookingService.setBookingStatusBorrowed(booking, member);

            // Act
            NotEnoughPrivileges refusal = assertThrows(NotEnoughPrivileges.class, act);

            // Assert
            assertEquals("Member cant change equipment status to Borrowed", refusal.getMessage());
            assertInstanceOf(IllegalArgumentException.class, refusal);
        }

        @Test
        void theRestOfTheBookingIsKept() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Act
            bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));

            // Assert
            Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
            assertEquals(booking.withStatus(BookingStatus.BORROWED), saved);
        }

        @Test
        void aBorrowedBookingStillCountsAsActive() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));

            // Act
            List<Booking> active = bookingService.getAllActiveBookings();

            // Assert
            assertEquals(1, active.size());
            assertEquals(booking.id(), active.getFirst().id());
        }

        @Test
        void noEventIsSentForIt() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));

            // Assert
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void aBookingIsRequired() {
            // Arrange
            User leader = createUser(UserRole.LEADER);

            // Act
            Executable act = () -> bookingService.setBookingStatusBorrowed(null, leader);

            // Assert
            assertThrows(NullPointerException.class, act);
        }

        @Test
        void aUserIsRequired() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Act
            Executable act = () -> bookingService.setBookingStatusBorrowed(booking, null);

            // Assert
            assertThrows(NullPointerException.class, act);
            assertEquals(BookingStatus.PENDING, statusOf(booking));
        }
    }

    @Nested
    class TheClock {

        @Test
        void aServiceCanNotBeMadeWithoutAClock() {
            // Arrange
            ActivityService activityService = new ActivityService(new InMemoryActivityRepository());

            // Act
            Executable act = () -> new BookingService(bookingRepository, activityService, equipmentService, null);

            // Assert
            assertThrows(NullPointerException.class, act);
        }

        @Test
        void theClockIsReadAgainForEveryEvent() {
            // Arrange
            Instant later = NOW.plusSeconds(60);
            bookingService.addListener(event -> receivedEvents.add(event));
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            clock.set(later);

            // Act
            bookingService.returnBooking(booking.id());

            // Assert
            assertEquals(NOW, receivedEvents.get(0).loggedAtTime());
            assertEquals(later, receivedEvents.get(1).loggedAtTime());
        }
    }
}
