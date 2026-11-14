
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingHasWrongStateBeforeBorrowedException;
import se.chasacademy.fjax26.sundsvall.exceptions.BookingNotFoundException;
import se.chasacademy.fjax26.sundsvall.exceptions.NotEnoughPrivilegesException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    Clock clock;
    BookingRepository bookingRepository;
    EquipmentService equipmentService;
    BookingService bookingService;
    CategoryService categoryService;
    ActivityService activityService;
    EquipmentRepository equipmentRepository;

    @BeforeEach
    void setup() {
        clock = Clock.systemUTC();
        equipmentRepository = new InMemoryEquipmentRepository();
        bookingRepository = new InMemoryBookingRepository();
        categoryService = new CategoryService(new InMemoryCategoryRepository());
        equipmentService = new EquipmentService(equipmentRepository, categoryService);
        activityService = new ActivityService(new InMemoryActivityRepository());
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, clock);
    }

    private Equipment createEquipment() {
        return equipmentService.createEquipment(
                "Football",
                "A regular football",
                "SPORT", null, null, null
        );
    }

    private User createUser() {
        return new User(
                UUID.randomUUID(),
                "Ahmet",
                "ahmet@example.com",
                UserRole.MEMBER
        );
    }

    private User createUser(UserRole role) {
        return new User(
                UUID.randomUUID(),
                "Ahmet",
                "ahmet@example.com",
                role
        );
    }

    private LocalDateTime bookingDate() {
        return LocalDateTime.of(2026, 10, 20, 10, 0);
    }

    private LocalDateTime dueDate() {
        return LocalDateTime.of(2026, 10, 22, 10, 0);
    }

    @Test
    void createBookingShouldSaveBookingWithPendingStatus() {
        // Arrange

        // Act
        Booking returned = bookingService.createBooking(
                createEquipment(),
                createUser(),
                bookingDate(),
                dueDate()
        );

        // Assert
        assertNotNull(returned);
        assertNotNull(returned.id());
        assertEquals(BookingStatus.PENDING, returned.status());
        assertEquals(bookingDate(), returned.bookingDate());
        assertEquals(dueDate(), returned.dueDate());
        assertEquals(1, bookingService.getAll().size());
    }

    @Test
    void getAllBookingsShouldReturnEmptyListWhenNoExist() {
        // Arrange

        // Act
        List<Booking> bookings = bookingService.getAll();

        // Assert
        assertTrue(bookings.isEmpty());
    }

    @Test
    void cancelBookingShouldChangeStatusToCanceled() {
        // Arrange

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();

        // Act
        Booking canceled = bookingService.cancelBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.CANCELED, canceled.status());
        assertEquals(saved.id(), canceled.id());
        assertEquals(BookingStatus.CANCELED,
                bookingService.getAll().getFirst().status());
    }

    @Test
    void cancelBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.cancelBooking(UUID.randomUUID())
        );
    }

    @Test
    void cancelBookingShouldThrowWhenBookingIsAlreadyReturned() {
        // Arrange

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();
        bookingService.returnBooking(saved.id());

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> bookingService.cancelBooking(saved.id())
        );
    }

    @Test
    void returnBookingShouldChangeStatusToReturned() {
        // Arrange
        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();

        // Act
        Booking returned = bookingService.returnBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.RETURNED, returned.status());
        assertEquals(saved.id(), returned.id());
        assertEquals(BookingStatus.RETURNED,
                bookingService.getAll().getFirst().status());
    }

    @Test
    void returnBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.returnBooking(UUID.randomUUID())
        );
    }

    @Test
    void getBookingDescriptionShouldContainBookingDetails() {
        // Arrange

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();

        // Act
        String description = bookingService.getBookingDescription(saved.id());

        // Assert
        assertTrue(description.contains(saved.id().toString()));
        assertTrue(description.contains("2026-10-20T10:00"));
        assertTrue(description.contains("2026-10-22T10:00"));
        assertTrue(description.contains("PENDING"));
    }

    @Test
    void getBookingDescriptionShouldThrowWhenBookingDoesNotExist() {
        // Arrange

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.getBookingDescription(UUID.randomUUID())
        );
    }

    @Test
    void getAllBookingsShouldReturnAllSaved() {
        // Arrange

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        // Act
        List<Booking> bookings = bookingService.getAll();

        // Assert
        assertEquals(2, bookings.size());
    }

    @Test
    void returnBookingShouldPreserveBookingDetails() {
        // Arrange

        bookingService.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking original = bookingService.getAll().getFirst();

        // Act
        Booking returned = bookingService.returnBooking(original.id());

        // Assert
        assertEquals(original.id(), returned.id());
        assertEquals(original.itemId(), returned.itemId());
        assertEquals(original.customerId(), returned.customerId());
        assertEquals(original.bookingDate(), returned.bookingDate());
        assertEquals(original.dueDate(), returned.dueDate());
        assertEquals(BookingStatus.RETURNED, returned.status());
    }

    @Test
    void shouldThrowExceptionWhenTryingToCreateMoreThanThreeLoansOnMember() {
        //Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        //Act
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate())
        );
    }

    @Test
    void shouldAllowCreatingThreeLoansOnMember() {
        //Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        //Act
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());

        //Assert
        assertEquals(3, bookingService.getAll().size());
    }

    @Test
    void cancelingBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.cancelBooking(bookingService.getAll().getFirst().id());

        // Assert
        assertEquals(2, bookingRepository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void returningBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), member, bookingDate(), dueDate());
        bookingService.returnBooking(bookingService.getAll().getFirst().id());

        // Assert
        assertEquals(2, bookingRepository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void shouldAllowCreatingFiveLoansOnLeader() {
        //Arrange
        User leader = new User(UUID.randomUUID(), "Janne", "janne.burk@gmail.com", UserRole.LEADER);

        //Act
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());

        //Assert
        assertEquals(5, bookingService.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanFiveLoansOnLeader() {
        //Arrange
        User leader = new User(UUID.randomUUID(), "Janne", "janne.burk@gmail.com", UserRole.LEADER);

        //Act
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking(createEquipment(), leader, bookingDate(), dueDate())
        );
    }


    @Test
    void shouldAllowCreatingTenLoansOnAdmin() {
        //Arrange
        User admin = new User(UUID.randomUUID(), "Pelle", "pelle.påse@gmail.com", UserRole.ADMIN);

        //Act
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());

        //Assert
        assertEquals(10, bookingService.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanTenLoansOnAdmin() {
        //Arrange
        User admin = new User(UUID.randomUUID(), "Pelle", "pelle.påse@gmail.com", UserRole.ADMIN);

        //Act
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking(createEquipment(), admin, bookingDate(), dueDate())
        );
    }

    @Test
    void unavailableEquipmentShouldNotBeBookable() {
        // Arrange
        Equipment equipment = createEquipment();
        User member = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);

        //Act
        equipmentRepository.saveEquipment(equipment);
        equipmentService.markAsBooked(equipment.getId());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                bookingService.createBooking(equipment, member, bookingDate(), dueDate())
        );
    }

    @Test
    void returnedBookingShouldNotBlockNewBookingForSamePeriod() {
        // Arrange
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);

        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.returnBooking(bengtsBooking.id());

        // Act
        Booking jannesBooking = bookingService.createBooking(equipment, janne, bookingDate(), dueDate());

        // Assert
        assertNotNull(jannesBooking);
        assertEquals(2, bookingService.getAll().size());
    }



    /// --------------------------------------------------------------------------------------------
    /// Mockito tests for BookingService
    @Test
    void createBookingShouldSaveBookingInRepository() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                clock
        );

        UUID bookingId = UUID.randomUUID();
        when(mockBookingRepo.generateRandomId()).thenReturn(bookingId);

        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Fotboll", "Round ball", "BALL", null, null, null
        );

        User user = new User(
                UUID.randomUUID(), "Ahmet",
                "ahmet@example.com", UserRole.MEMBER
        );

        LocalDateTime start = LocalDateTime.of(2026, 10, 20, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 10, 22, 10, 0);

        when(mockBookingRepo.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = bookingServiceMockedRepos.createBooking(equipment, user, start, end);

        // Assert
        assertNotNull(result);
        assertEquals(bookingId, result.id());
        assertEquals(equipment.getId(), result.itemId());
        assertEquals(user.getId(), result.customerId());

        verify(mockBookingRepo).save(result);
    }

    @Test
    void cancelBookingShouldSaveBookingWithCanceledStatus() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                clock
        );

        UUID bookingId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                itemId,
                customerId,
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(mockBookingRepo.findById(bookingId))
                .thenReturn(java.util.Optional.of(original));

        when(mockBookingRepo.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mockEquipmentService.getEquipmentById(itemId)).thenReturn(createEquipment());

        // Act
        Booking result = bookingServiceMockedRepos.cancelBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.CANCELED, result.status());
        assertEquals(bookingId, result.id());

        verify(mockBookingRepo).findById(bookingId);
        verify(mockBookingRepo).save(result);
    }

    @Test
    void returnBookingShouldSaveBookingWithReturnedStatus() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                clock
        );

        UUID bookingId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                itemId,
                customerId,
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(mockBookingRepo.findById(bookingId))
                .thenReturn(java.util.Optional.of(original));

        when(mockBookingRepo.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mockEquipmentService.getEquipmentById(itemId)).thenReturn(createEquipment());

        // Act
        Booking result = bookingServiceMockedRepos.returnBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.RETURNED, result.status());
        assertEquals(bookingId, result.id());

        verify(mockBookingRepo).findById(bookingId);
        verify(mockBookingRepo).save(result);
    }

    @Test
    void getBookingDescriptionShouldReturnCorrectDescription() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                clock
        );

        UUID bookingId = UUID.randomUUID();

        Booking booking = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(mockBookingRepo.findById(bookingId))
                .thenReturn(java.util.Optional.of(booking));

        // Act
        String description = bookingServiceMockedRepos.getBookingDescription(bookingId);

        // Assert
        assertTrue(description.contains(bookingId.toString()));
        assertTrue(description.contains("2026-10-20T10:00"));
        assertTrue(description.contains("2026-10-22T10:00"));
        assertTrue(description.contains("PENDING"));

        verify(mockBookingRepo).findById(bookingId);
        verify(mockBookingRepo, never()).save(any(Booking.class));
    }

    @Test
    void cancelBookingShouldNotSaveWhenBookingIsAlreadyReturned() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                clock
        );

        UUID bookingId = UUID.randomUUID();

        Booking returnedBooking = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 27, 10, 0)
        ).withStatus(BookingStatus.RETURNED);

        when(mockBookingRepo.findById(bookingId))
                .thenReturn(Optional.of(returnedBooking));

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> bookingServiceMockedRepos.cancelBooking(bookingId)
        );

        // Verify
        verify(mockBookingRepo).findById(bookingId);
        verify(mockBookingRepo, never()).save(any(Booking.class));
    }

    @Test
    void getAllActiveBookingsShouldReturnEmptyListWhenNoBookingsExist() {
        // Arrange

        // Act
        List<Booking> result = bookingService.getAllActiveBookings();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllActiveBookingsShouldIncludeActiveBookings() {
        // Arrange
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());

        // Act
        List<Booking> result = bookingService.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getAllActiveBookingsShouldExcludeCanceledBookings() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment2, bengt, bookingDate(), dueDate());

        // Act
        bookingService.cancelBooking(bengtsBooking.id());
        List<Booking> result = bookingService.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getAllActiveBookingsShouldExcludeReturnedBookings() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment2, bengt, bookingDate(), dueDate());

        // Act
        bookingService.returnBooking(bengtsBooking.id());
        List<Booking> result = bookingService.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getBookingHistoryShouldReturnEmptyListWhenUserHasNoBookings() {
        // Arrange
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);

        // Act
        List<Booking> result = bookingService.getBookingHistory(bengt.getId());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getBookingHistoryShouldOnlyReturnBookingsForGivenUser() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment2, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment3, janne, bookingDate(), dueDate());

        // Act
        List<Booking> resultBengt = bookingService.getBookingHistory(bengt.getId());
        List<Booking> resultJanne = bookingService.getBookingHistory(janne.getId());


        // Assert
        assertEquals(2, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getBookingHistoryShouldIncludeCanceledAndReturnedBookings() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment2, bengt, bookingDate(), dueDate());
        Booking jannesBooking = bookingService.createBooking(equipment3, janne, bookingDate(), dueDate());

        // Act
        bookingService.returnBooking(bengtsBooking.id());
        List<Booking> resultBengt = bookingService.getBookingHistory(bengt.getId());
        bookingService.cancelBooking(jannesBooking.id());
        List<Booking> resultJanne = bookingService.getBookingHistory(janne.getId());


        // Assert
        assertEquals(2, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getBookingHistoryShouldBeSortedByBookingDateNewestFirst() {
        // Arrange
        User user = createUser();

        LocalDateTime oldest = LocalDateTime.of(2026, 10, 1, 10, 0);
        LocalDateTime middle = LocalDateTime.of(2026, 10, 10, 10, 0);
        LocalDateTime newest = LocalDateTime.of(2026, 10, 20, 10, 0);

        Booking middleBooking = bookingService.createBooking(createEquipment(), user, middle, middle.plusDays(2));
        Booking newestBooking = bookingService.createBooking(createEquipment(), user, newest, newest.plusDays(2));
        Booking oldestBooking = bookingService.createBooking(createEquipment(), user, oldest, oldest.plusDays(2));

        // Act
        List<Booking> history = bookingService.getBookingHistory(user.getId());

        // Assert
        assertEquals(3, history.size());
        assertEquals(newestBooking.id(), history.get(0).id());
        assertEquals(middleBooking.id(), history.get(1).id());
        assertEquals(oldestBooking.id(), history.get(2).id());
    }

    @Test
    void getActiveBookingsShouldOnlyReturnActiveBookingsForGivenUser() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment2, janne, bookingDate(), dueDate());

        // Act
        bookingService.cancelBooking(bengtsBooking.id());
        List<Booking> resultBengt = bookingService.getActiveBookings(bengt.getId());
        List<Booking> resultJanne = bookingService.getActiveBookings(janne.getId());


        // Assert
        assertEquals(0, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getActiveBookingsShouldBeSortedByDueDateEarliestFirst() {
        // Arrange
        User user = createUser();

        LocalDateTime oldest = LocalDateTime.of(2026, 10, 1, 10, 0);
        LocalDateTime middle = LocalDateTime.of(2026, 10, 10, 10, 0);
        LocalDateTime newest = LocalDateTime.of(2026, 10, 20, 10, 0);

        Booking middleBooking = bookingService.createBooking(createEquipment(), user, middle, middle.plusDays(2));
        Booking newestBooking = bookingService.createBooking(createEquipment(), user, newest, newest.plusDays(2));
        Booking oldestBooking = bookingService.createBooking(createEquipment(), user, oldest, oldest.plusDays(2));

        // Act
        List<Booking> dueDates = bookingService.getActiveBookings(user.getId());

        // Assert
        assertEquals(3, dueDates.size());
        assertEquals(oldestBooking.id(), dueDates.get(0).id());
        assertEquals(middleBooking.id(), dueDates.get(1).id());
        assertEquals(newestBooking.id(), dueDates.get(2).id());
    }

    @Test
    void getCompletedBookingsShouldOnlyReturnCanceledAndReturnedBookings(){
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = bookingService.createBooking(equipment2, bengt, bookingDate(), dueDate());
        bookingService.createBooking(equipment3, bengt, bookingDate(), dueDate());

        // Act
        bookingService.cancelBooking(bengtsBooking.id());
        bookingService.returnBooking(bengtsBooking2.id());
        List<Booking> result = bookingService.getCompletedBookings(bengt.getId());

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void shouldReturnActiveBookingWhenIdExists() {
        // Arrange
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(equipment, bengt, bookingDate(), dueDate());
        // Act
        Optional<Booking> result = bookingService.findActiveBookingById(bengtsBooking.id());
        // Assert
        assertTrue(result.isPresent());
        assertEquals(bengtsBooking, result.get());
    }

    @Test
    void shouldReturnEmptyOptionalWhenBookingDoesNotExist() {
        // Arrange
        UUID bookingId = UUID.randomUUID();
        // Act
        Optional<Booking> result = bookingService.findActiveBookingById(bookingId);
        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyOptionalWhenBookingIsNotActive() {
        // Arrange
        Booking booking = new Booking(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                bookingDate(),
                dueDate()
        );

        Booking returnedBooking = booking.withStatus(BookingStatus.RETURNED);
        bookingRepository.save(returnedBooking);
        // Act
        Optional<Booking> result = bookingService.findActiveBookingById(returnedBooking.id());
        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenBookingIdIsNull() {
        // Arrange

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.findActiveBookingById(null));
    }


    @Test
    void createBookingShouldNotifyListenerWithCreatedEvent() {
        // Arrange
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingService.addListener(receivedEvents::add);

        // Act
        Booking booking = bookingService.createBooking(
                createEquipment(),
                createUser(),
                LocalDateTime.now(clock),
                LocalDateTime.now(clock).plusDays(3));

        // Assert
        assertEquals(1, receivedEvents.size());
        assertEquals(BookingEventType.CREATED, receivedEvents.getFirst().type());
        assertEquals(booking.id(), receivedEvents.getFirst().bookingId());
    }

    @Test
    void checkOverdueBookingsShouldNotifyListenerWithOverdueEvent() {
        // Arrange
        LocalDateTime now = LocalDateTime.now(clock);
        Booking booking = bookingService.createBooking(
                createEquipment(), createUser(), now.minusDays(7), now.minusDays(1));
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingService.addListener(receivedEvents::add);

        // Act
        bookingService.checkOverdueBookings();

        // Assert
        assertEquals(1, receivedEvents.size());
        assertEquals(BookingEventType.OVERDUE, receivedEvents.getFirst().type());
        assertEquals(booking.id(), receivedEvents.getFirst().bookingId());
    }

    @Test
    void setBookingStatusBorrowedShouldChangeStatusToBorrowedForLeader() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        User leader = createUser(UserRole.LEADER);

        // Act
        bookingService.setBookingStatusBorrowed(booking, leader);

        // Assert
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.BORROWED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldChangeStatusToBorrowedForAdmin() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        User admin = createUser(UserRole.ADMIN);

        // Act
        bookingService.setBookingStatusBorrowed(booking, admin);

        // Assert
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.BORROWED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenUserIsMember() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        User member = createUser(UserRole.MEMBER);

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(booking, member);

        // Assert
        assertThrows(NotEnoughPrivilegesException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.PENDING, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldExplainWhyMemberIsRefused() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        User member = createUser(UserRole.MEMBER);
        Executable act = () -> bookingService.setBookingStatusBorrowed(booking, member);

        // Act
        NotEnoughPrivilegesException thrown = assertThrows(NotEnoughPrivilegesException.class, act);

        // Assert
        assertEquals("Member cant change booking status to Borrowed", thrown.getMessage());
        assertInstanceOf(IllegalArgumentException.class, thrown);
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsAlreadyBorrowed() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        bookingService.setBookingStatusBorrowed(booking, leader);
        Booking borrowed = bookingRepository.findById(booking.id()).orElseThrow();

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(borrowed, leader);

        // Assert
        assertThrows(BookingHasWrongStateBeforeBorrowedException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.BORROWED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsCanceled() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        Booking canceled = bookingService.cancelBooking(booking.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(canceled, leader);

        // Assert
        assertThrows(BookingHasWrongStateBeforeBorrowedException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.CANCELED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsReturned() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        Booking returned = bookingService.returnBooking(booking.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(returned, leader);

        // Assert
        assertThrows(BookingHasWrongStateBeforeBorrowedException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.RETURNED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldCheckSavedStatusNotThePassedBooking() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking pendingCopy = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        bookingService.cancelBooking(pendingCopy.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(pendingCopy, leader);

        // Assert
        assertThrows(BookingHasWrongStateBeforeBorrowedException.class, act);
        Booking saved = bookingRepository.findById(pendingCopy.id()).orElseThrow();
        assertEquals(BookingStatus.CANCELED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldExplainWhichStatusIsNeeded() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        Booking canceled = bookingService.cancelBooking(booking.id());
        Executable act = () -> bookingService.setBookingStatusBorrowed(canceled, leader);

        // Act
        BookingHasWrongStateBeforeBorrowedException thrown =
                assertThrows(BookingHasWrongStateBeforeBorrowedException.class, act);

        // Assert
        assertEquals("Status of booking must be PENDING before change to BORROWED", thrown.getMessage());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking unknown = new Booking(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                bookingDate(), dueDate(), BookingStatus.PENDING);
        Executable act = () -> bookingService.setBookingStatusBorrowed(unknown, leader);

        // Act
        BookingNotFoundException thrown = assertThrows(BookingNotFoundException.class, act);

        // Assert
        assertEquals("Could not find booking with ID: " + unknown.id(), thrown.getMessage());
        assertTrue(bookingService.getAll().isEmpty());
    }

    @Test
    void setBookingStatusBorrowedShouldPreserveBookingDetails() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        User leader = createUser(UserRole.LEADER);

        // Act
        bookingService.setBookingStatusBorrowed(booking, leader);

        // Assert
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(booking.withStatus(BookingStatus.BORROWED), saved);
    }

    @Test
    void setBookingStatusBorrowedShouldKeepBookingActive() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));

        // Act
        List<Booking> active = bookingService.getAllActiveBookings();

        // Assert
        assertEquals(1, active.size());
        assertEquals(booking.id(), active.getFirst().id());
    }

    @Test
    void setBookingStatusBorrowedShouldNotNotifyListeners() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingService.addListener(receivedEvents::add);

        // Act
        bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));

        // Assert
        assertTrue(receivedEvents.isEmpty());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsNull() {
        // Arrange
        User leader = createUser(UserRole.LEADER);

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(null, leader);

        // Assert
        assertThrows(NullPointerException.class, act);
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenUserIsNull() {
        // Arrange
        Booking booking = bookingService.createBooking(createEquipment(), createUser(), bookingDate(), dueDate());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(booking, null);

        // Assert
        assertThrows(NullPointerException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.PENDING, saved.status());
    }

    /// --------------------------------------------------------------------------------------------
    /// Equipment usage statistics (countBookingsPerItem, findMostBookedItem, findItemsWithNoBookings)

    private static final LocalDateTime PERIOD_START = LocalDateTime.of(2026, 10, 1, 0, 0);
    private static final LocalDateTime PERIOD_END = LocalDateTime.of(2026, 10, 31, 23, 59);

    private Equipment createEquipment(String name) {
        return equipmentService.createEquipment(name, "Test equipment", "SPORT", null, null, null);
    }

    private Booking saveBooking(Equipment equipment, LocalDateTime start, LocalDateTime end) {
        return bookingRepository.save(
                new Booking(UUID.randomUUID(), equipment.getId(), UUID.randomUUID(), start, end));
    }

    private Booking saveBookingInPeriod(Equipment equipment) {
        return saveBooking(equipment,
                LocalDateTime.of(2026, 10, 10, 10, 0),
                LocalDateTime.of(2026, 10, 12, 10, 0));
    }

    private Booking saveBookingBeforePeriod(Equipment equipment) {
        return saveBooking(equipment,
                LocalDateTime.of(2026, 9, 1, 10, 0),
                LocalDateTime.of(2026, 9, 5, 10, 0));
    }

    private Map<UUID, Long> countsInPeriod() {
        return bookingService.countBookingsPerItem(PERIOD_START, PERIOD_END);
    }

    // ---- countBookingsPerItem ----

    @Test
    void countBookingsPerItemShouldOnlyCountBookingsThatOverlapPeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBookingBeforePeriod(ball);
        saveBooking(ball, LocalDateTime.of(2026, 11, 5, 10, 0), LocalDateTime.of(2026, 11, 7, 10, 0));
        saveBookingInPeriod(ball);
        saveBooking(ball, LocalDateTime.of(2026, 9, 28, 10, 0), LocalDateTime.of(2026, 10, 2, 10, 0));

        // Act
        Map<UUID, Long> counts = countsInPeriod();

        // Assert
        assertEquals(2L, counts.get(ball.getId()));
    }

    @Test
    void countBookingsPerItemShouldNotCountBookingEndingExactlyWhenPeriodStarts() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBooking(ball, LocalDateTime.of(2026, 9, 28, 10, 0), PERIOD_START);

        // Act
        Map<UUID, Long> counts = countsInPeriod();

        // Assert
        assertTrue(counts.isEmpty());
    }

    @Test
    void countBookingsPerItemShouldIgnoreCanceledButCountReturnedBookings() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        Booking canceled = saveBookingInPeriod(ball);
        Booking returned = saveBookingInPeriod(ball);
        bookingRepository.save(canceled.withStatus(BookingStatus.CANCELED));
        bookingRepository.save(returned.withStatus(BookingStatus.RETURNED));

        // Act
        Map<UUID, Long> counts = countsInPeriod();

        // Assert
        assertEquals(1L, counts.get(ball.getId()));
    }

    @Test
    void countBookingsPerItemShouldReturnEmptyMapWhenNoBookingsExist() {
        // Arrange
        createEquipment("Ball");

        // Act
        Map<UUID, Long> counts = countsInPeriod();

        // Assert
        assertTrue(counts.isEmpty());
    }

    @Test
    void countBookingsPerItemShouldThrowWhenFromIsAfterTo() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.countBookingsPerItem(PERIOD_END, PERIOD_START));
    }

    @Test
    void countBookingsPerItemShouldThrowWhenPeriodIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> bookingService.countBookingsPerItem(null, PERIOD_END));
        assertThrows(NullPointerException.class,
                () -> bookingService.countBookingsPerItem(PERIOD_START, null));
    }

    // ---- findMostBookedItem ----

    @Test
    void findMostBookedItemShouldReturnEquipmentWithMostBookings() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        Equipment tent = createEquipment("Tent");
        saveBookingInPeriod(ball);
        saveBookingInPeriod(ball);
        saveBookingInPeriod(tent);

        // Act
        Optional<Equipment> result = bookingService.findMostBookedItem(countsInPeriod());

        // Assert
        assertTrue(result.isPresent());
        assertEquals(ball.getId(), result.get().getId());
    }

    @Test
    void findMostBookedItemShouldIgnoreBookingsOutsidePeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        Equipment tent = createEquipment("Tent");
        saveBookingBeforePeriod(tent);
        saveBookingBeforePeriod(tent);
        saveBookingInPeriod(ball);

        // Act
        Optional<Equipment> result = bookingService.findMostBookedItem(countsInPeriod());

        // Assert
        assertEquals(ball.getId(), result.orElseThrow().getId());
    }

    @Test
    void findMostBookedItemShouldReturnEmptyWhenNoBookingsInPeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBookingBeforePeriod(ball);

        // Act
        Optional<Equipment> result = bookingService.findMostBookedItem(countsInPeriod());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void findMostBookedItemShouldPickAlphabeticallyFirstWhenTied() {
        // Arrange - Tent is created first so the result does not depend on insertion order
        Equipment tent = createEquipment("Tent");
        Equipment ball = createEquipment("Ball");
        saveBookingInPeriod(tent);
        saveBookingInPeriod(ball);

        // Act
        Optional<Equipment> result = bookingService.findMostBookedItem(countsInPeriod());

        // Assert
        assertEquals("Ball", result.orElseThrow().getName());
    }

    // ---- findItemsWithNoBookings ----

    @Test
    void findItemsWithNoBookingsShouldReturnOnlyUnbookedEquipmentSortedByName() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        createEquipment("Tent");
        createEquipment("Kayak");
        saveBookingInPeriod(ball);

        // Act
        List<Equipment> result = bookingService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertEquals(List.of("Kayak", "Tent"), result.stream().map(Equipment::getName).toList());
    }

    @Test
    void findItemsWithNoBookingsShouldIncludeEquipmentOnlyBookedOutsidePeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBookingBeforePeriod(ball);

        // Act
        List<Equipment> result = bookingService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertEquals(1, result.size());
        assertEquals(ball.getId(), result.getFirst().getId());
    }

    @Test
    void findItemsWithNoBookingsShouldIncludeEquipmentWithOnlyCanceledBookings() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        Booking booking = saveBookingInPeriod(ball);
        bookingRepository.save(booking.withStatus(BookingStatus.CANCELED));

        // Act
        List<Equipment> result = bookingService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertEquals(1, result.size());
        assertEquals(ball.getId(), result.getFirst().getId());
    }

    @Test
    void findItemsWithNoBookingsShouldReturnEmptyListWhenAllEquipmentIsBooked() {
        // Arrange
        saveBookingInPeriod(createEquipment("Ball"));
        saveBookingInPeriod(createEquipment("Tent"));

        // Act
        List<Equipment> result = bookingService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void findItemsWithNoBookingsShouldReturnEmptyListWhenNoEquipmentExists() {
        // Act
        List<Equipment> result = bookingService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertTrue(result.isEmpty());
    }
}
