
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    private final BookingRepository repository = new InMemoryBookingRepository();

    private BookingService createService() {
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        return new BookingService(
                repository,
                activityService
        );
    }

    private Equipment createEquipment() {
        return new Equipment(
                UUID.randomUUID(),
                "Football",
                "A regular football",
                "BALL",
                null,
                null,
                null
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

    private LocalDateTime bookingDate() {
        return LocalDateTime.of(2026, 10, 20, 10, 0);
    }

    private LocalDateTime dueDate() {
        return LocalDateTime.of(2026, 10, 22, 10, 0);
    }

    @Test
    void createBookingShouldSaveBookingWithPendingStatus() {
        // Arrange
        BookingService service = createService();

        // Act
        Booking returned = service.createBooking(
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
        assertEquals(1, service.getAll().size());
    }

    @Test
    void getAllBookingsShouldReturnEmptyListWhenNoExist() {
        // Arrange
        BookingService service = createService();

        // Act
        List<Booking> bookings = service.getAll();

        // Assert
        assertTrue(bookings.isEmpty());
    }

    @Test
    void cancelBookingShouldChangeStatusToCanceled() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = service.getAll().getFirst();

        // Act
        Booking canceled = service.cancelBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.CANCELED, canceled.status());
        assertEquals(saved.id(), canceled.id());
        assertEquals(BookingStatus.CANCELED,
                service.getAll().getFirst().status());
    }

    @Test
    void cancelBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        BookingService service = createService();

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelBooking(UUID.randomUUID())
        );
    }

    @Test
    void cancelBookingShouldThrowWhenBookingIsAlreadyReturned() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = service.getAll().getFirst();
        service.returnBooking(saved.id());

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> service.cancelBooking(saved.id())
        );
    }

    @Test
    void returnBookingShouldChangeStatusToReturned() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = service.getAll().getFirst();

        // Act
        Booking returned = service.returnBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.RETURNED, returned.status());
        assertEquals(saved.id(), returned.id());
        assertEquals(BookingStatus.RETURNED,
                service.getAll().getFirst().status());
    }

    @Test
    void returnBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        BookingService service = createService();

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> service.returnBooking(UUID.randomUUID())
        );
    }

    @Test
    void getBookingDescriptionShouldContainBookingDetails() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking saved = service.getAll().getFirst();

        // Act
        String description = service.getBookingDescription(saved.id());

        // Assert
        assertTrue(description.contains(saved.id().toString()));
        assertTrue(description.contains("2026-10-20T10:00"));
        assertTrue(description.contains("2026-10-22T10:00"));
        assertTrue(description.contains("PENDING"));
    }

    @Test
    void getBookingDescriptionShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        BookingService service = createService();

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getBookingDescription(UUID.randomUUID())
        );
    }

    @Test
    void getAllBookingsShouldReturnAllSaved() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        // Act
        List<Booking> bookings = service.getAll();

        // Assert
        assertEquals(2, bookings.size());
    }

    @Test
    void returnBookingShouldPreserveBookingDetails() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        Booking original = service.getAll().getFirst();

        // Act
        Booking returned = service.returnBooking(original.id());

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
        BookingService service = createService();
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        //Act
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                service.createBooking(createEquipment(), member, bookingDate(), dueDate())
        );
    }

    @Test
    void shouldAllowCreatingThreeLoansOnMember() {
        //Arrange
        BookingService service = createService();
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        //Act
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());

        //Assert
        assertEquals(3, service.getAll().size());
    }

    @Test
    void cancelingBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        BookingService service = createService();
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.cancelBooking(service.getAll().getFirst().id());

        // Assert
        assertEquals(2, repository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void returningBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        BookingService service = createService();
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        service.returnBooking(service.getAll().getFirst().id());

        // Assert
        assertEquals(2, repository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void shouldAllowCreatingFiveLoansOnLeader() {
        //Arrange
        BookingService service = createService();
        User leader = new User(UUID.randomUUID(), "Janne", "janne.burk@gmail.com", UserRole.LEADER);

        //Act
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());

        //Assert
        assertEquals(5, service.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanFiveLoansOnLeader() {
        //Arrange
        BookingService service = createService();
        User leader = new User(UUID.randomUUID(), "Janne", "janne.burk@gmail.com", UserRole.LEADER);

        //Act
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        service.createBooking(createEquipment(), leader, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                service.createBooking(createEquipment(), leader, bookingDate(), dueDate())
        );
    }


    @Test
    void shouldAllowCreatingTenLoansOnAdmin() {
        //Arrange
        BookingService service = createService();
        User admin = new User(UUID.randomUUID(), "Pelle", "pelle.påse@gmail.com", UserRole.ADMIN);

        //Act
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());

        //Assert
        assertEquals(10, service.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanTenLoansOnAdmin() {
        //Arrange
        BookingService service = createService();
        User admin = new User(UUID.randomUUID(), "Pelle", "pelle.påse@gmail.com", UserRole.ADMIN);

        //Act
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        service.createBooking(createEquipment(), admin, bookingDate(), dueDate());

        //Assert
        assertThrows(IllegalStateException.class, () ->
                service.createBooking(createEquipment(), admin, bookingDate(), dueDate())
        );
    }

    @Test
    void unavailableEquipmentShouldNotBeBookable() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        EquipmentRepository eqRepo = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepo = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepo);
        EquipmentService equipmentService = new EquipmentService(eqRepo, categoryService);
        User member = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);

        //Act
        eqRepo.saveEquipment(equipment);
        equipmentService.markAsBooked(equipment.getId());

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                service.createBooking(equipment, member, bookingDate(), dueDate())
        );
    }

    @Test
    void returnedBookingShouldNotBlockNewBookingForSamePeriod() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);

        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        service.returnBooking(bengtsBooking.id());

        // Act
        Booking jannesBooking = service.createBooking(equipment, janne, bookingDate(), dueDate());

        // Assert
        assertNotNull(jannesBooking);
        assertEquals(2, service.getAll().size());
    }

    @Test
    void bookingShouldBeAllowedToStartExactlyWhenPreviousBookingEnds() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        service.createBooking(equipment, bengt, bookingDate(), dueDate());

        // Act
        Booking jannesBooking = service.createBooking(
                equipment, janne, dueDate(), dueDate().plusDays(2));

        // Assert
        assertNotNull(jannesBooking);
        assertEquals(2, service.getAll().size());
    }


    /// --------------------------------------------------------------------------------------------
    /// Mockito tests for BookingService
    @Test
    void createBookingShouldSaveBookingInRepository() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();
        when(repository.generateRandomId()).thenReturn(bookingId);

        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Fotboll", "Round ball", "BALL", null, null, null
        );

        User user = new User(
                UUID.randomUUID(), "Ahmet",
                "ahmet@example.com", UserRole.MEMBER
        );

        LocalDateTime start = LocalDateTime.of(2026, 10, 20, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 10, 22, 10, 0);

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = service.createBooking(equipment, user, start, end);

        // Assert
        assertNotNull(result);
        assertEquals(bookingId, result.id());
        assertEquals(equipment.getId(), result.itemId());
        assertEquals(user.getId(), result.customerId());

        verify(repository).save(result);
    }

    @Test
    void cancelBookingShouldSaveBookingWithCanceledStatus() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(repository.findById(bookingId))
                .thenReturn(java.util.Optional.of(original));

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = service.cancelBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.CANCELED, result.status());
        assertEquals(bookingId, result.id());

        verify(repository).findById(bookingId);
        verify(repository).save(result);
    }

    @Test
    void returnBookingShouldSaveBookingWithReturnedStatus() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(repository.findById(bookingId))
                .thenReturn(java.util.Optional.of(original));

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = service.returnBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.RETURNED, result.status());
        assertEquals(bookingId, result.id());

        verify(repository).findById(bookingId);
        verify(repository).save(result);
    }

    @Test
    void getBookingDescriptionShouldReturnCorrectDescription() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking booking = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(repository.findById(bookingId))
                .thenReturn(java.util.Optional.of(booking));

        // Act
        String description = service.getBookingDescription(bookingId);

        // Assert
        assertTrue(description.contains(bookingId.toString()));
        assertTrue(description.contains("2026-10-20T10:00"));
        assertTrue(description.contains("2026-10-22T10:00"));
        assertTrue(description.contains("PENDING"));

        verify(repository).findById(bookingId);
        verify(repository, never()).save(any(Booking.class));
    }

    @Test
    void cancelBookingShouldNotSaveWhenBookingIsAlreadyReturned() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking returnedBooking = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 27, 10, 0)
        ).withStatus(BookingStatus.RETURNED);

        when(repository.findById(bookingId))
                .thenReturn(Optional.of(returnedBooking));

        // Act & Assert
        assertThrows(
                IllegalStateException.class,
                () -> service.cancelBooking(bookingId)
        );

        // Verify
        verify(repository).findById(bookingId);
        verify(repository, never()).save(any(Booking.class));
    }

    @Test
    void getAllActiveBookingsShouldReturnEmptyListWhenNoBookingsExist() {
        // Arrange
        BookingService service = createService();

        // Act
        List<Booking> result = service.getAllActiveBookings();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getAllActiveBookingsShouldIncludeActiveBookings() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());

        // Act
        List<Booking> result = service.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getAllActiveBookingsShouldExcludeCanceledBookings() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = service.createBooking(equipment2, bengt, bookingDate(), dueDate());

        // Act
        service.cancelBooking(bengtsBooking.id());
        List<Booking> result = service.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getAllActiveBookingsShouldExcludeReturnedBookings() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = service.createBooking(equipment2, bengt, bookingDate(), dueDate());

        // Act
        service.returnBooking(bengtsBooking.id());
        List<Booking> result = service.getAllActiveBookings();

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void getBookingHistoryShouldReturnEmptyListWhenUserHasNoBookings() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);

        // Act
        List<Booking> result = service.getBookingHistory(bengt.getId());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getBookingHistoryShouldOnlyReturnBookingsForGivenUser() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = service.createBooking(equipment2, bengt, bookingDate(), dueDate());
        Booking jannesBooking = service.createBooking(equipment3, janne, bookingDate(), dueDate());

        // Act
        List<Booking> resultBengt = service.getBookingHistory(bengt.getId());
        List<Booking> resultJanne = service.getBookingHistory(janne.getId());


        // Assert
        assertEquals(2, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getBookingHistoryShouldIncludeCanceledAndReturnedBookings() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = service.createBooking(equipment2, bengt, bookingDate(), dueDate());
        Booking jannesBooking = service.createBooking(equipment3, janne, bookingDate(), dueDate());

        // Act
        service.returnBooking(bengtsBooking.id());
        List<Booking> resultBengt = service.getBookingHistory(bengt.getId());
        service.cancelBooking(jannesBooking.id());
        List<Booking> resultJanne = service.getBookingHistory(janne.getId());


        // Assert
        assertEquals(2, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getBookingHistoryShouldBeSortedByBookingDateNewestFirst() {
        // Arrange
        BookingService service = createService();
        User user = createUser();

        LocalDateTime oldest = LocalDateTime.of(2026, 10, 1, 10, 0);
        LocalDateTime middle = LocalDateTime.of(2026, 10, 10, 10, 0);
        LocalDateTime newest = LocalDateTime.of(2026, 10, 20, 10, 0);

        Booking middleBooking = service.createBooking(createEquipment(), user, middle, middle.plusDays(2));
        Booking newestBooking = service.createBooking(createEquipment(), user, newest, newest.plusDays(2));
        Booking oldestBooking = service.createBooking(createEquipment(), user, oldest, oldest.plusDays(2));

        // Act
        List<Booking> history = service.getBookingHistory(user.getId());

        // Assert
        assertEquals(3, history.size());
        assertEquals(newestBooking.id(), history.get(0).id());
        assertEquals(middleBooking.id(), history.get(1).id());
        assertEquals(oldestBooking.id(), history.get(2).id());
    }

    @Test
    void getActiveBookingsShouldOnlyReturnActiveBookingsForGivenUser() {
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking jannesBooking = service.createBooking(equipment2, janne, bookingDate(), dueDate());

        // Act
        service.cancelBooking(bengtsBooking.id());
        List<Booking> resultBengt = service.getActiveBookings(bengt.getId());
        List<Booking> resultJanne = service.getActiveBookings(janne.getId());


        // Assert
        assertEquals(0, resultBengt.size());
        assertEquals(1, resultJanne.size());
    }

    @Test
    void getActiveBookingsShouldBeSortedByDueDateEarliestFirst() {
        // Arrange
        BookingService service = createService();
        User user = createUser();

        LocalDateTime oldest = LocalDateTime.of(2026, 10, 1, 10, 0);
        LocalDateTime middle = LocalDateTime.of(2026, 10, 10, 10, 0);
        LocalDateTime newest = LocalDateTime.of(2026, 10, 20, 10, 0);

        Booking middleBooking = service.createBooking(createEquipment(), user, middle, middle.plusDays(2));
        Booking newestBooking = service.createBooking(createEquipment(), user, newest, newest.plusDays(2));
        Booking oldestBooking = service.createBooking(createEquipment(), user, oldest, oldest.plusDays(2));

        // Act
        List<Booking> dueDates = service.getActiveBookings(user.getId());

        // Assert
        assertEquals(3, dueDates.size());
        assertEquals(oldestBooking.id(), dueDates.get(0).id());
        assertEquals(middleBooking.id(), dueDates.get(1).id());
        assertEquals(newestBooking.id(), dueDates.get(2).id());
    }

    @Test
    void getCompletedBookingsShouldOnlyReturnCanceledAndReturnedBookings(){
        // Arrange
        BookingService service = createService();
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = service.createBooking(equipment, bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = service.createBooking(equipment2, bengt, bookingDate(), dueDate());
        Booking bengtsBooking3 = service.createBooking(equipment3, bengt, bookingDate(), dueDate());

        // Act
        service.cancelBooking(bengtsBooking.id());
        service.returnBooking(bengtsBooking2.id());
        List<Booking> result = service.getCompletedBookings(bengt.getId());

        // Assert
        assertEquals(2, result.size());
    }
}