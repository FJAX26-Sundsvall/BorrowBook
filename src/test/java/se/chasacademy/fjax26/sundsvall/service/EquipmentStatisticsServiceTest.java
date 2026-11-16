package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EquipmentStatisticsServiceTest {

    BookingRepository bookingRepository;
    EquipmentService equipmentService;
    BookingService bookingService;
    CategoryService categoryService;
    ActivityService activityService;
    EquipmentStatisticsService statisticsService;
    UUID createdBy = UUID.fromString("00000000-0000-0000-0000-000000000001");
    UUID createdBy2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
    UUID createdBy3 = UUID.fromString("00000000-0000-0000-0000-000000000003");
    Clock clock = Clock.fixed(Instant.now(), ZoneId.systemDefault());
    BookingEventPublisher bookingEventPublisher;

    @BeforeEach
    void setup() {
        bookingRepository = new InMemoryBookingRepository();
        categoryService = new CategoryService(new InMemoryCategoryRepository());
        equipmentService = new EquipmentService(new InMemoryEquipmentRepository(), categoryService);
        activityService = new ActivityService(new InMemoryActivityRepository());
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
        statisticsService = new EquipmentStatisticsService(bookingRepository, equipmentService);
        Category sport = new Category("SPORT", "Sport", createdBy, null);
        Category tool = new Category("TOOL", "Tool", createdBy2, null);
        categoryService.createCategory("SPORT", "Sport", createdBy, null);
        categoryService.createCategory("TOOL", "Tool", createdBy2, null);
        categoryService.createCategory("VEHICLE", "Vehicle", createdBy3, null);
    }

    @Test
    public void shouldNotIncreaseUsageCountWhenBookingIsReturned() {
        //Arrange
        UUID equipmentId = UUID.randomUUID();

        Booking booking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                UUID.randomUUID(),
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7),
                BookingStatus.BORROWED
        );
        //Act
        bookingRepository.save(booking);

        long countBeforeReturn = statisticsService
                .getUsageCountByEquipment()
                .get(equipmentId);

        Booking returnedBooking = booking.withStatus(BookingStatus.RETURNED);
        bookingRepository.save(returnedBooking);

        long countAfterReturn = statisticsService
                .getUsageCountByEquipment()
                .get(equipmentId);

        // Assert
        assertEquals(1L, countBeforeReturn);
        assertEquals(1L, countAfterReturn);
    }

    @Test
    void shouldNotCountPendingOrCanceledBookings() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking pendingBooking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.PENDING
        );

        Booking canceledBooking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.CANCELED
        );

        bookingRepository.save(pendingBooking);
        bookingRepository.save(canceledBooking);

        // Act
        long usageCount = statisticsService
                .getUsageCountByEquipment()
                .getOrDefault(equipmentId, 0L);
        // Assert
        assertEquals(0L, usageCount);
    }

    @Test
    void shouldCountMultipleBookingsForSameEquipment() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking firstBooking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        Booking secondBooking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.RETURNED
        );

        Booking thirdBooking = new Booking(
                UUID.randomUUID(),
                equipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        bookingRepository.save(firstBooking);
        bookingRepository.save(secondBooking);
        bookingRepository.save(thirdBooking);

        // Act
        long usageCount = statisticsService
                .getUsageCountByEquipment()
                .getOrDefault(equipmentId, 0L);
        // Assert
        assertEquals(3L, usageCount);
    }

    @Test
    void shouldCountUsageSeparatelyForDifferentEquipment() {
        // Arrange
        UUID firstEquipmentId = UUID.randomUUID();
        UUID secondEquipmentId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking firstBooking = new Booking(
                UUID.randomUUID(),
                firstEquipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        Booking secondBooking = new Booking(
                UUID.randomUUID(),
                firstEquipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.RETURNED
        );

        Booking thirdBooking = new Booking(
                UUID.randomUUID(),
                secondEquipmentId,
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        bookingRepository.save(firstBooking);
        bookingRepository.save(secondBooking);
        bookingRepository.save(thirdBooking);

        // Act
        Map<UUID, Long> usageCount =
                statisticsService.getUsageCountByEquipment();

        // Assert
        assertEquals(2L, usageCount.get(firstEquipmentId));
        assertEquals(1L, usageCount.get(secondEquipmentId));
    }

    @Test
    void groupEquipmentByUsageShouldReturnEquipmentSortedByUsageCount() {
        // Arrange
        Equipment lessUsed = equipmentService.createEquipment("Basketboll", "Rund", "SPORT", null, null, null);
        Equipment mostUsed = equipmentService.createEquipment("Fotboll", "Rund", "SPORT", null, null, null);
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking booking1 = bookingRepository.save(new Booking(UUID.randomUUID(), mostUsed.getId(), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking2 = bookingRepository.save(new Booking(UUID.randomUUID(), mostUsed.getId(), customerId, bookingDate, dueDate, BookingStatus.RETURNED));
        Booking booking3 = bookingRepository.save(new Booking(UUID.randomUUID(), lessUsed.getId(), customerId, bookingDate, dueDate, BookingStatus.BORROWED));

        bookingRepository.save(booking1);
        bookingRepository.save(booking2);
        bookingRepository.save(booking3);

        // Act
        List<Equipment> sortedEquipmentList = statisticsService.groupEquipmentByUsage(equipmentService.getAll());

        // Assert
        assertEquals(mostUsed.getId(), sortedEquipmentList.get(0).getId());
        assertEquals(lessUsed.getId(), sortedEquipmentList.get(1).getId());
    }

    @Test
    void shouldGetBookingCountByCategory() {
        // Arrange
        Equipment sport1 = equipmentService.createEquipment("Basketboll", "Rund", "SPORT", null, null, null);
        Equipment sport2 = equipmentService.createEquipment("Fotboll", "Rund", "SPORT", null, null, null);
        Equipment tool1 = equipmentService.createEquipment("Hammar", "Snabb", "TOOL", null, null, null);
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking booking1 = bookingRepository.save(new Booking(UUID.randomUUID(), sport1.getId(), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking2 = bookingRepository.save(new Booking(UUID.randomUUID(), sport1.getId(), customerId, bookingDate, dueDate, BookingStatus.RETURNED));
        Booking booking3 = bookingRepository.save(new Booking(UUID.randomUUID(), sport2.getId(), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking4 = bookingRepository.save(new Booking(UUID.randomUUID(), tool1.getId(), customerId, bookingDate, dueDate, BookingStatus.BORROWED));


        bookingRepository.save(booking1);
        bookingRepository.save(booking2);
        bookingRepository.save(booking3);
        bookingRepository.save(booking4);

        // Act
        Map<String, Long> bookingsCountByCategory = statisticsService.getBookingsCountByCategory();

        // Assert
        assertEquals(3L, bookingsCountByCategory.get("SPORT"));
        assertEquals(1L, bookingsCountByCategory.get("TOOL"));
        assertNull(bookingsCountByCategory.get("VEHICLE"));
    }

}
