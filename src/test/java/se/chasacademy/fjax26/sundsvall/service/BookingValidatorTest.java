package se.chasacademy.fjax26.sundsvall.service;

import net.bytebuddy.build.ToStringPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.exceptions.*;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;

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
        // TODO: aktiv bokning + senare datum     → inget undantag
        // TODO: booking(RETURNED)                → BookingConflictException
        // TODO: samma/tidigare datum             → InvalidBookingRequestException
        // TODO: krock med annan bokning på samma item → BookingConflictException
        //       (spara bokning A, spara bokning B direkt efter på samma itemId,
        //        förläng A in i B)
    }

    // =========================================================================
    @Nested
    class ValidateCancel {
        // TODO: PENDING ok | RETURNED, BORROWED  → InvalidBookingStateException
    }

    @Nested
    class ValidateReturn {
        // TODO: BORROWED ok | RETURNED, CANCELED → InvalidBookingStateException
    }

    @Nested
    class ValidateBorrow {
        // TODO: PENDING ok | allt annat          → InvalidBookingStateException
    }
}