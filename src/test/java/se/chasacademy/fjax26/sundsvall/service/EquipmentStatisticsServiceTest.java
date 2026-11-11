package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EquipmentStatisticsServiceTest {
    @Test
    public void shouldNotIncreaseUsageCountWhenBookingIsReturned() {
        //Arrange
        InMemoryBookingRepository repository = new InMemoryBookingRepository();
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(repository, equipmentService);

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
        repository.save(booking);

        long countBeforeReturn = statisticsService
                .getUsageCountByEquipment()
                .get(equipmentId);

        Booking returnedBooking = booking.withStatus(BookingStatus.RETURNED);
        repository.save(returnedBooking);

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
        InMemoryBookingRepository repository = new InMemoryBookingRepository();
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(repository, equipmentService);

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

        repository.save(pendingBooking);
        repository.save(canceledBooking);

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
        InMemoryBookingRepository repository = new InMemoryBookingRepository();
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(repository, equipmentService);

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

        repository.save(firstBooking);
        repository.save(secondBooking);
        repository.save(thirdBooking);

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
        InMemoryBookingRepository repository = new InMemoryBookingRepository();
        InMemoryEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        InMemoryCategoryRepository categoryRepository = new InMemoryCategoryRepository();
        CategoryService categoryService = new CategoryService(categoryRepository);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        EquipmentStatisticsService statisticsService = new EquipmentStatisticsService(repository, equipmentService);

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

        repository.save(firstBooking);
        repository.save(secondBooking);
        repository.save(thirdBooking);

        // Act
        Map<UUID, Long> usageCount =
                statisticsService.getUsageCountByEquipment();

        // Assert
        assertEquals(2L, usageCount.get(firstEquipmentId));
        assertEquals(1L, usageCount.get(secondEquipmentId));
    }
}
