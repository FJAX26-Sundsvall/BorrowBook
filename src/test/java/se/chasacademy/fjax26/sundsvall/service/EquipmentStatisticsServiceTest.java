package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentStatisticsServiceTest {
    private static final LocalDateTime PERIOD_START = LocalDateTime.of(2026, 10, 1, 0, 0);
    private static final LocalDateTime PERIOD_END = LocalDateTime.of(2026, 10, 31, 23, 59);

    BookingRepository bookingRepository;
    EquipmentService equipmentService;
    CategoryService categoryService;
    ActivityService activityService;
    BookingEventPublisher bookingEventPublisher;
    BookingService bookingService;
    EquipmentStatisticsService statisticsService;
    UUID createdBy = UUID.fromString("00000000-0000-0000-0000-000000000001");
    UUID createdBy2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
    UUID createdBy3 = UUID.fromString("00000000-0000-0000-0000-000000000003");
    UUID userId = UUID.fromString("00000000-0000-0000-0000-00000000000A");
    UUID otherUserId = UUID.fromString("00000000-0000-0000-0000-00000000000B");

    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @BeforeEach
    void setup() {
        bookingRepository = new InMemoryBookingRepository();
        bookingEventPublisher = new BookingEventPublisher();
        activityService = new ActivityService(new InMemoryActivityRepository());
        categoryService = new CategoryService(new InMemoryCategoryRepository(), activityService);
        equipmentService = new EquipmentService(new InMemoryEquipmentRepository(), categoryService, activityService);
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher);
        statisticsService = new EquipmentStatisticsService(bookingService, equipmentService);
        categoryService.createCategory(defaultUser, "SPORT", "Sport", createdBy, null);
        categoryService.createCategory(defaultUser, "TOOL", "Tool", createdBy2, null);
        categoryService.createCategory(defaultUser, "VEHICLE", "Vehicle", createdBy3, null);
    }

    private Equipment createEquipment(String name) {
        return createEquipment(name, "SPORT");
    }

    private Equipment createEquipment(String name, String categoryId) {
        return equipmentService.createEquipment(defaultUser, name, "Test equipment", categoryId, null, null, null, LocalDate.of(1970, 1, 1), 12);
    }

    private Booking saveReturnedBookingForUser(UUID customerId, LocalDateTime dueDate, Equipment... items) {
        List<UUID> itemIds = Arrays.stream(items).map(Equipment::getId).toList();
        return bookingRepository.save(new Booking(
                UUID.randomUUID(),
                itemIds,
                customerId,
                dueDate.minusDays(1),
                dueDate,
                BookingStatus.RETURNED
        ));
    }

    private List<String> namesOf(List<Equipment> equipment) {
        return equipment.stream().map(Equipment::getName).toList();
    }

    private Booking saveBookingWithStatus(BookingStatus status, UUID... itemIds) {
        LocalDateTime bookingDate = LocalDateTime.now();
        return bookingRepository.save(new Booking(
                UUID.randomUUID(),
                List.of(itemIds),
                UUID.randomUUID(),
                bookingDate,
                bookingDate.plusDays(7),
                status
        ));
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

    // ---- getUsageCountByEquipment ----

    @Test
    void shouldNotIncreaseUsageCountWhenBookingIsReturned() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        Booking booking = saveBookingWithStatus(BookingStatus.BORROWED, equipmentId);

        // Act
        long countBeforeReturn = statisticsService.getUsageCountByEquipment().get(equipmentId);
        bookingRepository.save(booking.withStatus(BookingStatus.RETURNED));
        long countAfterReturn = statisticsService.getUsageCountByEquipment().get(equipmentId);

        // Assert
        assertEquals(1L, countBeforeReturn);
        assertEquals(1L, countAfterReturn);
    }

    @Test
    void shouldNotCountPendingOrCanceledBookings() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        saveBookingWithStatus(BookingStatus.PENDING, equipmentId);
        saveBookingWithStatus(BookingStatus.CANCELED, equipmentId);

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
        saveBookingWithStatus(BookingStatus.BORROWED, equipmentId);
        saveBookingWithStatus(BookingStatus.RETURNED, equipmentId);
        saveBookingWithStatus(BookingStatus.BORROWED, equipmentId);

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
        saveBookingWithStatus(BookingStatus.BORROWED, firstEquipmentId);
        saveBookingWithStatus(BookingStatus.RETURNED, firstEquipmentId);
        saveBookingWithStatus(BookingStatus.BORROWED, secondEquipmentId);

        // Act
        Map<UUID, Long> usageCount = statisticsService.getUsageCountByEquipment();

        // Assert
        assertEquals(2L, usageCount.get(firstEquipmentId));
        assertEquals(1L, usageCount.get(secondEquipmentId));
    }

    @Test
    void getUsageCountByEquipmentShouldCountAllItemsInBooking() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");

        saveBookingWithStatus(BookingStatus.BORROWED,
                football.getId(), basketball.getId());

        // Act
        Map<UUID, Long> usageCount =
                statisticsService.getUsageCountByEquipment();

        // Assert
        assertEquals(2, usageCount.size());
        assertEquals(1L, usageCount.get(football.getId()));
        assertEquals(1L, usageCount.get(basketball.getId()));
    }

    // ---- getItemUsageCountByCategory ----

    @Test
    void getItemUsageCountByCategoryShouldCountAllItemsInBooking() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        Equipment hammer = equipmentService.createEquipment(
                defaultUser, "Hammer", "Test equipment", "TOOL", null, null, null,
                LocalDate.of(1970, 1, 1), 12);

        saveBookingWithStatus(BookingStatus.BORROWED,
                football.getId(), basketball.getId(), hammer.getId());

        // Act
        Map<String, Long> categoryCounts = statisticsService.getItemUsageCountByCategory();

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

    // ---- groupEquipmentByUsage ----

    @Test
    void groupEquipmentByUsageShouldReturnEquipmentSortedByUsageCount() {
        // Arrange
        Equipment lessUsed = createEquipment("Boat");
        Equipment mostUsed = createEquipment("Ball");

        saveBookingWithStatus(BookingStatus.BORROWED, mostUsed.getId());
        saveBookingWithStatus(BookingStatus.RETURNED, mostUsed.getId());
        saveBookingWithStatus(BookingStatus.BORROWED, lessUsed.getId());

        // Act
        List<Equipment> sortedEquipmentList = statisticsService.groupEquipmentByUsage(equipmentService.getAll());

        // Assert
        assertEquals(mostUsed.getId(), sortedEquipmentList.get(0).getId());
        assertEquals(lessUsed.getId(), sortedEquipmentList.get(1).getId());
    }

    @Test
    void shouldGetBookingCountByCategory() {
        // Arrange
        Equipment sport1 = equipmentService.createEquipment(defaultUser, "Basketboll", "Rund", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        Equipment sport2 = equipmentService.createEquipment(defaultUser, "Fotboll", "Rund", "SPORT", null, null, null, LocalDate.of(1970, 1, 1), 12);
        Equipment tool1 = equipmentService.createEquipment(defaultUser, "Hammar", "Snabb", "TOOL", null, null, null, LocalDate.of(1970, 1, 1), 12);

        saveBookingWithStatus(BookingStatus.BORROWED, sport1.getId());
        saveBookingWithStatus(BookingStatus.RETURNED, sport1.getId());
        saveBookingWithStatus(BookingStatus.BORROWED, sport2.getId());
        saveBookingWithStatus(BookingStatus.BORROWED, tool1.getId());

        // Act
        Map<String, Long> countByCategory = statisticsService.getItemUsageCountByCategory();

        // Assert
        assertEquals(3L, countByCategory.get("SPORT"));
        assertEquals(1L, countByCategory.get("TOOL"));
        assertNull(countByCategory.get("VEHICLE"));
    }

    @Test
    void groupEquipmentByUsageShouldThrowWhenListIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> statisticsService.groupEquipmentByUsage(null));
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

    @Test
    void findMostBookedItemShouldThrowWhenCountsIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> statisticsService.findMostBookedItem(null));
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
    void findItemsWithNoBookingsShouldThrowWhenCountsIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> statisticsService.findItemsWithNoBookings(null));
    }

    // ---- getBorrowedOrReturnedBookings ----

    @Test
    void getBorrowedOrReturnedBookingsShouldOnlyReturnBorrowedAndReturned() {
        // Arrange
        UUID equipmentId = UUID.randomUUID();
        saveBookingWithStatus(BookingStatus.PENDING, equipmentId);
        Booking borrowed = saveBookingWithStatus(BookingStatus.BORROWED, equipmentId);
        Booking returned = saveBookingWithStatus(BookingStatus.RETURNED, equipmentId);
        saveBookingWithStatus(BookingStatus.CANCELED, equipmentId);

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

    // ---- getUserEquipmentRecommendations ----

    @Test
    void getUserEquipmentRecommendationsShouldRecommendUnborrowedEquipmentInSameCategory() {
        // Arrange
        Equipment football = createEquipment("Football");
        createEquipment("Basketball");
        createEquipment("Hammer", "TOOL");
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(1), football);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertEquals(List.of("Basketball"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldRecommendEquipmentNotBorrowedAgainWithinDays() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        Equipment tennis = createEquipment("Tennis");
        LocalDateTime longAgo = LocalDateTime.now().minusDays(100);
        LocalDateTime recently = LocalDateTime.now().minusDays(1);
        saveReturnedBookingForUser(userId, longAgo, football);
        saveReturnedBookingForUser(userId, recently, basketball);
        saveReturnedBookingForUser(userId, longAgo, tennis);
        saveReturnedBookingForUser(userId, recently, tennis);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertEquals(List.of("Football"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldIncludeEquipmentWithDueDateExactlyAtCutoff() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        LocalDateTime cutoff = LocalDate.now().minusDays(30).atStartOfDay();
        saveReturnedBookingForUser(userId, cutoff, football);
        saveReturnedBookingForUser(userId, cutoff.plusMinutes(1), basketball);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertEquals(List.of("Football"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldLimitSameCategoryRecommendationsToThree() {
        // Arrange
        Equipment football = createEquipment("Football");
        createEquipment("Basketball");
        createEquipment("Tennis");
        createEquipment("Golf");
        createEquipment("Hockey");
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(1), football);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertEquals(3, result.size());
    }

    @Test
    void getUserEquipmentRecommendationsShouldThrowWhenUserIdIsNull() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> statisticsService.getUserEquipmentRecommendations(null, null));
    }

    @Test
    void getUserEquipmentRecommendationsShouldThrowWhenNotBorrowedInDaysIsNegative() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> statisticsService.getUserEquipmentRecommendations(userId, -1));
    }

    @Test
    void getUserEquipmentRecommendationsShouldIgnoreOtherUsersBookings() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment hammer = createEquipment("Hammer", "TOOL");
        createEquipment("Saw", "TOOL");
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(1), football);
        saveReturnedBookingForUser(otherUserId, LocalDateTime.now().minusDays(1), hammer);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getUserEquipmentRecommendationsShouldIgnorePendingAndCanceledBookings() {
        // Arrange
        Equipment football = createEquipment("Football");
        createEquipment("Basketball");
        LocalDateTime bookingDate = LocalDateTime.now().minusDays(2);
        bookingRepository.save(new Booking(UUID.randomUUID(), List.of(football.getId()), userId,
                bookingDate, bookingDate.plusDays(1), BookingStatus.PENDING));
        bookingRepository.save(new Booking(UUID.randomUUID(), List.of(football.getId()), userId,
                bookingDate, bookingDate.plusDays(1), BookingStatus.CANCELED));

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getUserEquipmentRecommendationsShouldNotRecommendRetiredOrMaintenanceEquipment() {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        Equipment tennis = createEquipment("Tennis");
        createEquipment("Golf");
        equipmentService.retireEquipment(defaultUser, basketball.getId());
        equipmentService.markUnderMaintenance(defaultUser, tennis.getId());
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(1), football);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertEquals(List.of("Golf"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldUseRetiredBorrowedEquipmentAsHistory() {
        // Arrange
        Equipment football = createEquipment("Football");
        createEquipment("Basketball");
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(1), football);
        equipmentService.retireEquipment(defaultUser, football.getId());

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, null);

        // Assert
        assertEquals(List.of("Basketball"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldNotDuplicateEquipmentBorrowedSeveralTimesLongAgo() {
        // Arrange
        Equipment football = createEquipment("Football");
        LocalDateTime longAgo = LocalDateTime.now().minusDays(100);
        saveReturnedBookingForUser(userId, longAgo, football);
        saveReturnedBookingForUser(userId, longAgo, football);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertEquals(List.of("Football"), namesOf(result));
    }

    @Test
    void getUserEquipmentRecommendationsShouldLimitNotBorrowedAgainRecommendationsToThree() {
        // Arrange
        LocalDateTime longAgo = LocalDateTime.now().minusDays(100);
        saveReturnedBookingForUser(userId, longAgo, createEquipment("Football"));
        saveReturnedBookingForUser(userId, longAgo, createEquipment("Basketball"));
        saveReturnedBookingForUser(userId, longAgo, createEquipment("Tennis"));
        saveReturnedBookingForUser(userId, longAgo, createEquipment("Golf"));

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertEquals(3, result.size());
    }

    @Test
    void getUserEquipmentRecommendationsShouldCombineBothFilters() {
        // Arrange
        Equipment football = createEquipment("Football");
        createEquipment("Basketball");
        saveReturnedBookingForUser(userId, LocalDateTime.now().minusDays(100), football);

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertEquals(Set.of("Basketball", "Football"), new HashSet<>(namesOf(result)));
        assertEquals(2, result.size());
    }

    @Test
    void getUserEquipmentRecommendationsShouldReturnEmptyListWhenUserHasNoBookings() {
        // Arrange
        createEquipment("Football");

        // Act
        List<Equipment> result = statisticsService.getUserEquipmentRecommendations(userId, 30);

        // Assert
        assertTrue(result.isEmpty());
    }

    // ---- overlapsPeriod ----

    @Test
    void overlapsPeriodShouldHandleBoundaries() {
        // Arrange
        Booking inside = new Booking(UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 10, 10, 0), LocalDateTime.of(2026, 10, 12, 10, 0));
        Booking endsAtStart = new Booking(UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(),
                LocalDateTime.of(2026, 9, 28, 10, 0), PERIOD_START);
        Booking before = new Booking(UUID.randomUUID(), List.of(UUID.randomUUID()), UUID.randomUUID(),
                LocalDateTime.of(2026, 9, 1, 10, 0), LocalDateTime.of(2026, 9, 5, 10, 0));

        // Assert
        assertTrue(EquipmentStatisticsService.overlapsPeriod(inside, PERIOD_START, PERIOD_END));
        assertFalse(EquipmentStatisticsService.overlapsPeriod(endsAtStart, PERIOD_START, PERIOD_END));
        assertFalse(EquipmentStatisticsService.overlapsPeriod(before, PERIOD_START, PERIOD_END));
    }

    // ---- constructor ----

    @Test
    void shouldThrowExceptionWhenEquipmentStatisticsServiceReceivesNullEquipmentService() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> new EquipmentStatisticsService(bookingService, null));
    }

    @Test
    void shouldThrowExceptionWhenEquipmentStatisticsServiceReceivesNullBookingService() {
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> new EquipmentStatisticsService(null, equipmentService));
    }
}

