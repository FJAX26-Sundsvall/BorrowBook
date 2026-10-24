
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;


import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final BookingRepository repository = new InMemoryBookingRepository();
    private BookingService createService() {
        return new BookingService(repository);
    }

    private Equipment createEquipment() {
        return new Equipment(
                UUID.randomUUID(),
                "Fotboll",
                "En vanlig fotboll",
                "BALL"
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
        assertEquals(1, service.getAllBookings().size());
    }

    @Test
    void getAllBookingsShouldReturnEmptyListWhenNoBookingsExist() {
        // Arrange
        BookingService service = createService();

        // Act
        var bookings = service.getAllBookings();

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

        Booking saved = service.getAllBookings().get(0);

        // Act
        Booking canceled = service.cancelBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.CANCELED, canceled.status());
        assertEquals(saved.id(), canceled.id());
        assertEquals(BookingStatus.CANCELED,
                service.getAllBookings().get(0).status());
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

        Booking saved = service.getAllBookings().get(0);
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

        Booking saved = service.getAllBookings().get(0);

        // Act
        Booking returned = service.returnBooking(saved.id());

        // Assert
        assertEquals(BookingStatus.RETURNED, returned.status());
        assertEquals(saved.id(), returned.id());
        assertEquals(BookingStatus.RETURNED,
                service.getAllBookings().get(0).status());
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

        Booking saved = service.getAllBookings().get(0);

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
    void getAllBookingsShouldReturnAllSavedBookings() {
        // Arrange
        BookingService service = createService();

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        service.createBooking(
                createEquipment(), createUser(), bookingDate(), dueDate()
        );

        // Act
        var bookings = service.getAllBookings();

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

        Booking original = service.getAllBookings().get(0);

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
        assertThrows(IllegalStateException.class, () -> {
            service.createBooking(createEquipment(), member, bookingDate(), dueDate());
        });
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
        assertEquals(3, service.getAllBookings().size());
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
        service.cancelBooking(service.getAllBookings().get(0).id());

        // Assert
        assertEquals(2, repository.countActiveLoansByCustomerId(member.getId()));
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
        service.returnBooking(service.getAllBookings().get(0).id());

        // Assert
        assertEquals(2, repository.countActiveLoansByCustomerId(member.getId()));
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
        assertEquals(5, service.getAllBookings().size());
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
        assertThrows(IllegalStateException.class, () -> {
            service.createBooking(createEquipment(), leader, bookingDate(), dueDate());
        });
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
        assertEquals(10, service.getAllBookings().size());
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
        assertThrows(IllegalStateException.class, () -> {
            service.createBooking(createEquipment(), admin, bookingDate(), dueDate());
        });
    }

}