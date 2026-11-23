package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @BeforeEach
    void setup() {
        bookingRepository = new InMemoryBookingRepository();
        activityService = new ActivityService(new InMemoryActivityRepository());
        categoryService = new CategoryService(new InMemoryCategoryRepository(), activityService);
        equipmentService = new EquipmentService(new InMemoryEquipmentRepository(), categoryService, activityService);
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
        statisticsService = new EquipmentStatisticsService(bookingRepository, equipmentService);
        Category sport = new Category("SPORT", "Sport", createdBy, null);
        Category tool = new Category("TOOL", "Tool", createdBy2, null);
        categoryService.createCategory(defaultUser, "SPORT", "Sport", createdBy, null);
        categoryService.createCategory(defaultUser, "TOOL", "Tool", createdBy2, null);
        categoryService.createCategory(defaultUser, "VEHICLE", "Vehicle", createdBy3, null);
    }

    @Test
    public void shouldNotIncreaseUsageCountWhenBookingIsReturned() {
        //Arrange
        UUID equipmentId = UUID.randomUUID();

        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(equipmentId),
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
                List.of(equipmentId),
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.PENDING
        );

        Booking canceledBooking = new Booking(
                UUID.randomUUID(),
                List.of(equipmentId),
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
                List.of(equipmentId),
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        Booking secondBooking = new Booking(
                UUID.randomUUID(),
                List.of(equipmentId),
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.RETURNED
        );

        Booking thirdBooking = new Booking(
                UUID.randomUUID(),
                List.of(equipmentId),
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
                List.of(firstEquipmentId),
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.BORROWED
        );

        Booking secondBooking = new Booking(
                UUID.randomUUID(),
                List.of(firstEquipmentId),
                customerId,
                bookingDate,
                dueDate,
                BookingStatus.RETURNED
        );

        Booking thirdBooking = new Booking(
                UUID.randomUUID(),
                List.of(secondEquipmentId),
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
    void getUsageCountByEquipmentShouldCountAllItemsInBooking() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");

        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(football.getId(), basketball.getId()),
                UUID.randomUUID(),
                PERIOD_START,
                PERIOD_END,
                BookingStatus.BORROWED
        );

        bookingRepository.save(booking);

        // Act
        Map<UUID, Long> usageCount =
                statisticsService.getUsageCountByEquipment();

        // Assert
        assertEquals(2, usageCount.size());
        assertEquals(1L, usageCount.get(football.getId()));
        assertEquals(1L, usageCount.get(basketball.getId()));
    }

    @Test
    void getBookingsCountByCategoryShouldCountAllItemsInBooking() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        Equipment hammer = equipmentService.createEquipment(
                defaultUser, "Hammer", "Test equipment", "TOOL", null, null, null
        );

        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(football.getId(), basketball.getId(), hammer.getId()),
                UUID.randomUUID(),
                PERIOD_START,
                PERIOD_END,
                BookingStatus.BORROWED
        );

        bookingRepository.save(booking);

        // Act
        Map<String, Long> categoryCounts =
                statisticsService.getItemUsageCountByCategory();

        // Assert
        assertEquals(2, categoryCounts.size());
        assertEquals(2L, categoryCounts.get("SPORT"));
        assertEquals(1L, categoryCounts.get("TOOL"));
    }

    @Test
    void countBookingsPerItemShouldCountAllItemsInBooking() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");

        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(football.getId(), basketball.getId()),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 10, 10, 0),
                LocalDateTime.of(2026, 10, 12, 10, 0),
                BookingStatus.BORROWED
        );

        bookingRepository.save(booking);

        // Act
        Map<UUID, Long> counts = countsInPeriod();

        // Assert
        assertEquals(2, counts.size());
        assertEquals(1L, counts.get(football.getId()));
        assertEquals(1L, counts.get(basketball.getId()));
    }

    @Test
    void groupEquipmentByUsageShouldReturnEquipmentSortedByUsageCount() {
        // Arrange
        Equipment lessUsed = equipmentService.createEquipment(defaultUser, "Basketboll", "Rund", "SPORT", null, null, null);
        Equipment mostUsed = equipmentService.createEquipment(defaultUser, "Fotboll", "Rund", "SPORT", null, null, null);
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking booking1 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(mostUsed.getId()), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking2 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(mostUsed.getId()), customerId, bookingDate, dueDate, BookingStatus.RETURNED));
        Booking booking3 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(lessUsed.getId()), customerId, bookingDate, dueDate, BookingStatus.BORROWED));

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
        Equipment sport1 = equipmentService.createEquipment(defaultUser, "Basketboll", "Rund", "SPORT", null, null, null);
        Equipment sport2 = equipmentService.createEquipment(defaultUser, "Fotboll", "Rund", "SPORT", null, null, null);
        Equipment tool1 = equipmentService.createEquipment(defaultUser, "Hammar", "Snabb", "TOOL", null, null, null);
        UUID customerId = UUID.randomUUID();

        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking booking1 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(sport1.getId()), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking2 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(sport1.getId()), customerId, bookingDate, dueDate, BookingStatus.RETURNED));
        Booking booking3 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(sport2.getId()), customerId, bookingDate, dueDate, BookingStatus.BORROWED));
        Booking booking4 = bookingRepository.save(new Booking(UUID.randomUUID(), List.of(tool1.getId()), customerId, bookingDate, dueDate, BookingStatus.BORROWED));


        bookingRepository.save(booking1);
        bookingRepository.save(booking2);
        bookingRepository.save(booking3);
        bookingRepository.save(booking4);

        // Act
        Map<String, Long> bookingsCountByCategory = statisticsService.getItemUsageCountByCategory();

        // Assert
        assertEquals(3L, bookingsCountByCategory.get("SPORT"));
        assertEquals(1L, bookingsCountByCategory.get("TOOL"));
        assertNull(bookingsCountByCategory.get("VEHICLE"));
    }

    /// --------------------------------------------------------------------------------------------
    /// Equipment usage statistics (countBookingsPerItem, findMostBookedItem, findItemsWithNoBookings)

    private static final LocalDateTime PERIOD_START = LocalDateTime.of(2026, 10, 1, 0, 0);
    private static final LocalDateTime PERIOD_END = LocalDateTime.of(2026, 10, 31, 23, 59);

    private Equipment createEquipment(String name) {
        return equipmentService.createEquipment(defaultUser, name, "Test equipment", "SPORT", null, null, null);
    }

    private Booking saveBooking(Equipment equipment, LocalDateTime start, LocalDateTime end) {
        return bookingRepository.save(
                new Booking(UUID.randomUUID(), List.of(equipment.getId()), UUID.randomUUID(), start, end));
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
        return statisticsService.countBookingsPerItem(PERIOD_START, PERIOD_END);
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
                () -> statisticsService.countBookingsPerItem(PERIOD_END, PERIOD_START));
    }

    @Test
    void countBookingsPerItemShouldThrowWhenPeriodIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> statisticsService.countBookingsPerItem(null, PERIOD_END));
        assertThrows(NullPointerException.class,
                () -> statisticsService.countBookingsPerItem(PERIOD_START, null));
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
        Optional<Equipment> result = statisticsService.findMostBookedItem(countsInPeriod());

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
        Optional<Equipment> result = statisticsService.findMostBookedItem(countsInPeriod());

        // Assert
        assertEquals(ball.getId(), result.orElseThrow().getId());
    }

    @Test
    void findMostBookedItemShouldReturnEmptyWhenNoBookingsInPeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBookingBeforePeriod(ball);

        // Act
        Optional<Equipment> result = statisticsService.findMostBookedItem(countsInPeriod());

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
        Optional<Equipment> result = statisticsService.findMostBookedItem(countsInPeriod());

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
        List<Equipment> result = statisticsService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertEquals(List.of("Kayak", "Tent"), result.stream().map(Equipment::getName).toList());
    }

    @Test
    void findItemsWithNoBookingsShouldIncludeEquipmentOnlyBookedOutsidePeriod() {
        // Arrange
        Equipment ball = createEquipment("Ball");
        saveBookingBeforePeriod(ball);

        // Act
        List<Equipment> result = statisticsService.findItemsWithNoBookings(countsInPeriod());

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
        List<Equipment> result = statisticsService.findItemsWithNoBookings(countsInPeriod());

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
        List<Equipment> result = statisticsService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void findItemsWithNoBookingsShouldReturnEmptyListWhenNoEquipmentExists() {
        // Act
        List<Equipment> result = statisticsService.findItemsWithNoBookings(countsInPeriod());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getBorrowedOrReturnedBookingsShouldOnlyReturnBorrowedAndReturned() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        LocalDateTime bookingDate = LocalDateTime.now();
        LocalDateTime dueDate = bookingDate.plusDays(7);

        Booking pending = new Booking(UUID.randomUUID(), List.of(equipmentId), customerId, bookingDate, dueDate, BookingStatus.PENDING);
        Booking borrowed = new Booking(UUID.randomUUID(), List.of(equipmentId), customerId, bookingDate, dueDate, BookingStatus.BORROWED);
        Booking returned = new Booking(UUID.randomUUID(), List.of(equipmentId), customerId, bookingDate, dueDate, BookingStatus.RETURNED);
        Booking canceled = new Booking(UUID.randomUUID(), List.of(equipmentId), customerId, bookingDate, dueDate, BookingStatus.CANCELED);

        bookingRepository.save(pending);
        bookingRepository.save(borrowed);
        bookingRepository.save(returned);
        bookingRepository.save(canceled);

        // Act
        Set<UUID> resultIds = statisticsService.getBorrowedOrReturnedBookings()
                .stream()
                .map(Booking::id)
                .collect(Collectors.toSet());

        // Assert
        assertEquals(Set.of(borrowed.id(), returned.id()), resultIds);
    }

    @Test
    void getBorrowedOrReturnedBookingsShouldReturnEmptyListWhenNoBookingsExist() {
        // Act
        List<Booking> result = statisticsService.getBorrowedOrReturnedBookings();

        // Assert
        assertTrue(result.isEmpty());
    }
}
