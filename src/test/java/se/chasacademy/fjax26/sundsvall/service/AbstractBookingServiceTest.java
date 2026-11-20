
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import se.chasacademy.fjax26.sundsvall.event.BookingEvent;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.event.BookingEventType;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

abstract class AbstractBookingServiceTest {
    Clock clock;
    BookingRepository bookingRepository;
    EquipmentRepository equipmentRepository;
    EquipmentService equipmentService;
    BookingService bookingService;
    CategoryService categoryService;
    ActivityService activityService;
    BookingEventPublisher bookingEventPublisher;

    protected abstract BookingRepository createBookingRepository();

    protected abstract EquipmentRepository createEquipmentRepository();

    @BeforeEach
    void setup() {
        clock = Clock.systemUTC();
        equipmentRepository = createEquipmentRepository();
        bookingRepository = createBookingRepository();
        categoryService = new CategoryService(new InMemoryCategoryRepository());
        equipmentService = new EquipmentService(equipmentRepository, categoryService);
        activityService = new ActivityService(new InMemoryActivityRepository());
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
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
                List.of(createEquipment()),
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
    void createBookingShouldBookMultipleItems() {
        // Arrange
        Equipment football = createEquipment();
        Equipment basketball = createEquipment();
        User member = createUser();

        // Act
        Booking booking = bookingService.createBooking(
                List.of(football, basketball),
                member,
                bookingDate(),
                dueDate()
        );

        // Assert
        assertEquals(1, bookingRepository.findAll().size());

        assertEquals(
                List.of(football.getId(), basketball.getId()),
                booking.itemIds()
        );

        assertFalse(equipmentService.getEquipmentById(football.getId()).isAvailable());
        assertFalse(equipmentService.getEquipmentById(basketball.getId()).isAvailable());
    }

    @Test
    void cancelBookingShouldMakeAllItemsAvailable() {
        // Arrange
        Equipment equipment1 = createEquipment();
        Equipment equipment2 = createEquipment();
        User member = createUser();

        Booking booking = bookingService.createBooking(
                List.of(equipment1, equipment2),
                member,
                bookingDate(),
                dueDate()
        );

        // Act
        bookingService.cancelBooking(booking.id());

        // Assert
        assertTrue(equipmentService.getEquipmentById(equipment1.getId()).isAvailable());
        assertTrue(equipmentService.getEquipmentById(equipment2.getId()).isAvailable());

        assertEquals(BookingStatus.CANCELED,
                bookingRepository.findById(booking.id()).orElseThrow().status());
    }

    @Test
    void returnBookingShouldMakeAllItemsAvailable() {
        // Arrange
        Equipment equipment1 = createEquipment();
        Equipment equipment2 = createEquipment();
        User member = createUser();

        Booking booking = bookingService.createBooking(
                List.of(equipment1, equipment2),
                member,
                bookingDate(),
                dueDate()
        );

        // Act
        Booking returned = bookingService.returnBooking(booking.id());

        // Assert
        assertTrue(equipmentService.getEquipmentById(equipment1.getId()).isAvailable());
        assertTrue(equipmentService.getEquipmentById(equipment2.getId()).isAvailable());

        assertEquals(BookingStatus.RETURNED, returned.status());
        assertEquals(1, bookingRepository.findAll().size());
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
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();

        // Act
        Booking canceled = bookingService.cancelBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.CANCELED, canceled.status());
        assertEquals(saved.id(), canceled.id());
        assertEquals(
                BookingStatus.CANCELED,
                bookingService.getAll().getFirst().status()
        );
    }

    @Test
    void cancelBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange

        // Act & Assert
        assertThrows(
                BookingNotFoundException.class,
                () -> bookingService.cancelBooking(UUID.randomUUID()));
    }

    @Test
    void cancelBookingShouldThrowWhenBookingIsAlreadyReturned() {
        // Arrange
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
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
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        Booking saved = bookingService.getAll().getFirst();

        // Act
        Booking returned = bookingService.returnBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.RETURNED, returned.status());
        assertEquals(saved.id(), returned.id());
        assertEquals(
                BookingStatus.RETURNED,
                bookingService.getAll().getFirst().status()
        );
    }

    @Test
    void returnBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange

        // Act & Assert
        assertThrows(
                BookingNotFoundException.class,
                () -> bookingService.returnBooking(UUID.randomUUID())
        );
    }

    @Test
    void getBookingDescriptionShouldContainBookingDetails() {
        // Arrange
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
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
                BookingNotFoundException.class,
                () -> bookingService.getBookingDescription(UUID.randomUUID())
        );
    }

    @Test
    void getAllBookingsShouldReturnAllSaved() {
        // Arrange
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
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
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        Booking original = bookingService.getAll().getFirst();

        // Act
        Booking returned = bookingService.returnBooking(original.id());

        // Assert
        assertEquals(original.id(), returned.id());
        assertEquals(original.itemIds(), returned.itemIds());
        assertEquals(original.customerId(), returned.customerId());
        assertEquals(original.bookingDate(), returned.bookingDate());
        assertEquals(original.dueDate(), returned.dueDate());
        assertEquals(BookingStatus.RETURNED, returned.status());
    }

    @Test
    void shouldThrowExceptionWhenTryingToCreateMoreThanThreeLoansOnMember() {
        // Arrange
        User member = new User(
                UUID.randomUUID(),
                "Bengt",
                "Benkeboy69@gmail.com",
                UserRole.MEMBER
        );

        // Act
        for (int i = 0; i < 3; i++) {
            bookingService.createBooking(
                    List.of(createEquipment()),
                    member,
                    bookingDate(),
                    dueDate()
            );
        }

        // Assert
        assertEquals(3, bookingRepository.countActiveBookingsByCustomerId(member.getId()));

        assertThrows(BookingLimitExceededException.class, () ->
                bookingService.createBooking(
                        List.of(createEquipment()),
                        member,
                        bookingDate(),
                        dueDate()
                )
        );

        assertEquals(3, bookingRepository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void shouldAllowCreatingThreeLoansOnMember() {
        //Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        //Act
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        //Assert
        assertEquals(3, bookingService.getAll().size());
    }

    @Test
    void cancelingBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.cancelBooking(bookingService.getAll().getFirst().id());

        // Assert
        assertEquals(2, bookingRepository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void returningBookingShouldDecreaseActiveBookingCount() {
        // Arrange
        User member = new User(UUID.randomUUID(), "Bengt", "Benkeboy69@gmail.com", UserRole.MEMBER);

        // Act
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                member,
                bookingDate(),
                dueDate()
        );
        bookingService.returnBooking(bookingService.getAll().getFirst().id());

        // Assert
        assertEquals(2, bookingRepository.countActiveBookingsByCustomerId(member.getId()));
    }

    @Test
    void shouldAllowCreatingFiveLoansOnLeader() {
        //Arrange
        User leader = new User(UUID.randomUUID(), "Janne", "janne.burk@gmail.com", UserRole.LEADER);

        //Act
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        //Assert
        assertEquals(5, bookingService.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanFiveLoansOnLeader() {
        // Arrange
        User leader = new User(
                UUID.randomUUID(),
                "Janne",
                "janne.burk@gmail.com",
                UserRole.LEADER
        );

        // Act
        for (int i = 0; i < 5; i++) {
            bookingService.createBooking(
                    List.of(createEquipment()),
                    leader,
                    bookingDate(),
                    dueDate()
            );
        }

        // Assert
        assertEquals(5, bookingRepository.countActiveBookingsByCustomerId(leader.getId()));

        assertThrows(BookingLimitExceededException.class, () ->
                bookingService.createBooking(
                        List.of(createEquipment()),
                        leader,
                        bookingDate(),
                        dueDate()
                )
        );

        assertEquals(5, bookingRepository.countActiveBookingsByCustomerId(leader.getId()));
    }

    @Test
    void shouldAllowCreatingTenLoansOnAdmin() {
        //Arrange
        User admin = new User(UUID.randomUUID(), "Pelle", "pelle.påse@gmail.com", UserRole.ADMIN);

        //Act
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );
        bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                bookingDate(),
                dueDate()
        );

        //Assert
        assertEquals(10, bookingService.getAll().size());
    }

    @Test
    void shouldThrowExceptionWhenCreatingMoreThanTenLoansOnAdmin() {
        // Arrange
        User admin = new User(
                UUID.randomUUID(),
                "Pelle",
                "pelle.påse@gmail.com",
                UserRole.ADMIN
        );

        // Act
        for (int i = 0; i < 10; i++) {
            bookingService.createBooking(
                    List.of(createEquipment()),
                    admin,
                    bookingDate(),
                    dueDate()
            );
        }

        // Assert
        assertEquals(10, bookingRepository.countActiveBookingsByCustomerId(admin.getId()));

        assertThrows(BookingLimitExceededException.class, () ->
                bookingService.createBooking(
                        List.of(createEquipment()),
                        admin,
                        bookingDate(),
                        dueDate()
                )
        );
    }

    @Test
    void unavailableEquipmentShouldNotBeBookable() {
        // Arrange
        Equipment equipment = createEquipment();
        User member = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);

        //Act
        equipmentRepository.save(equipment);
        equipmentService.markAsBooked(equipment.getId());

        // Act & Assert
        assertThrows(EquipmentUnavailableException.class, () ->
                bookingService.createBooking(List.of(equipment), member, bookingDate(), dueDate())
        );
    }

    @Test
    void returnedBookingShouldNotBlockNewBookingForSamePeriod() {
        // Arrange
        Equipment equipment = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        User janne = new User(UUID.randomUUID(), "Janne", "janne@gmail.com", UserRole.MEMBER);

        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.returnBooking(bengtsBooking.id());

        // Act
        Booking jannesBooking = bookingService.createBooking(List.of(equipment), janne, bookingDate(), dueDate());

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
                bookingEventPublisher,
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

        when(mockEquipmentService.getEquipmentById(equipment.getId()))
                .thenReturn(equipment);

        // Act
        Booking result = bookingServiceMockedRepos.createBooking(List.of(equipment), user, start, end);

        // Assert
        assertNotNull(result);
        assertEquals(bookingId, result.id());
        assertEquals(List.of(equipment.getId()), result.itemIds());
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
                bookingEventPublisher,
                clock
        );

        UUID bookingId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                List.of(itemId),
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
                bookingEventPublisher,
                clock
        );

        UUID bookingId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                List.of(itemId),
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
                bookingEventPublisher,
                clock
        );

        UUID bookingId = UUID.randomUUID();

        Booking booking = new Booking(
                bookingId,
                List.of(UUID.randomUUID()),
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
                bookingEventPublisher,
                clock
        );

        UUID bookingId = UUID.randomUUID();

        Booking returnedBooking = new Booking(
                bookingId,
                List.of(UUID.randomUUID()),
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
        bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());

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
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment2), bengt, bookingDate(), dueDate());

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
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment2), bengt, bookingDate(), dueDate());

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
        bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment2), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment3), janne, bookingDate(), dueDate());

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
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment2), bengt, bookingDate(), dueDate());
        Booking jannesBooking = bookingService.createBooking(List.of(equipment3), janne, bookingDate(), dueDate());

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

        Booking middleBooking = bookingService.createBooking(List.of(createEquipment()), user, middle, middle.plusDays(2));
        Booking newestBooking = bookingService.createBooking(List.of(createEquipment()), user, newest, newest.plusDays(2));
        Booking oldestBooking = bookingService.createBooking(List.of(createEquipment()), user, oldest, oldest.plusDays(2));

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
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment2), janne, bookingDate(), dueDate());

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

        Booking middleBooking = bookingService.createBooking(List.of(createEquipment()), user, middle, middle.plusDays(2));
        Booking newestBooking = bookingService.createBooking(List.of(createEquipment()), user, newest, newest.plusDays(2));
        Booking oldestBooking = bookingService.createBooking(List.of(createEquipment()), user, oldest, oldest.plusDays(2));

        // Act
        List<Booking> dueDates = bookingService.getActiveBookings(user.getId());

        // Assert
        assertEquals(3, dueDates.size());
        assertEquals(oldestBooking.id(), dueDates.get(0).id());
        assertEquals(middleBooking.id(), dueDates.get(1).id());
        assertEquals(newestBooking.id(), dueDates.get(2).id());
    }

    @Test
    void getCompletedBookingsShouldOnlyReturnCanceledAndReturnedBookings() {
        // Arrange
        Equipment equipment = createEquipment();
        Equipment equipment2 = createEquipment();
        Equipment equipment3 = createEquipment();
        User bengt = new User(UUID.randomUUID(), "Bengt", "bengt@gmail.com", UserRole.MEMBER);
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
        Booking bengtsBooking2 = bookingService.createBooking(List.of(equipment2), bengt, bookingDate(), dueDate());
        bookingService.createBooking(List.of(equipment3), bengt, bookingDate(), dueDate());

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
        Booking bengtsBooking = bookingService.createBooking(List.of(equipment), bengt, bookingDate(), dueDate());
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
                List.of(UUID.randomUUID()),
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
        bookingEventPublisher.addListener(receivedEvents::add);

        // Act
        Booking booking = bookingService.createBooking(
                List.of(createEquipment()),
                createUser(),
                LocalDateTime.now(clock),
                LocalDateTime.now(clock).plusDays(3)
        );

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
                List.of(createEquipment()), createUser(), now.minusDays(7), now.minusDays(1));
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.setBookingStatusBorrowed(booking, leader);
        Booking borrowed = bookingRepository.findById(booking.id()).orElseThrow();

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(borrowed, leader);

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.BORROWED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsCanceled() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        Booking canceled = bookingService.cancelBooking(booking.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(canceled, leader);

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.CANCELED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingIsReturned() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        Booking returned = bookingService.returnBooking(booking.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(returned, leader);

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.RETURNED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldCheckSavedStatusNotThePassedBooking() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking pendingCopy = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.cancelBooking(pendingCopy.id());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(pendingCopy, leader);

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        Booking saved = bookingRepository.findById(pendingCopy.id()).orElseThrow();
        assertEquals(BookingStatus.CANCELED, saved.status());
    }

    @Test
    void setBookingStatusBorrowedShouldExplainWhichStatusIsNeeded() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        Booking canceled = bookingService.cancelBooking(booking.id());
        Executable act = () -> bookingService.setBookingStatusBorrowed(canceled, leader);

        // Act
        InvalidBookingStateException thrown =
                assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertEquals("Booking has wrong state before borrow, booking: " + booking.id(), thrown.getMessage());
    }

    @Test
    void invalidBookingStateExceptionShouldBeIllegalStateException() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        Booking canceled = bookingService.cancelBooking(booking.id());
        Executable act = () -> bookingService.setBookingStatusBorrowed(canceled, leader);

        // Act
        InvalidBookingStateException thrown = assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertInstanceOf(IllegalStateException.class, thrown);
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        User leader = createUser(UserRole.LEADER);
        Booking unknown = new Booking(
                UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(),
                bookingDate(), dueDate(), BookingStatus.PENDING
        );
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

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
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(booking, null);

        // Assert
        assertThrows(NullPointerException.class, act);
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.PENDING, saved.status());
    }

    /// --------------------------------------------------------------------------------------------
    /// Domain exceptions thrown by the booking rules and state guards
    @Test
    void createBookingShouldThrowEquipmentUnavailableWhenEquipmentIsBooked() {
        // Arrange
        Equipment equipment = createEquipment();
        equipmentService.markAsBooked(equipment.getId());
        Executable act = () -> bookingService.createBooking(List.of(equipment), createUser(), bookingDate(), dueDate());

        // Act
        EquipmentUnavailableException thrown = assertThrows(EquipmentUnavailableException.class, act);

        // Assert
        assertEquals("Equipment is not available for booking. ID: " + equipment.getId(), thrown.getMessage());
    }

    @Test
    void createBookingShouldNotSaveOrNotifyWhenEquipmentIsNotAvailable() {
        // Arrange
        Equipment equipment = createEquipment();
        equipmentService.markAsBooked(equipment.getId());
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

        // Act
        Executable act = () -> bookingService.createBooking(List.of(equipment), createUser(), bookingDate(), dueDate());

        // Assert
        assertThrows(EquipmentUnavailableException.class, act);
        assertTrue(bookingService.getAll().isEmpty());
        assertTrue(receivedEvents.isEmpty());
    }

    @Test
    void createBookingShouldThrowBookingLimitExceededWhenMemberHasThreeActiveBookings() {
        // Arrange
        User member = createUser(UserRole.MEMBER);
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        Executable act = () -> bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());

        // Act
        BookingLimitExceededException thrown = assertThrows(BookingLimitExceededException.class, act);

        // Assert
        assertEquals("Customer " + member.getId() +
                " has reached the maximum limit of " + member.getRole().getMaxActiveBookings() + " active bookings.", thrown.getMessage());
        assertEquals(3, bookingService.getAll().size());
    }

    @Test
    void createBookingShouldCheckAvailabilityBeforeBookingLimit() {
        // Arrange
        User member = createUser(UserRole.MEMBER);
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        bookingService.createBooking(List.of(createEquipment()), member, bookingDate(), dueDate());
        Equipment bookedEquipment = createEquipment();
        equipmentService.markAsBooked(bookedEquipment.getId());

        // Act
        Executable act = () -> bookingService.createBooking(List.of(bookedEquipment), member, bookingDate(), dueDate());

        // Assert
        assertThrows(EquipmentUnavailableException.class, act);
    }

    @Test
    void cancelBookingShouldThrowInvalidBookingStateExceptionWhenBookingIsReturned() {
        // Arrange
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.returnBooking(booking.id());
        Executable act = () -> bookingService.cancelBooking(booking.id());

        // Act
        InvalidBookingStateException thrown = assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertEquals("Cannot cancel an already returned order: " + booking.id(), thrown.getMessage());
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.RETURNED, saved.status());
    }

    @Test
    void cancelBookingShouldThrowInvalidBookingStateExceptionWhenBookingIsBorrowed() {
        // Arrange
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));
        Executable act = () -> bookingService.cancelBooking(booking.id());

        // Act
        InvalidBookingStateException thrown = assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertEquals("Cannot cancel an already borrowed order: " + booking.id(), thrown.getMessage());
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.BORROWED, saved.status());
    }

    @Test
    void cancelBookingShouldNotReleaseEquipmentOrNotifyWhenBookingIsBorrowed() {
        // Arrange
        Equipment equipment = createEquipment();
        Booking booking = bookingService.createBooking(List.of(equipment), createUser(), bookingDate(), dueDate());
        bookingService.setBookingStatusBorrowed(booking, createUser(UserRole.LEADER));
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

        // Act
        Executable act = () -> bookingService.cancelBooking(booking.id());

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        assertFalse(equipmentService.getEquipmentById(equipment.getId()).isAvailable());
        assertTrue(receivedEvents.isEmpty());
    }

    @Test
    void cancelBookingShouldNotSaveWhenBookingIsBorrowed() {
        // Arrange
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);

        BookingService bookingServiceMockedRepos = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                bookingEventPublisher,
                clock
        );

        UUID bookingId = UUID.randomUUID();

        Booking borrowedBooking = new Booking(
                bookingId,
                List.of(UUID.randomUUID()),
                UUID.randomUUID(),
                bookingDate(),
                dueDate()
        ).withStatus(BookingStatus.BORROWED);

        when(mockBookingRepo.findById(bookingId))
                .thenReturn(Optional.of(borrowedBooking));

        // Act
        Executable act = () -> bookingServiceMockedRepos.cancelBooking(bookingId);

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        verify(mockBookingRepo).findById(bookingId);
        verify(mockBookingRepo, never()).save(any(Booking.class));
        verify(mockEquipmentService, never()).markAsAvailable(any(UUID.class));
    }

    @Test
    void returnBookingShouldThrowInvalidBookingStateExceptionWhenBookingIsReturned() {
        // Arrange
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.returnBooking(booking.id());
        Executable act = () -> bookingService.returnBooking(booking.id());

        // Act
        InvalidBookingStateException thrown = assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertEquals("Cant return a booking that is already returned, booking: " + booking.id(), thrown.getMessage());
    }

    @Test
    void returnBookingShouldNotNotifyWhenBookingIsAlreadyReturned() {
        // Arrange
        User user = createUser();
        Booking booking = bookingService.createBooking(List.of(createEquipment()), user, bookingDate(), dueDate());
        bookingService.returnBooking(booking.id());
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

        // Act
        Executable act = () -> bookingService.returnBooking(booking.id());

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        assertTrue(receivedEvents.isEmpty());
        assertEquals(1, bookingService.getCompletedBookings(user.getId()).size());
    }

    @Test
    void returnBookingShouldThrowInvalidBookingStateExceptionWhenBookingIsCanceled() {
        // Arrange
        Booking booking = bookingService.createBooking(List.of(createEquipment()), createUser(), bookingDate(), dueDate());
        bookingService.cancelBooking(booking.id());
        Executable act = () -> bookingService.returnBooking(booking.id());

        // Act
        InvalidBookingStateException thrown = assertThrows(InvalidBookingStateException.class, act);

        // Assert
        assertEquals("Cant return a booking that is canceled, booking: " + booking.id(), thrown.getMessage());
        Booking saved = bookingRepository.findById(booking.id()).orElseThrow();
        assertEquals(BookingStatus.CANCELED, saved.status());
    }

    @Test
    void returnBookingShouldNotNotifyWhenBookingIsCanceled() {
        // Arrange
        User user = createUser();
        Booking booking = bookingService.createBooking(List.of(createEquipment()), user, bookingDate(), dueDate());
        bookingService.cancelBooking(booking.id());
        List<BookingEvent> receivedEvents = new ArrayList<>();
        bookingEventPublisher.addListener(receivedEvents::add);

        // Act
        Executable act = () -> bookingService.returnBooking(booking.id());

        // Assert
        assertThrows(InvalidBookingStateException.class, act);
        assertTrue(receivedEvents.isEmpty());
        assertEquals(1, bookingService.getCompletedBookings(user.getId()).size());
    }

    @Test
    void setBookingStatusBorrowedShouldThrowWhenUserIsMemberEvenIfBookingIsMissing() {
        // Arrange
        User member = createUser(UserRole.MEMBER);
        Booking unknown = new Booking(
                UUID.randomUUID(),
                List.of(UUID.randomUUID()),
                UUID.randomUUID(),
                bookingDate(), dueDate(),
                BookingStatus.PENDING
        );

        // Act
        Executable act = () -> bookingService.setBookingStatusBorrowed(unknown, member);

        // Assert
        assertThrows(NotEnoughPrivilegesException.class, act);
        assertTrue(bookingService.getAll().isEmpty());
    }
}