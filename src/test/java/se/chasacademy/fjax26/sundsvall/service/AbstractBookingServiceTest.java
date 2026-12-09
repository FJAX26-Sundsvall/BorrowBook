package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

abstract class AbstractBookingServiceTest {

    protected Clock clock;
    protected BookingRepository bookingRepository;
    protected EquipmentRepository equipmentRepository;
    protected EquipmentService equipmentService;
    protected BookingService bookingService;
    protected CategoryService categoryService;
    protected ActivityService activityService;
    protected BookingEventPublisher bookingEventPublisher;

    protected final User adminUser = new User(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            "AdminUser",
            "admin@demo.demo",
            UserRole.ADMIN
    );

    protected abstract BookingRepository createBookingRepository();
    protected abstract EquipmentRepository createEquipmentRepository();

    @BeforeEach
    void setup() {
        clock = Clock.systemUTC();
        equipmentRepository = createEquipmentRepository();
        bookingRepository = createBookingRepository();
        activityService = new ActivityService(new InMemoryActivityRepository());
        categoryService = new CategoryService(new InMemoryCategoryRepository(), activityService);
        equipmentService = new EquipmentService(equipmentRepository, categoryService, activityService);
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
    }

    // --- Hjälpmetoder ---

    private Equipment createEquipment() {
        return equipmentService.createEquipment(
                adminUser, "Football", "A regular football", "SPORT", null, null, null,
                LocalDate.of(1970, 1, 1), 12);
    }

    private User createUser(UserRole role) {
        return new User(UUID.randomUUID(), "TestUser", "user@example.com", role);
    }

    private LocalDateTime defaultStart() {
        return LocalDateTime.of(2026, 10, 20, 10, 0);
    }

    private LocalDateTime defaultEnd() {
        return LocalDateTime.of(2026, 10, 22, 10, 0);
    }

    private Booking createStandardBooking(User customer) {
        return bookingService.createBooking(
                adminUser, List.of(createEquipment()), customer, defaultStart(), defaultEnd()
        );
    }

    // =========================================================================
    // 1. SKAPA BOKNING (createBooking)
    // =========================================================================
    @Nested
    class CreateBookingTests {

        @Test
        void shouldCreatePendingBookingKeepItemsAvailableAndPublishEvent() {
            // Arrange
            Equipment item1 = createEquipment();
            Equipment item2 = createEquipment();
            User customer = createUser(UserRole.MEMBER);
            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act
            Booking booking = bookingService.createBooking(
                    adminUser, List.of(item1, item2), customer, defaultStart(), defaultEnd()
            );

            // Assert
            assertNotNull(booking.id());
            assertEquals(BookingStatus.PENDING, booking.status());
            assertEquals(List.of(item1.getId(), item2.getId()), booking.itemIds());
            assertEquals(customer.getId(), booking.customerId());
            assertTrue(equipmentService.getEquipmentById(item1.getId()).isAvailable());
            assertTrue(equipmentService.getEquipmentById(item2.getId()).isAvailable());
            assertEquals(1, events.size());
            assertEquals(BookingEventType.CREATED, events.getFirst().type());
        }

        @ParameterizedTest
        @CsvSource({
                "MEMBER, 3",
                "LEADER, 5",
                "ADMIN, 10"
        })
        void shouldEnforceMaxActiveBookingsPerRole(UserRole role, int maxAllowed) {
            // Arrange
            User customer = createUser(role);

            // Act
            for (int i = 0; i < maxAllowed; i++) {
                createStandardBooking(customer);
            }

            // Assert
            assertEquals(maxAllowed, bookingRepository.countActiveBookingsByCustomerId(customer.getId()));
            assertThrows(BookingLimitExceededException.class, () -> createStandardBooking(customer));
            assertEquals(maxAllowed, bookingRepository.countActiveBookingsByCustomerId(customer.getId()));
        }

        @Test
        void shouldAllowNewBookingAfterPreviousIsReturnedOrCanceled() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking first = createStandardBooking(member);
            Booking second = createStandardBooking(member);
            createStandardBooking(member); // Nu på gränsen (3 st)

            // Act
            bookingService.cancelBooking(adminUser, first.id());
            bookingService.returnBooking(adminUser, second.id());

            // Assert
            assertDoesNotThrow(() -> createStandardBooking(member));
            assertDoesNotThrow(() -> createStandardBooking(member));
        }

        @Test
        void shouldThrowWhenEquipmentIsUnderMaintenanceAndNotPublishEvent() {
            // Arrange
            Equipment equipment = createEquipment();
            Equipment updatedEquipment = equipmentService.markUnderMaintenance(adminUser, equipment.getId());
            User customer = createUser(UserRole.MEMBER);
            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act & Assert
            assertThrows(EquipmentUnavailableException.class, () ->
                    bookingService.createBooking(adminUser, List.of(updatedEquipment), customer, defaultStart(), defaultEnd())
            );
            assertTrue(bookingService.getAll().isEmpty());
            assertTrue(events.isEmpty());
        }

        @Test
        void shouldCheckEquipmentAvailabilityBeforeUserBookingLimit() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            for (int i = 0; i < 3; i++) {
                createStandardBooking(member);
            }
            Equipment equipment = createEquipment();
            Equipment unavailable = equipmentService.markUnderMaintenance(adminUser, equipment.getId());

            // Act & Assert
            assertThrows(EquipmentUnavailableException.class, () ->
                    bookingService.createBooking(adminUser, List.of(unavailable), member, defaultStart(), defaultEnd())
            );
        }

        @Test
        void shouldThrowWhenEquipmentHasOverlappingBookingAndNotPublishEvent() {
            // Arrange
            Equipment equipment = createEquipment();
            User customer1 = createUser(UserRole.MEMBER);
            User customer2 = createUser(UserRole.MEMBER);

            // Creates a first booking, blocking the period
            bookingService.createBooking(adminUser, List.of(equipment), customer1, defaultStart(), defaultEnd());

            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act & Assert
            assertThrows(BookingConflictException.class, () ->
                    bookingService.createBooking(adminUser, List.of(equipment), customer2, defaultStart(), defaultEnd())
            );
            assertEquals(1, bookingService.getAll().size());
            assertTrue(events.isEmpty());
        }

        @Test
        void shouldThrowUnauthorizedAccessExceptionWhenPerformedByMember() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            List<Equipment> items = List.of(createEquipment());

            // Act & Assert
            assertThrows(UnauthorizedAccessException.class, () ->
                    bookingService.createBooking(member, items, member, defaultStart(), defaultEnd())
            );
        }

        @Test
        void shouldThrowNullPointerExceptionOnNullArguments() {
            // Arrange
            User customer = createUser(UserRole.MEMBER);
            List<Equipment> items = List.of(createEquipment());

            // Act & Assert
            assertThrows(NullPointerException.class, () ->
                    bookingService.createBooking(null, items, customer, defaultStart(), defaultEnd()));
            assertThrows(NullPointerException.class, () ->
                    bookingService.createBooking(adminUser, null, customer, defaultStart(), defaultEnd()));
            assertThrows(NullPointerException.class, () ->
                    bookingService.createBooking(adminUser, items, null, defaultStart(), defaultEnd()));
        }

        @Test
        void shouldAllowBookingSameEquipmentOnSeparateNonOverlappingDates() {
            // Arrange
            Equipment equipment = createEquipment();
            User customer1 = createUser(UserRole.MEMBER);
            User customer2 = createUser(UserRole.MEMBER);

            LocalDateTime start2030 = LocalDateTime.of(2030, 5, 1, 10, 0);
            LocalDateTime end2030 = LocalDateTime.of(2030, 5, 5, 10, 0);
            LocalDateTime start2026 = LocalDateTime.of(2026, 5, 1, 10, 0);
            LocalDateTime end2026 = LocalDateTime.of(2026, 5, 5, 10, 0);

            // Act
            Booking futureBooking = bookingService.createBooking(adminUser, List.of(equipment), customer1, start2030, end2030);
            Booking nowIshBooking = bookingService.createBooking(adminUser, List.of(equipment), customer2, start2026, end2026);

            // Assert
            assertNotNull(futureBooking.id());
            assertNotNull(nowIshBooking.id());
            assertEquals(2, bookingService.getAll().size());
        }

        @Test
        void shouldRejectEdgeToEdgeBookingDates() {
            // Arrange
            Equipment equipment = createEquipment();
            User customer1 = createUser(UserRole.MEMBER);
            User customer2 = createUser(UserRole.MEMBER);

            LocalDateTime firstStart = LocalDateTime.of(2026, 6, 1, 10, 0);
            LocalDateTime boundary = LocalDateTime.of(2026, 6, 1, 14, 0);
            LocalDateTime secondEnd = LocalDateTime.of(2026, 6, 1, 18, 0);

            bookingService.createBooking(adminUser, List.of(equipment), customer1, firstStart, boundary);

            // Act & Assert (secondStart == firstEnd)
            assertThrows(BookingConflictException.class, () ->
                    bookingService.createBooking(adminUser, List.of(equipment), customer2, boundary, secondEnd)
            );
            assertEquals(1, bookingService.getAll().size());
        }

        @Test
        void shouldAllowBookingDatesAfterPreviousBookingIsCanceledOrReturned() {
            // Arrange
            Equipment equipment = createEquipment();
            User customer1 = createUser(UserRole.MEMBER);
            User customer2 = createUser(UserRole.MEMBER);
            User customer3 = createUser(UserRole.MEMBER);

            Booking first = bookingService.createBooking(adminUser, List.of(equipment), customer1, defaultStart(), defaultEnd());
            bookingService.cancelBooking(adminUser, first.id());

            // Act 1: Boka om samma datum efter avbokning
            Booking second = bookingService.createBooking(adminUser, List.of(equipment), customer2, defaultStart(), defaultEnd());
            bookingService.returnBooking(adminUser, second.id());

            // Act 2: Boka om samma datum efter återlämning
            Booking third = bookingService.createBooking(adminUser, List.of(equipment), customer3, defaultStart(), defaultEnd());

            // Assert
            assertEquals(BookingStatus.PENDING, third.status());
            assertEquals(3, bookingService.getAll().size());
        }
    }

    // =========================================================================
    // 2. STATUSÄNDRINGAR (borrow, cancel, return)
    // =========================================================================
    @Nested
    class BookingLifecycleTests {

        @Test
        void setBookingStatusBorrowedShouldWorkForLeaderAndAdmin() {
            // Arrange
            User leader = createUser(UserRole.LEADER);
            User customer = createUser(UserRole.MEMBER);
            Booking b1 = createStandardBooking(customer);
            Booking b2 = createStandardBooking(customer);

            // Act
            bookingService.setBookingStatusBorrowed(leader, b1, customer);
            bookingService.setBookingStatusBorrowed(adminUser, b2, customer);

            // Assert
            assertEquals(BookingStatus.BORROWED, bookingRepository.findById(b1.id()).orElseThrow().status());
            assertEquals(BookingStatus.BORROWED, bookingRepository.findById(b2.id()).orElseThrow().status());
        }

        @Test
        void setBookingStatusBorrowedShouldFailForMemberOrInvalidState() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking booking = createStandardBooking(member);
            Booking unknown = new Booking(UUID.randomUUID(), List.of(UUID.randomUUID()), member.getId(), defaultStart(), defaultEnd());

            // Act
            bookingService.cancelBooking(adminUser, booking.id());

            // Assert
            assertThrows(UnauthorizedAccessException.class, () ->
                    bookingService.setBookingStatusBorrowed(member, booking, member));
            assertThrows(BookingNotFoundException.class, () ->
                    bookingService.setBookingStatusBorrowed(adminUser, unknown, member));
            assertThrows(InvalidBookingStateException.class, () ->
                    bookingService.setBookingStatusBorrowed(adminUser, booking, member));
        }

        @Test
        void cancelBookingShouldReleaseEquipmentUpdateStatusAndPublishEvent() {
            // Arrange
            Equipment item = createEquipment();
            Booking booking = bookingService.createBooking(
                    adminUser, List.of(item), createUser(UserRole.MEMBER), defaultStart(), defaultEnd()
            );
            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act
            Booking canceled = bookingService.cancelBooking(adminUser, booking.id());

            // Assert
            assertEquals(BookingStatus.CANCELED, canceled.status());
            assertTrue(equipmentService.getEquipmentById(item.getId()).isAvailable());
            assertEquals(1, events.size());
            assertEquals(BookingEventType.CANCELED, events.getFirst().type());
        }

        @Test
        void cancelBookingShouldFailWhenBorrowedReturnedMissingOrUnauthorized() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking borrowed = createStandardBooking(member);
            bookingService.setBookingStatusBorrowed(adminUser, borrowed, member);

            Booking returned = createStandardBooking(member);
            bookingService.returnBooking(adminUser, returned.id());

            // Act & Assert
            assertThrows(UnauthorizedAccessException.class, () -> bookingService.cancelBooking(member, borrowed.id()));
            assertThrows(BookingNotFoundException.class, () -> bookingService.cancelBooking(adminUser, UUID.randomUUID()));
            assertThrows(InvalidBookingStateException.class, () -> bookingService.cancelBooking(adminUser, borrowed.id()));
            assertThrows(InvalidBookingStateException.class, () -> bookingService.cancelBooking(adminUser, returned.id()));
        }

        @Test
        void returnBookingShouldReleaseEquipmentPreserveDetailsAndPublishEvent() {
            // Arrange
            Equipment item = createEquipment();
            Booking original = bookingService.createBooking(
                    adminUser, List.of(item), createUser(UserRole.MEMBER), defaultStart(), defaultEnd()
            );
            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act
            Booking returned = bookingService.returnBooking(adminUser, original.id());

            // Assert
            assertEquals(BookingStatus.RETURNED, returned.status());
            assertEquals(original.id(), returned.id());
            assertEquals(original.itemIds(), returned.itemIds());
            assertEquals(original.customerId(), returned.customerId());
            assertTrue(equipmentService.getEquipmentById(item.getId()).isAvailable());
            assertEquals(1, events.size());
            assertEquals(BookingEventType.RETURNED, events.getFirst().type());
        }

        @Test
        void returnBookingShouldFailWhenAlreadyReturnedCanceledMissingOrUnauthorized() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking returned = createStandardBooking(member);
            bookingService.returnBooking(adminUser, returned.id());

            Booking canceled = createStandardBooking(member);
            bookingService.cancelBooking(adminUser, canceled.id());

            // Act & Assert
            assertThrows(UnauthorizedAccessException.class, () -> bookingService.returnBooking(member, returned.id()));
            assertThrows(BookingNotFoundException.class, () -> bookingService.returnBooking(adminUser, UUID.randomUUID()));
            assertThrows(InvalidBookingStateException.class, () -> bookingService.returnBooking(adminUser, returned.id()));
            assertThrows(InvalidBookingStateException.class, () -> bookingService.returnBooking(adminUser, canceled.id()));
        }
    }

    // =========================================================================
    // 3. HÄMTNING, SORTERING & BESKRIVNING (Queries)
    // =========================================================================
    @Nested
    class QueryAndSortingTests {

        @Test
        void shouldFilterActiveAndCompletedBookingsCorrectly() {
            // Arrange
            User bengt = createUser(UserRole.MEMBER);
            User janne = createUser(UserRole.MEMBER);

            Booking activePending = createStandardBooking(bengt);
            Booking activeBorrowed = createStandardBooking(bengt);
            Booking canceled = createStandardBooking(bengt);
            Booking jannesReturned = createStandardBooking(janne);

            // Act
            bookingService.setBookingStatusBorrowed(adminUser, activeBorrowed, bengt);
            bookingService.cancelBooking(adminUser, canceled.id());
            bookingService.returnBooking(adminUser, jannesReturned.id());

            // Assert
            assertEquals(2, bookingService.getAllActiveBookings().size());
            assertEquals(2, bookingService.getActiveBookings(bengt.getId()).size());
            assertEquals(1, bookingService.getCompletedBookings(bengt.getId()).size());
            assertEquals(3, bookingService.getBookingHistory(bengt.getId()).size());

            assertTrue(bookingService.getActiveBookings(janne.getId()).isEmpty());
            assertEquals(1, bookingService.getCompletedBookings(janne.getId()).size());
        }

        @Test
        void shouldSortHistoryNewestFirstAndActiveEarliestDueDateFirst() {
            // Arrange
            User user = createUser(UserRole.MEMBER);
            LocalDateTime t1 = LocalDateTime.of(2026, 10, 1, 10, 0);
            LocalDateTime t2 = LocalDateTime.of(2026, 10, 10, 10, 0);
            LocalDateTime t3 = LocalDateTime.of(2026, 10, 20, 10, 0);

            Booking middle = bookingService.createBooking(adminUser, List.of(createEquipment()), user, t2, t2.plusDays(2));
            Booking newest = bookingService.createBooking(adminUser, List.of(createEquipment()), user, t3, t3.plusDays(2));
            Booking oldest = bookingService.createBooking(adminUser, List.of(createEquipment()), user, t1, t1.plusDays(2));

            // Act
            List<Booking> history = bookingService.getBookingHistory(user.getId());
            List<Booking> active = bookingService.getActiveBookings(user.getId());

            // Assert
            assertEquals(List.of(newest.id(), middle.id(), oldest.id()), history.stream().map(Booking::id).toList());
            assertEquals(List.of(oldest.id(), middle.id(), newest.id()), active.stream().map(Booking::id).toList());
        }

        @Test
        void findActiveBookingByIdShouldHandleActiveInactiveMissingAndNull() {
            // Arrange
            Booking activeBooking = createStandardBooking(createUser(UserRole.MEMBER));
            Booking returnedBooking = createStandardBooking(createUser(UserRole.MEMBER));
            bookingService.returnBooking(adminUser, returnedBooking.id());

            // Act
            Booking found = bookingService.findActiveBookingById(activeBooking.id());

            // Assert
            assertEquals(activeBooking, found);
            assertThrows(BookingNotFoundException.class, () -> bookingService.findActiveBookingById(returnedBooking.id()));
            assertThrows(BookingNotFoundException.class, () -> bookingService.findActiveBookingById(UUID.randomUUID()));
            assertThrows(IllegalArgumentException.class, () -> bookingService.findActiveBookingById(null));
        }

        @Test
        void getBookingDescriptionShouldFormatDetailsAndThrowWhenMissing() {
            // Arrange
            Booking booking = createStandardBooking(createUser(UserRole.MEMBER));

            // Act
            String description = bookingService.getBookingDescription(booking.id());

            // Assert
            assertTrue(description.contains(booking.id().toString()));
            assertTrue(description.contains("2026-10-20T10:00"));
            assertTrue(description.contains("2026-10-22T10:00"));
            assertTrue(description.contains("PENDING"));
            assertThrows(BookingNotFoundException.class, () -> bookingService.getBookingDescription(UUID.randomUUID()));
        }
    }

    @Test
    void previouslyRetrievedBookingHistoryShouldNotChangeAfterStatusUpdate() {
        // Arrange
        User customer = createUser(UserRole.MEMBER);
        Booking booking = createStandardBooking(customer);

        List<Booking> originalHistory =
                bookingService.getBookingHistory(customer.getId());

        // Act
        bookingService.returnBooking(adminUser, booking.id());

        List<Booking> updatedHistory =
                bookingService.getBookingHistory(customer.getId());

        // Assert
        assertEquals(1, originalHistory.size());
        assertEquals(1, updatedHistory.size());

        assertEquals(BookingStatus.PENDING, originalHistory.getFirst().status());
        assertEquals(BookingStatus.RETURNED, updatedHistory.getFirst().status());

        assertEquals(booking.id(), originalHistory.getFirst().id());
        assertEquals(booking.id(), updatedHistory.getFirst().id());
    }

    // =========================================================================
    // 4. FÖRSENADE BOKNINGAR (checkOverdueBookings)
    // =========================================================================
    @Nested
    class OverdueTests {

        @Test
        void shouldNotifyOnceForOverdueActiveBookingsAndIgnoreFutureOrCompleted() {
            // Arrange
            LocalDateTime now = LocalDateTime.now(clock);
            User user = createUser(UserRole.MEMBER);

            Booking overdue = bookingService.createBooking(
                    adminUser, List.of(createEquipment()), user, now.minusDays(7), now.minusDays(1)
            );
            Booking overdueReturned = bookingService.createBooking(
                    adminUser, List.of(createEquipment()), user, now.minusDays(7), now.minusDays(1)
            );
            bookingService.returnBooking(adminUser, overdueReturned.id());

            bookingService.createBooking(
                    adminUser, List.of(createEquipment()), user, now, now.plusDays(2)
            );

            List<BookingEvent> events = new ArrayList<>();
            bookingEventPublisher.addListener(events::add);

            // Act
            List<Booking> firstRun = bookingService.checkOverdueBookings();
            List<Booking> secondRun = bookingService.checkOverdueBookings();

            // Assert
            assertEquals(1, firstRun.size());
            assertEquals(overdue.id(), firstRun.getFirst().id());
            assertTrue(secondRun.isEmpty());
            assertEquals(1, events.size());
            assertEquals(BookingEventType.OVERDUE, events.getFirst().type());
        }
    }

    // =========================================================================
    // 5. FÖRLÄNGNING AV BOKNING (extendBooking - ML1.7.1)
    // =========================================================================
    @Nested
    class ExtendBookingTests {

        @Test
        void shouldAllowMemberToExtendOwnActiveBorrowedBookingWhenNoConflictExists() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Equipment item = createEquipment();
            Booking booking = bookingService.createBooking(
                    adminUser, List.of(item), member, defaultStart(), defaultEnd()
            );
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);
            LocalDateTime extendedDueDate = defaultEnd().plusDays(3);

            // Act
            Booking extended = bookingService.extendBooking(member, booking.id(), extendedDueDate);

            // Assert
            assertEquals(extendedDueDate, extended.dueDate());
            assertEquals(booking.id(), extended.id());
            assertEquals(extendedDueDate, bookingRepository.findById(booking.id()).orElseThrow().dueDate());
        }

        @Test
        void shouldAllowMemberToExtendOwnActivePendingBookingWhenNoConflictExists() {
            // Arrange (Spec: "Allow members to request extensions of active bookings", PENDING.isActive() == true)
            User member = createUser(UserRole.MEMBER);
            Booking pendingBooking = createStandardBooking(member);
            LocalDateTime extendedDueDate = defaultEnd().plusDays(2);

            // Act
            Booking extended = bookingService.extendBooking(member, pendingBooking.id(), extendedDueDate);

            // Assert
            assertEquals(extendedDueDate, extended.dueDate());
            assertEquals(BookingStatus.PENDING, extended.status());
        }

        @Test
        void shouldAllowLeaderAndAdminToExtendOtherMembersActiveBooking() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            User leader = createUser(UserRole.LEADER);

            Booking b1 = createStandardBooking(member);
            bookingService.setBookingStatusBorrowed(adminUser, b1, member);

            Booking b2 = createStandardBooking(member);
            bookingService.setBookingStatusBorrowed(adminUser, b2, member);

            // Act
            Booking extendedByLeader = bookingService.extendBooking(leader, b1.id(), defaultEnd().plusDays(1));
            Booking extendedByAdmin = bookingService.extendBooking(adminUser, b2.id(), defaultEnd().plusDays(2));

            // Assert
            assertEquals(defaultEnd().plusDays(1), extendedByLeader.dueDate());
            assertEquals(defaultEnd().plusDays(2), extendedByAdmin.dueDate());
        }

        @Test
        void shouldAllowExtensionWhenAnotherBookingExistsAfterExtendedDueDate() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            User otherMember = createUser(UserRole.MEMBER);
            Equipment sharedItem = createEquipment();

            Booking booking = bookingService.createBooking(
                    adminUser, List.of(sharedItem), member, defaultStart(), defaultEnd()
            );
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);

            LocalDateTime extendedDueDate = defaultEnd().plusDays(2);
            // Framtida bokning börjar EFTER förlängningsperioden (ingen överlappning)
            Booking futureBooking = new Booking(
                    UUID.randomUUID(),
                    List.of(sharedItem.getId()),
                    otherMember.getId(),
                    extendedDueDate.plusHours(1),
                    extendedDueDate.plusDays(3),
                    BookingStatus.PENDING
            );
            bookingRepository.save(futureBooking);

            // Act
            Booking extended = bookingService.extendBooking(member, booking.id(), extendedDueDate);

            // Assert
            assertEquals(extendedDueDate, extended.dueDate());
        }

        @Test
        void shouldAllowExtensionWhenOverlappingBookingIsCanceledOrReturned() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            User otherMember = createUser(UserRole.MEMBER);
            Equipment sharedItem = createEquipment();

            Booking booking = bookingService.createBooking(
                    adminUser, List.of(sharedItem), member, defaultStart(), defaultEnd()
            );
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);

            Booking canceledBooking = new Booking(
                    UUID.randomUUID(),
                    List.of(sharedItem.getId()),
                    otherMember.getId(),
                    defaultEnd().plusHours(2),
                    defaultEnd().plusDays(4),
                    BookingStatus.CANCELED
            );
            bookingRepository.save(canceledBooking);

            LocalDateTime extendedDueDate = defaultEnd().plusDays(3);

            // Act
            Booking extended = bookingService.extendBooking(member, booking.id(), extendedDueDate);

            // Assert
            assertEquals(extendedDueDate, extended.dueDate());
        }

        @Test
        void shouldThrowBookingConflictExceptionWhenExtensionOverlapsWithAnotherBookingForSharedItem() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            User otherMember = createUser(UserRole.MEMBER);
            Equipment sharedItem = createEquipment();
            Equipment separateItem = createEquipment();

            Booking booking = bookingService.createBooking(
                    adminUser, List.of(sharedItem, separateItem), member, defaultStart(), defaultEnd()
            );
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);

            // Konflikt på ett av de bokade föremålen (sharedItem) under tilläggsperioden
            Booking conflictingBooking = new Booking(
                    UUID.randomUUID(),
                    List.of(sharedItem.getId()),
                    otherMember.getId(),
                    defaultEnd().plusDays(1),
                    defaultEnd().plusDays(4),
                    BookingStatus.PENDING
            );
            bookingRepository.save(conflictingBooking);

            LocalDateTime conflictingExtension = defaultEnd().plusDays(2);

            // Act & Assert
            assertThrows(BookingConflictException.class, () ->
                    bookingService.extendBooking(member, booking.id(), conflictingExtension)
            );
            assertEquals(defaultEnd(), bookingRepository.findById(booking.id()).orElseThrow().dueDate());
        }

        @Test
        void shouldThrowBookingConflictExceptionWhenBookingIsNotActive() {
            // Arrange
            User member = createUser(UserRole.MEMBER);

            Booking returned = createStandardBooking(member);
            bookingService.returnBooking(adminUser, returned.id());

            Booking canceled = createStandardBooking(member);
            bookingService.cancelBooking(adminUser, canceled.id());

            LocalDateTime extendedDueDate = defaultEnd().plusDays(2);

            // Act & Assert
            assertThrows(BookingConflictException.class, () ->
                    bookingService.extendBooking(member, returned.id(), extendedDueDate)
            );
            assertThrows(BookingConflictException.class, () ->
                    bookingService.extendBooking(member, canceled.id(), extendedDueDate)
            );
        }

        @Test
        void shouldThrowInvalidBookingRequestExceptionWhenExtendedDueDateIsNotAfterCurrentDueDate() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking booking = createStandardBooking(member);
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);

            // Act & Assert (samma datum eller tidigare datum är inte en giltig förlängning)
            assertThrows(InvalidBookingRequestException.class, () ->
                    bookingService.extendBooking(member, booking.id(), defaultEnd())
            );
            assertThrows(InvalidBookingRequestException.class, () ->
                    bookingService.extendBooking(member, booking.id(), defaultEnd().minusHours(1))
            );
        }

        @Test
        void shouldThrowUnauthorizedAccessExceptionWhenOtherMemberAttemptsExtension() {
            // Arrange
            User owner = createUser(UserRole.MEMBER);
            User unauthorizedMember = createUser(UserRole.MEMBER);
            Booking booking = createStandardBooking(owner);
            bookingService.setBookingStatusBorrowed(adminUser, booking, owner);

            // Act & Assert
            assertThrows(UnauthorizedAccessException.class, () ->
                    bookingService.extendBooking(unauthorizedMember, booking.id(), defaultEnd().plusDays(2))
            );
            assertEquals(defaultEnd(), bookingRepository.findById(booking.id()).orElseThrow().dueDate());
        }

        @Test
        void shouldThrowBookingNotFoundExceptionWhenBookingDoesNotExist() {
            // Arrange
            User member = createUser(UserRole.MEMBER);

            // Act & Assert
            assertThrows(BookingNotFoundException.class, () ->
                    bookingService.extendBooking(member, UUID.randomUUID(), defaultEnd().plusDays(2))
            );
        }

        @Test
        void shouldThrowNullPointerExceptionWhenArgumentsAreNull() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            Booking booking = createStandardBooking(member);

            // Act & Assert
            assertThrows(NullPointerException.class, () ->
                    bookingService.extendBooking(null, booking.id(), defaultEnd().plusDays(1))
            );
            assertThrows(NullPointerException.class, () ->
                    bookingService.extendBooking(member, null, defaultEnd().plusDays(1))
            );
            assertThrows(NullPointerException.class, () ->
                    bookingService.extendBooking(member, booking.id(), null)
            );
        }

        @Test
        void shouldThrowBookingConflictExceptionWhenExtensionTouchesNextBookingEdgeToEdge() {
            // Arrange
            User member = createUser(UserRole.MEMBER);
            User otherMember = createUser(UserRole.MEMBER);
            Equipment sharedItem = createEquipment();

            Booking booking = bookingService.createBooking(
                    adminUser, List.of(sharedItem), member, defaultStart(), defaultEnd()
            );
            bookingService.setBookingStatusBorrowed(adminUser, booking, member);

            LocalDateTime exactBoundary = defaultEnd().plusDays(2);
            Booking nextBooking = new Booking(
                    UUID.randomUUID(),
                    List.of(sharedItem.getId()),
                    otherMember.getId(),
                    exactBoundary,
                    exactBoundary.plusDays(3),
                    BookingStatus.PENDING
            );
            bookingRepository.save(nextBooking);

            // Act & Assert
            assertThrows(BookingConflictException.class, () ->
                    bookingService.extendBooking(member, booking.id(), exactBoundary)
            );
            assertEquals(defaultEnd(), bookingRepository.findById(booking.id()).orElseThrow().dueDate());
        }
    }

    // =========================================================================
    // 6. TILLGÄNGLIG UTRUSTNING PER DATUM (getAvailableEquipment)
    // =========================================================================
    @Nested
    class AvailableEquipmentTests {

        @Test
        void shouldExcludeItemsWithOverlappingActiveBookings() {
            // Arrange
            Equipment bookedItem = createEquipment();
            Equipment freeItem1 = createEquipment();
            Equipment freeItem2 = createEquipment();
            User customer = createUser(UserRole.MEMBER);

            LocalDateTime bookedStart = LocalDateTime.of(2026, 5, 10, 10, 0);
            LocalDateTime bookedEnd = LocalDateTime.of(2026, 5, 15, 10, 0);
            bookingService.createBooking(adminUser, List.of(bookedItem), customer, bookedStart, bookedEnd);

            // Act
            List<Equipment> available = bookingService.getAvailableEquipment(
                    LocalDateTime.of(2026, 5, 12, 10, 0),
                    LocalDateTime.of(2026, 5, 14, 10, 0)
            );

            // Assert
            assertEquals(2, available.size());
            assertTrue(available.stream().anyMatch(e -> e.getId().equals(freeItem1.getId())));
            assertTrue(available.stream().anyMatch(e -> e.getId().equals(freeItem2.getId())));
            assertFalse(available.stream().anyMatch(e -> e.getId().equals(bookedItem.getId())));
        }

        @Test
        void shouldIncludeBookedItemsWhenSearchingNonOverlappingDates() {
            // Arrange
            Equipment item = createEquipment();
            User customer = createUser(UserRole.MEMBER);

            bookingService.createBooking(
                    adminUser,
                    List.of(item),
                    customer,
                    LocalDateTime.of(2026, 5, 10, 10, 0),
                    LocalDateTime.of(2026, 5, 15, 10, 0)
            );

            // Act
            List<Equipment> available = bookingService.getAvailableEquipment(
                    LocalDateTime.of(2026, 5, 20, 10, 0),
                    LocalDateTime.of(2026, 5, 25, 10, 0)
            );

            // Assert
            assertEquals(1, available.size());
            assertEquals(item.getId(), available.getFirst().getId());
        }

        @Test
        void shouldExcludeItemsOnEdgeToEdgeBoundaries() {
            // Arrange
            Equipment item = createEquipment();
            User customer = createUser(UserRole.MEMBER);

            LocalDateTime bookedStart = LocalDateTime.of(2026, 5, 10, 10, 0);
            LocalDateTime boundary = LocalDateTime.of(2026, 5, 15, 10, 0);
            bookingService.createBooking(adminUser, List.of(item), customer, bookedStart, boundary);

            // Act (sökningen startar exakt när bokningen slutar)
            List<Equipment> available = bookingService.getAvailableEquipment(
                    boundary,
                    LocalDateTime.of(2026, 5, 18, 10, 0)
            );

            // Assert
            assertTrue(available.isEmpty());
        }

        @Test
        void shouldExcludeItemsNotInAvailableStatusRegardlessOfDates() {
            // Arrange
            Equipment availableItem = createEquipment();
            Equipment maintenanceItem = createEquipment();
            Equipment retiredItem = createEquipment();
            Equipment decommissionedItem = createEquipment();

            equipmentService.markUnderMaintenance(adminUser, maintenanceItem.getId());
            equipmentService.retireEquipment(adminUser, retiredItem.getId());
            equipmentService.decommissionEquipment(adminUser, decommissionedItem.getId());

            // Act
            List<Equipment> available = bookingService.getAvailableEquipment(defaultStart(), defaultEnd());

            // Assert
            assertEquals(1, available.size());
            assertEquals(availableItem.getId(), available.getFirst().getId());
        }

        @Test
        void shouldIncludeItemsAgainAfterBookingIsCanceledOrReturned() {
            // Arrange
            Equipment item1 = createEquipment();
            Equipment item2 = createEquipment();
            User customer = createUser(UserRole.MEMBER);

            Booking b1 = bookingService.createBooking(adminUser, List.of(item1), customer, defaultStart(), defaultEnd());
            Booking b2 = bookingService.createBooking(adminUser, List.of(item2), customer, defaultStart(), defaultEnd());

            // Act
            bookingService.cancelBooking(adminUser, b1.id());
            bookingService.returnBooking(adminUser, b2.id());

            List<Equipment> available = bookingService.getAvailableEquipment(defaultStart(), defaultEnd());

            // Assert
            assertEquals(2, available.size());
        }
    }
}