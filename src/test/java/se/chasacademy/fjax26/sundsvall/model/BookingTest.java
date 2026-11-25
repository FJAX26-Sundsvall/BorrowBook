package se.chasacademy.fjax26.sundsvall.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BookingTest {

    private UUID bookingId;
    private UUID customerId;
    private UUID itemId1;
    private UUID itemId2;
    private LocalDateTime bookingDate;
    private LocalDateTime dueDate;

    @BeforeEach
    void setUp() {
        bookingId = UUID.randomUUID();
        customerId = UUID.randomUUID();
        itemId1 = UUID.randomUUID();
        itemId2 = UUID.randomUUID();
        bookingDate = LocalDateTime.now();
        dueDate = bookingDate.plusDays(7);
    }

    @Test
    void bookingShouldContainMultipleItems() {
        // Arrange
        List<UUID> itemIds = List.of(itemId1, itemId2);
        // Act
        Booking booking = new Booking(
                bookingId,
                itemIds,
                customerId,
                bookingDate,
                dueDate
        );
        // Assert
        assertEquals(itemIds, booking.itemIds());
    }

    @Test
    void bookingShouldRejectDuplicateItems() {
        // Arrange
        List<UUID> itemIds = List.of(itemId1, itemId1);
        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Booking(
                        bookingId,
                        itemIds,
                        customerId,
                        bookingDate,
                        dueDate
                )
        );

        // Assert
        assertEquals(
                "Booking cannot contain duplicate items",
                exception.getMessage()
        );
    }

    @Test
    void bookingShouldRejectEmptyItemList() {
        // Arrange
        List<UUID> itemIds = List.of();

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Booking(
                        bookingId,
                        itemIds,
                        customerId,
                        bookingDate,
                        dueDate
                )
        );

        // Assert
        assertEquals(
                "Booking must contain at least one item",
                exception.getMessage()
        );
    }

    @Test
    void bookingShouldNotBeAffectedByChangesToOriginalItemIdsList() {
        //Arrange
        List<UUID> itemIds = new ArrayList<>(List.of(itemId1, itemId2));
        Booking booking = new Booking(
                bookingId,
                itemIds,
                customerId,
                bookingDate,
                dueDate
        );
        //Act
        itemIds.clear();
        //Assert
        assertEquals(List.of(itemId1, itemId2), booking.itemIds());
    }

    @Test
    void bookingItemIdsShouldBeUnmodifiable() {
        // Arrange
        List<UUID> itemIds = new ArrayList<>(List.of(itemId1, itemId2));
        Booking booking = new Booking(
                bookingId,
                itemIds,
                customerId,
                bookingDate,
                dueDate
        );
        // Act
        // Assert
        assertThrows(UnsupportedOperationException.class,
                () -> booking.itemIds().clear());
    }

    @Test
    void withStatusShouldNotModifyOriginalBooking() {
        // Arrange
        List<UUID> itemIds = List.of(itemId1, itemId2);
        Booking booking = new Booking(
                bookingId,
                itemIds,
                customerId,
                bookingDate,
                dueDate
        );
        // Act
        Booking result = booking.withStatus(BookingStatus.RETURNED);
        // Assert
        assertEquals(BookingStatus.PENDING, booking.status());
        assertEquals(BookingStatus.RETURNED, result.status());
        assertNotSame(booking, result);
        assertEquals(booking.id(), result.id());
        assertEquals(booking.itemIds(), result.itemIds());
        assertEquals(booking.customerId(), result.customerId());
        assertEquals(booking.bookingDate(), result.bookingDate());
        assertEquals(booking.dueDate(), result.dueDate());

    }


}