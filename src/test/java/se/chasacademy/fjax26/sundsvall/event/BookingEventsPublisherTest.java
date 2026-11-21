package se.chasacademy.fjax26.sundsvall.event;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingLimitExceededException;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentUnavailableException;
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
import se.chasacademy.fjax26.sundsvall.service.ActivityService;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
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

import static org.junit.jupiter.api.Assertions.*;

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
class BookingEventsPublisherTest {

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

    private BookingEventPublisher bookingEventPublisher;

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @BeforeEach
    void setup() {
        clock = new TestClock(NOW);
        bookingRepository = new InMemoryBookingRepository();
        ActivityService activityService = new ActivityService(new InMemoryActivityRepository());
        equipmentService = new EquipmentService(
                new InMemoryEquipmentRepository(),
                new CategoryService(new InMemoryCategoryRepository(), activityService),
                activityService);
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
        receivedEvents = new ArrayList<>();
    }

    private Equipment createEquipment(String name) {
        return equipmentService.createEquipment(defaultUser, name, "Test item", "SPORT", null, null, null);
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
                defaultUser, List.of(equipment), user, localNow().minusDays(1), localNow().plusDays(3));
    }

    /** A booking of a new item by a new member, due at the given time. */
    private Booking createBookingDue(LocalDateTime dueDate) {
        return bookingService.createBooking(
                defaultUser,
                List.of(createEquipment("Football")),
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
            bookingEventPublisher.addListener(receivedEvents::add);
            bookingEventPublisher.addListener(otherEvents::add);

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
            bookingEventPublisher.addListener(_ -> calls.add("first"));
            bookingEventPublisher.addListener(_ -> calls.add("second"));
            bookingEventPublisher.addListener(_ -> calls.add("third"));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of("first", "second", "third"), calls);
        }

        @Test
        void aRemovedListenerHearsNothingMore() {
            // Arrange
            BookingEventListener listener = event -> receivedEvents.add(event);
            bookingEventPublisher.addListener(listener);
            bookingEventPublisher.removeListener(listener);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void removingOneListenerLeavesTheOthers() {
            // Arrange
            List<BookingEvent> removedEvents = new ArrayList<>();
            BookingEventListener removed = removedEvents::add;
            bookingEventPublisher.addListener(removed);
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            bookingEventPublisher.removeListener(removed);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(removedEvents::isEmpty);
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void removingAListenerThatWasNeverAddedLeavesTheOthers() {
            // Arrange
            BookingEventListener stranger = _ -> { };
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            bookingEventPublisher.removeListener(stranger);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void aNullListenerIsNotAdded() {
            // Arrange
            bookingEventPublisher.addListener(null);
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            bookingEventPublisher.removeListener(null);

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
                    bookingEventPublisher.removeListener(this);
                }
            };
            bookingEventPublisher.addListener(once);
            bookingEventPublisher.addListener(_ -> calls.add("second"));
            bookingEventPublisher.addListener(_ -> calls.add("third"));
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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Booking booking = createBooking(football, user);

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(List.of(football.getId()), event.itemIds());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Equipment guitar = createEquipment("Gibson Guitar");
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            createBooking(guitar, createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of("Gibson Guitar"), receivedEvents.getFirst().itemNames());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheClock() {
            // Arrange
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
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
            bookingEventPublisher.addListener(event -> event.itemIds().forEach(itemId ->
                            availableWhenHeard.add(
                                    equipmentService.getEquipmentById(itemId).isAvailable()
                            )));

            // Act
            createBooking(football, createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of(false), availableWhenHeard);
        }

        @Test
        void theBookingIsAlreadySavedWhenTheListenerHearsOfIt() {
            // Arrange
            List<Boolean> savedWhenHeard = new ArrayList<>();
            bookingEventPublisher.addListener(event -> savedWhenHeard.add(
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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> createBooking(football, other);

            // Assert
            assertThrows(EquipmentUnavailableException.class, act);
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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> createBooking(fourth, member);

            // Assert
            assertThrows(BookingLimitExceededException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }
    }

    @Nested
    class WhenABookingIsCancelled {

        @Test
        void oneCancelledEventIsSent() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(List.of(football.getId()), event.itemIds());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Booking booking = createBooking(createEquipment("Gibson Guitar"), createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

            // Assert
            assertEquals(List.of("Gibson Guitar"), receivedEvents.getFirst().itemNames());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheCancellation() {
            // Arrange
            Instant later = NOW.plusSeconds(3600);
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            clock.set(later);

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

            // Assert
            assertEquals(later, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theItemIsAvailableAgainWhenTheListenerHearsOfIt() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            List<Boolean> availableWhenHeard = new ArrayList<>();
            bookingEventPublisher.addListener(event ->
                    event.itemIds().forEach(itemId ->
                            availableWhenHeard.add(
                                    equipmentService.getEquipmentById(itemId).isAvailable()
                            )
                    )
            );

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

            // Assert
            assertEquals(List.of(true), availableWhenHeard);
        }

        @Test
        void nothingIsSentForABookingThatDoesNotExist() {
            // Arrange
            UUID unknown = UUID.randomUUID();
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.cancelBooking(defaultUser, unknown);

            // Assert
            assertThrows(IllegalArgumentException.class, act);
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void nothingIsSentForABookingThatIsAlreadyReturned() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingService.returnBooking(defaultUser, booking.id());
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.cancelBooking(defaultUser, booking.id());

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(booking.id(), event.bookingId());
            assertEquals(List.of(football.getId()), event.itemIds());
            assertEquals(user.getId(), event.customerId());
        }

        @Test
        void theEventCarriesTheNameOfTheItem() {
            // Arrange
            Booking booking = createBooking(createEquipment("Gibson Guitar"), createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            assertEquals(List.of("Gibson Guitar"), receivedEvents.getFirst().itemNames());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheReturn() {
            // Arrange
            Instant later = NOW.plusSeconds(7200);
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            clock.set(later);

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            assertEquals(later, receivedEvents.getFirst().loggedAtTime());
        }

        @Test
        void theItemIsAvailableAgainWhenTheListenerHearsOfIt() {
            // Arrange
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            List<Boolean> availableWhenHeard = new ArrayList<>();
            bookingEventPublisher.addListener(event ->
                    event.itemIds().forEach(itemId ->
                            availableWhenHeard.add(
                                    equipmentService.getEquipmentById(itemId).isAvailable()
                            )
                    )
            );
            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            assertEquals(List.of(true), availableWhenHeard);
        }

        @Test
        void nothingIsSentForABookingThatDoesNotExist() {
            // Arrange
            UUID unknown = UUID.randomUUID();
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            Executable act = () -> bookingService.returnBooking(defaultUser, unknown);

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
                    defaultUser, List.of(guitar), user, localNow().minusDays(8), localNow().minusDays(1));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            bookingService.checkOverdueBookings();

            // Assert
            BookingEvent event = receivedEvents.getFirst();
            assertEquals(late.id(), event.bookingId());
            assertEquals(List.of(guitar.getId()), event.itemIds());
            assertEquals(user.getId(), event.customerId());
            assertEquals(List.of("Gibson Guitar"), event.itemNames());
        }

        @Test
        void theEventIsStampedWithTheMomentOfTheCheck() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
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
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingService.setBookingStatusBorrowed(defaultUser, late, createUser(UserRole.ADMIN));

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
            bookingService.returnBooking(defaultUser, late.id());
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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
            bookingService.cancelBooking(defaultUser, late.id());
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertTrue(overdue.isEmpty());
            assertTrue(receivedEvents.isEmpty());
        }

        @Test
        void withoutBookingsNothingIsReported() {
            // Arrange
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));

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

    @Nested
    class TheClock {

        @Test
        void aServiceCanNotBeMadeWithoutAClock() {
            // Arrange
            ActivityService activityService = new ActivityService(new InMemoryActivityRepository());

            // Act
            Executable act = () -> new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, null);

            // Assert
            assertThrows(NullPointerException.class, act);
        }

        @Test
        void theClockIsReadAgainForEveryEvent() {
            // Arrange
            Instant later = NOW.plusSeconds(60);
            bookingEventPublisher.addListener(event -> receivedEvents.add(event));
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));
            clock.set(later);

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            assertEquals(NOW, receivedEvents.get(0).loggedAtTime());
            assertEquals(later, receivedEvents.get(1).loggedAtTime());
        }
    }

    /**
     * A listener is someone else's code. When it throws, the booking has
     * already been saved and the other listeners still want to hear of it,
     * so the publisher reports the failure on System.err and carries on.
     *
     * <p>System.err is swapped for a buffer around every test here, both to
     * read what was reported and to keep the stack traces out of the test
     * output.
     */
    @Nested
    class WhenAListenerFails {

        private final ByteArrayOutputStream stderr = new ByteArrayOutputStream();
        private PrintStream originalErr;

        @BeforeEach
        void captureStderr() {
            originalErr = System.err;
            System.setErr(new PrintStream(stderr, true));
        }

        @AfterEach
        void restoreStderr() {
            System.setErr(originalErr);
        }

        /** Everything written to System.err so far in this test. */
        private String logged() {
            return stderr.toString();
        }

        private BookingEventListener failingWith(RuntimeException exception) {
            return _ -> { throw exception; };
        }

        private BookingEventListener failing() {
            return failingWith(new IllegalStateException("boom"));
        }

        // A failing listener does not stop other listeners

        @Test
        void aFailingListenerDoesNotStopTheOthers() {
            // Arrange
            List<String> calls = new ArrayList<>();
            bookingEventPublisher.addListener(_ -> calls.add("first"));
            bookingEventPublisher.addListener(failing());
            bookingEventPublisher.addListener(_ -> calls.add("third"));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(List.of("first", "third"), calls);
        }

        @Test
        void theListenersAfterTheFailingOneGetTheSameEvent() {
            // Arrange
            List<BookingEvent> otherEvents = new ArrayList<>();
            bookingEventPublisher.addListener(receivedEvents::add);
            bookingEventPublisher.addListener(failing());
            bookingEventPublisher.addListener(otherEvents::add);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
            assertEquals(1, otherEvents.size());
            assertSame(receivedEvents.getFirst(), otherEvents.getFirst());
        }

        @Test
        void everyFailingListenerIsSkippedNotJustTheFirst() {
            // Arrange
            bookingEventPublisher.addListener(failingWith(new IllegalStateException("boom-1")));
            bookingEventPublisher.addListener(failingWith(new IllegalArgumentException("boom-2")));
            bookingEventPublisher.addListener(receivedEvents::add);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertEquals(1, receivedEvents.size());
        }

        @Test
        void aListenerThatFailedStillHearsTheNextEvent() {
            // Arrange
            List<BookingEvent> heard = new ArrayList<>();
            BookingEventListener flaky = new BookingEventListener() {
                private boolean firstCall = true;

                @Override
                public void onBookingEvent(BookingEvent event) {
                    if (firstCall) {
                        firstCall = false;
                        throw new IllegalStateException("boom");
                    }
                    heard.add(event);
                }
            };
            bookingEventPublisher.addListener(flaky);
            Equipment football = createEquipment("Football");
            Equipment guitar = createEquipment("Guitar");
            User user = createUser(UserRole.MEMBER);
            createBooking(football, user);

            // Act
            createBooking(guitar, user);

            // Assert
            // It threw on the first event and was not removed for it.
            assertEquals(1, heard.size());
            assertEquals(guitar.getId(), heard.getFirst().itemIds().getFirst());
        }

        // Booking operations are not interrupted

        @Test
        void aFailingListenerDoesNotInterruptCreatingABooking() {
            // Arrange
            Equipment football = createEquipment("Football");
            bookingEventPublisher.addListener(failing());

            // Act
            Booking booking = createBooking(football, createUser(UserRole.MEMBER));

            // Assert
            assertEquals(BookingStatus.PENDING, statusOf(booking));
            assertFalse(equipmentService.getEquipmentById(football.getId()).isAvailable());
        }

        @Test
        void aFailingListenerDoesNotInterruptCancellingABooking() {
            // Arrange
            Equipment football = createEquipment("Football");
            Booking booking = createBooking(football, createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(failing());

            // Act
            bookingService.cancelBooking(defaultUser, booking.id());

            // Assert
            assertEquals(BookingStatus.CANCELED, statusOf(booking));
            assertTrue(equipmentService.getEquipmentById(football.getId()).isAvailable());
        }

        @Test
        void aFailingListenerDoesNotInterruptReturningABooking() {
            // Arrange
            Equipment football = createEquipment("Football");
            Booking booking = createBooking(football, createUser(UserRole.MEMBER));
            bookingEventPublisher.addListener(failing());

            // Act
            bookingService.returnBooking(defaultUser, booking.id());

            // Assert
            assertEquals(BookingStatus.RETURNED, statusOf(booking));
            assertTrue(equipmentService.getEquipmentById(football.getId()).isAvailable());
        }

        @Test
        void aFailingListenerDoesNotStopTheRemainingOverdueEvents() {
            // Arrange
            createBookingDue(localNow().minusDays(1));
            createBookingDue(localNow().minusDays(2));
            bookingEventPublisher.addListener(failing());
            bookingEventPublisher.addListener(receivedEvents::add);

            // Act
            List<Booking> overdue = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(2, overdue.size());
            assertEquals(2, receivedEvents.size());
            assertTrue(receivedEvents.stream().allMatch(event -> event.type() == BookingEventType.OVERDUE));
        }

        @Test
        void notifyListenersReturnsNormallyWhenAListenerFails() {
            // Arrange
            BookingEventPublisher publisher = new BookingEventPublisher();
            publisher.addListener(failing());
            BookingEvent event = new BookingEvent(
                    BookingEventType.CREATED, UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(), List.of("Football"), NOW);

            // Act
            Executable act = () -> publisher.notifyListeners(event);

            // Assert
            assertDoesNotThrow(act);
        }

        // Listener failures are logged

        @Test
        void theFailureIsLoggedWithTypeAndMessage() {
            // Arrange
            bookingEventPublisher.addListener(failingWith(new IllegalStateException("boom")));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().contains("java.lang.IllegalStateException: boom"), logged());
        }

        @Test
        void theLogSaysWhichEventFailed() {
            // Arrange
            bookingEventPublisher.addListener(failing());

            // Act
            Booking booking = createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().contains("CREATED"), logged());
            assertTrue(logged().contains(booking.id().toString()), logged());
        }

        @Test
        void theStackTraceIsLogged() {
            // Arrange
            bookingEventPublisher.addListener(failing());

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().contains("\tat "), logged());
        }

        @Test
        void anExceptionWithoutAMessageIsStillLogged() {
            // Arrange
            bookingEventPublisher.addListener(failingWith(new NullPointerException()));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().contains("java.lang.NullPointerException"), logged());
            assertFalse(logged().contains(": null"), logged());
        }

        @Test
        void eachFailingListenerIsLoggedOnce() {
            // Arrange
            bookingEventPublisher.addListener(failingWith(new IllegalStateException("boom-1")));
            bookingEventPublisher.addListener(failingWith(new IllegalStateException("boom-2")));

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().contains("boom-1"), logged());
            assertTrue(logged().contains("boom-2"), logged());
        }

        @Test
        void nothingIsLoggedWhenNoListenerFails() {
            // Arrange
            bookingEventPublisher.addListener(receivedEvents::add);

            // Act
            createBooking(createEquipment("Football"), createUser(UserRole.MEMBER));

            // Assert
            assertTrue(logged().isEmpty(), logged());
        }

        // Only RuntimeExceptions are caught

        @Test
        void anErrorIsNotSwallowed() {
            // Arrange
            bookingEventPublisher.addListener(_ -> { throw new AssertionError("fatal"); });
            Equipment football = createEquipment("Football");
            User user = createUser(UserRole.MEMBER);

            // Act
            Executable act = () -> createBooking(football, user);

            // Assert
            assertThrows(AssertionError.class, act);
        }
    }
}
