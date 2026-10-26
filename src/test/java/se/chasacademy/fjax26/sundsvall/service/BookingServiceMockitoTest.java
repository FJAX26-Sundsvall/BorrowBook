
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class BookingServiceMockitoTest {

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
    void cancelBookingShouldThrowWhenBookingDoesNotExist() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );
        BookingService service = new BookingService(repository, activityService);


        UUID bookingId = UUID.randomUUID();

        when(repository.findById(bookingId))
                .thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelBooking(bookingId)
        );

        verify(repository).findById(bookingId);
        verify(repository, never()).save(any(Booking.class));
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
    void cancelBookingShouldLogActivity() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);

        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );

        BookingService service =
                new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(repository.findById(bookingId))
                .thenReturn(Optional.of(original));

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = service.cancelBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.CANCELED, result.status());

        User admin = new User(
                UUID.randomUUID(),
                "Mr Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                activityService.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.get(0).contains("Booking canceled"));
        assertTrue(activities.get(0).contains(bookingId.toString()));
    }

    @Test
    void returnBookingShouldLogActivity() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);

        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );

        BookingService service =
                new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();

        Booking original = new Booking(
                bookingId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        when(repository.findById(bookingId))
                .thenReturn(Optional.of(original));

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Booking result = service.returnBooking(bookingId);

        // Assert
        assertEquals(BookingStatus.RETURNED, result.status());

        User admin = new User(
                UUID.randomUUID(),
                "Mr Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                activityService.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.get(0).contains("Booking returned"));
        assertTrue(activities.get(0).contains(bookingId.toString()));
    }



}
