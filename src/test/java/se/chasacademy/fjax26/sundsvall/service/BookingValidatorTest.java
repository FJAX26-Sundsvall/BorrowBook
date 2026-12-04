package se.chasacademy.fjax26.sundsvall.service;

import net.bytebuddy.build.ToStringPlugin;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BookingValidatorTest {

    private BookingRepository bookingRepository;
    private BookingValidator validator;

    @BeforeEach
    void setup() {
        bookingRepository = new InMemoryBookingRepository();
        validator = new BookingValidator(bookingRepository);
    }

    // --- Hjälpmetoder ---

    private Equipment availableEquipment() {
        return new Equipment(UUID.randomUUID(), "Football", "A regular football", "SPORT", null, null, null);
    }

    private Equipment bookedEquipment() {
        return availableEquipment().withStatus(EquipmentStatus.BOOKED);
    }

    private User member() {
        return new User(UUID.randomUUID(), "johndoe", "johndoe@example.com", UserRole.MEMBER);
    }

    private LocalDateTime start() {
        return LocalDateTime.of(2026, 10, 20, 10, 0);
    }

    private LocalDateTime end() {
        return LocalDateTime.of(2026, 10, 22, 10, 0);
    }

    // Bygger en bokning i valfri status (sparas INTE)
    private Booking booking(BookingStatus status) {
        return new Booking(UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(),
                start(), end(), status);
    }

    // Sparar en aktiv bokning i repot – för krock- och gränstester
    private Booking saveActiveBooking(UUID customerId, UUID itemId, LocalDateTime from, LocalDateTime to) {
        return bookingRepository.save(
                new Booking(UUID.randomUUID(), List.of(itemId), customerId, from, to, BookingStatus.PENDING));
    }

    // =========================================================================
    @Nested
    class ValidateCreate {

        @Test
        void shouldPassForAvailableEquipmentAndValidDates() {
            // Arrange
            List<Equipment> equipments = List.of(availableEquipment());

            // Act + Assert
            assertDoesNotThrow(() -> validator.validateCreate(equipments, member(), start(), end()));
        }
        @Test
        void shouldThrowForEmptyEquipmentList() {
            // Arrange
            List<Equipment> equipments = List.of();

            // Act + Assert
            assertThrows(InvalidBookingRequestException.class,
                    () -> validator.validateCreate(equipments, member(), start(), end()));
        }

        @Test
        void shouldThrowForBookingDateAfterDueDate() {
            // Arrange
            List<Equipment> equipments = List.of(availableEquipment());

            // Act + Assert
            assertThrows(InvalidBookingRequestException.class,
                    () -> validator.validateCreate(equipments, member(), end(), start()));
        }

        @Test
        void shouldThrowForBookedEquipment() {
            // Arrange
            List<Equipment> equipments = List.of(bookedEquipment());

            // Act + Assert
            assertThrows(EquipmentUnavailableException.class,
                    () -> validator.validateCreate(equipments, member(), start(), end()));
        }

        @Test
        void shouldThrowForMemberWithTooManyActiveBookings() {
            // Arrange
            User user = member();
            UUID itemId = UUID.randomUUID();
            saveActiveBooking(user.getId(), itemId, start(), end());
            saveActiveBooking(user.getId(), UUID.randomUUID(), start().plusDays(1), end().plusDays(1));
            saveActiveBooking(user.getId(), UUID.randomUUID(), start().plusDays(2), end().plusDays(2));

            List<Equipment> equipments = List.of(availableEquipment());

            // Act + Assert
            assertThrows(BookingLimitExceededException.class,
                    () -> validator.validateCreate(equipments, user, start(), end()));
        }
    }

    // =========================================================================
    @Nested
    class ValidateExtend {

        @Test
        void shouldPassForValidExtension() {
            // Arrange
            Booking booking = saveActiveBooking(member().getId(), UUID.randomUUID(), start(), end());
            LocalDateTime extendedDueDate = end().plusDays(1);

            // Act + Assert
            assertDoesNotThrow(() -> validator.validateExtend(booking, extendedDueDate));
        }

        @Test
        void shouldThrownForNonActiveBooking(){
            //Arrange
            Booking booking = booking(BookingStatus.CANCELED);
            LocalDateTime extendedDueDate = end().plusDays(1);

            //Act + Assert
            assertThrows(BookingConflictException.class, () -> validator.validateExtend(booking, extendedDueDate));
        }

        @Test
        void shouldThrowforReturnedBooking(){
            //Arrange
            Booking booking = booking(BookingStatus.RETURNED);
            LocalDateTime extendedDueDate = end().plusDays(1);

            //Act + Assert
            assertThrows(BookingConflictException.class, () -> validator.validateExtend(booking, extendedDueDate));
        }

        @Test
        void shouldThrowForExtendedDueDateNotAfterCurrentDueDate(){
            //Arrange
            Booking booking = saveActiveBooking(member().getId(), UUID.randomUUID(), start(), end());
            LocalDateTime extendedDueDate = end().minusDays(1);

            //Act + Assert
            assertThrows(InvalidBookingRequestException.class, () -> validator.validateExtend(booking, extendedDueDate));
        }

        @Test
        void shouldThrowForExtendingIntoAnotherActiveBooking(){
            //Arrange
            UUID itemId = UUID.randomUUID();
            Booking bookingA = saveActiveBooking(member().getId(), itemId, start(), end());
            Booking bookingB = saveActiveBooking(member().getId(), itemId, end().plusDays(1), end().plusDays(3));
            LocalDateTime extendedDueDate = end().plusDays(2);

            //Act + Assert
            assertThrows(BookingConflictException.class, () -> validator.validateExtend(bookingA, extendedDueDate));
        }
    }

    // =========================================================================
    @Nested
    class ValidateCancel {

        @Test
        void shouldPassForPendingBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.PENDING);

            // Act + Assert
            assertDoesNotThrow(() -> validator.validateCancel(booking));
        }

        @Test
        void shouldFailForBorrowedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.BORROWED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateCancel(booking));
        }

        @Test
        void shouldFailForReturnedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.RETURNED);

            //Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateCancel(booking));
        }
    }

    @Nested
    class ValidateReturn {

        @Test
        void shouldPassForBorrowedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.BORROWED);

            // Act + Assert
            assertDoesNotThrow(() -> validator.validateReturn(booking));
        }

        @Test
        void shouldFailForReturnedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.RETURNED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateReturn(booking));
        }

        @Test
        void shouldFailForCanceledBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.CANCELED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateReturn(booking));
        }
    }

    @Nested
    class ValidateBorrow {

        @Test
        void shouldPassForPendingBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.PENDING);

            // Act + Assert
            assertDoesNotThrow(() -> validator.validateBorrow(booking));
        }

        @Test
        void shouldFailForBorrowedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.BORROWED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateBorrow(booking));
        }

        @Test
        void shouldFailForReturnedBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.RETURNED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateBorrow(booking));
        }

        @Test
        void shouldFailForCanceledBooking() {
            // Arrange
            Booking booking = booking(BookingStatus.CANCELED);

            // Act + Assert
            assertThrows(InvalidBookingStateException.class, () -> validator.validateBorrow(booking));
        }
    }
}