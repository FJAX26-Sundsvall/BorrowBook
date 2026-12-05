package se.chasacademy.fjax26.sundsvall.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentNotFoundException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesConcurrencyTest {

    private static final int THREAD_COUNT = 10;
    private static final int OPERATIONS_PER_THREAD = 50;
    private static final int TOTAL_OPERATIONS = THREAD_COUNT * OPERATIONS_PER_THREAD;
    private static final String TEST_CATEGORY_ID = "TEST-CAT";

    private InMemoryCategoryRepository categoryRepository;
    private InMemoryEquipmentRepository equipmentRepository;
    private InMemoryUserRepository userRepository;
    private InMemoryActivityRepository activityRepository;
    private InMemoryBookingRepository bookingRepository;

    private CategoryService categoryService;
    private EquipmentService equipmentService;
    private UserService userService;
    private ActivityService activityService;
    private BookingService bookingService;

    private User adminUser;

    @BeforeEach
    void setUp() {
        categoryRepository = new InMemoryCategoryRepository();
        equipmentRepository = new InMemoryEquipmentRepository();
        userRepository = new InMemoryUserRepository();
        activityRepository = new InMemoryActivityRepository();
        bookingRepository = new InMemoryBookingRepository();

        activityService = new ActivityService(activityRepository);
        categoryService = new CategoryService(categoryRepository, activityService);
        equipmentService = new EquipmentService(equipmentRepository, categoryService, activityService);
        userService = new UserService(userRepository, equipmentService, activityService);
        bookingService = new BookingService(
                bookingRepository,
                activityService,
                equipmentService,
                new BookingEventPublisher()
        );

        adminUser = new User(UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN);
        categoryService.createCategory(adminUser, TEST_CATEGORY_ID, "Test Category", UUID.randomUUID(), List.of());
    }

    @Test
    void categoryService_shouldHandleConcurrentCategoryOperations() throws Exception {
        int initialCount = categoryService.getAll().size();

        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                String id = "CAT-" + threadIndex + "-" + i;
                categoryService.createCategory(adminUser, id, "Category " + id, adminUser.getId(), List.of());

                assertNotNull(categoryService.getCategoryById(id));
                assertFalse(categoryService.getAll().isEmpty());
                assertEquals(1, categoryService.getCategoryByDisplayName("Category " + id).size());
            }
        });

        assertEquals(initialCount + TOTAL_OPERATIONS, categoryService.getAll().size());

        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                String id = "CAT-" + threadIndex + "-" + i;
                categoryService.removeCategory(adminUser, id);
                assertFalse(categoryRepository.existsById(id));
            }
        });

        assertEquals(initialCount, categoryService.getAll().size());
    }

    @Test
    void equipmentService_shouldHandleConcurrentCreateSearchAndDelete() throws Exception {
        List<UUID> createdIds = new CopyOnWriteArrayList<>();

        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                String name = "Drill-" + threadIndex + "-" + i;
                Equipment created = equipmentService.createEquipment(
                        adminUser,
                        name,
                        "Concurrent test equipment",
                        TEST_CATEGORY_ID,
                        "Makita",
                        "Ahlsell",
                        Map.of(),
                        LocalDate.of(1970, 1, 1), 12);
                createdIds.add(created.getId());

                assertEquals(name, equipmentService.getEquipmentById(created.getId()).getName());
                assertFalse(equipmentService.getAll().isEmpty());
                assertFalse(equipmentService.getEquipmentByName(name).isEmpty());
            }
        });

        assertEquals(TOTAL_OPERATIONS, equipmentService.getAll().size());

        runConcurrently(THREAD_COUNT, threadIndex -> {
            int start = threadIndex * OPERATIONS_PER_THREAD;
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                UUID id = createdIds.get(start + i);
                equipmentService.removeEquipment(adminUser, id);
                assertThrows(EquipmentNotFoundException.class, () ->
                        equipmentService.getEquipmentById(id));
            }
        });

        assertTrue(equipmentService.getAll().isEmpty());
    }

    @Test
    void userService_shouldHandleConcurrentCreateAndLookups() throws Exception {
        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                String email = "member-" + threadIndex + "-" + i + "@example.com";
                userService.createUser(adminUser, "Member " + threadIndex + "-" + i, email, UserRole.MEMBER);

                User found = userService.findUserByEmail(email).orElseThrow();
                assertEquals(found.getId(), userService.getUserById(found.getId()).getId());
                assertFalse(userService.getAll().isEmpty());
            }
        });

        assertEquals(TOTAL_OPERATIONS, userService.getAll().size());
    }

    @Test
    void activityService_shouldHandleConcurrentLoggingAndAdminReads() throws Exception {
        int initialCount = activityRepository.findAll().size();
        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                Activity logged = activityService.logActivity(
                        adminUser.getId(),
                        ActivityType.BOOKING_CREATED,
                        "Thread " + threadIndex + " op " + i
                );

                assertTrue(activityRepository.findById(logged.id()).isPresent());
                assertFalse(activityService.getFormattedActivities(adminUser).isEmpty());
            }
        });

        assertEquals(initialCount + TOTAL_OPERATIONS, activityRepository.findAll().size());
    }

    @Test
    void bookingService_shouldHandleConcurrentBookingsAndStateTransitionsAcrossRepos() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        int initialCount = activityRepository.findAll().size();

        runConcurrently(THREAD_COUNT, threadIndex -> {
            for (int i = 0; i < OPERATIONS_PER_THREAD; i++) {
                String email = "booker-" + threadIndex + "-" + i + "@example.com";
                userService.createUser(adminUser, "Booker " + threadIndex + "-" + i, email, UserRole.MEMBER);
                User user = userService.findUserByEmail(email).orElseThrow();

                Equipment equipment = equipmentService.createEquipment(
                        adminUser,
                        "Item-" + threadIndex + "-" + i,
                        "Booking test item",
                        TEST_CATEGORY_ID,
                        "Bosch",
                        "Biltema",
                        Map.of(),
                        LocalDate.of(1970, 1, 1), 12);

                Booking booking = bookingService.createBooking(
                        adminUser,
                        List.of(equipment),
                        user,
                        now,
                        now.plusDays(3)
                );

                // Samtidiga läs- och filtreringsanrop mot InMemoryBookingRepository
                assertTrue(bookingRepository.existsById(booking.id()));
                assertEquals(booking, bookingService.findActiveBookingById(booking.id()));
                assertEquals(1, bookingService.getActiveBookings(user.getId()).size());
                assertFalse(bookingService.getAll().isEmpty());
                assertFalse(bookingService.getAllActiveBookings().isEmpty());

                // Växla mellan avbokning och återlämning för att testa uppdateringar i alla tre repos
                if (i % 2 == 0) {
                    bookingService.cancelBooking(adminUser, booking.id());
                } else {
                    bookingService.returnBooking(adminUser, booking.id());
                }

                assertTrue(bookingService.getActiveBookings(user.getId()).isEmpty());
                assertEquals(1, bookingService.getCompletedBookings(user.getId()).size());
            }
        });

        assertEquals(TOTAL_OPERATIONS, bookingService.getAll().size());
        assertTrue(bookingService.getAllActiveBookings().isEmpty());
        assertEquals(TOTAL_OPERATIONS, equipmentService.getAll().size());
        assertEquals(initialCount + TOTAL_OPERATIONS * 6, activityRepository.findAll().size());
    }

    // --- Hjälpmetod för synkroniserad trådstart ---

    @FunctionalInterface
    private interface IndexedTask {
        void run(int threadIndex) throws Exception;
    }

    private void runConcurrently(int threadCount, IndexedTask task) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            final int threadIndex = t;
            futures.add(executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await();
                task.run(threadIndex);
                return null;
            }));
        }

        assertTrue(readyLatch.await(5, TimeUnit.SECONDS));
        startLatch.countDown();

        try {
            for (Future<?> future : futures) {
                future.get(15, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }
}