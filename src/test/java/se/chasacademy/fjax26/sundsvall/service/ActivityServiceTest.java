
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.*;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActivityServiceTest {
    UUID defaultID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    User defaultUser = new User(defaultID, "DefaultUser", "DemoContact@demo.demo", UserRole.ADMIN);

    @Test
    void logActivityShouldSaveActivity() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        Activity result = service.logActivity(
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "A booking was created"
        );

        assertNotNull(result);
        assertEquals(ActivityType.BOOKING_CREATED, result.type());
        assertEquals("A booking was created", result.description());
        assertEquals(1L, result.id());
        assertNotNull(result.timestamp());



        assertEquals(
                1,
                service.getFormattedActivities(admin).size()
        );
    }

    @Test
    void createBookingShouldLogActivity() {
        // Arrange
        Clock clock = Clock.systemUTC();
        BookingRepository mockBookingRepo = mock(BookingRepository.class);
        EquipmentService mockEquipmentService = mock(EquipmentService.class);
        ActivityService mockActivityService = mock(ActivityService.class);
        BookingEventPublisher bookingEventPublisher = new BookingEventPublisher();

        BookingService bookingService = new BookingService(
                mockBookingRepo,
                mockActivityService,
                mockEquipmentService,
                bookingEventPublisher,
                clock
        );

        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking booking = new Booking(
                defaultID,
                List.of(itemId),
                customerId,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7)
        );

        when(mockBookingRepo.generateRandomId()).thenReturn(booking.id());
        when(mockBookingRepo.save(any(Booking.class))).thenReturn(booking);

        Equipment equipment = mock(Equipment.class);
        User user = mock(User.class);
        User performedBy = mock(User.class);

        when(equipment.getId()).thenReturn(itemId);
        when(equipment.isAvailable()).thenReturn(true);
        when(equipment.getName()).thenReturn("Football");

        when(mockEquipmentService.getEquipmentById(itemId))
                .thenReturn(equipment);

        when(user.getId()).thenReturn(customerId);
        when(user.getRole()).thenReturn(UserRole.MEMBER);

        when(performedBy.getId()).thenReturn(defaultID);

        // Act
        Booking result = bookingService.createBooking(
                defaultUser,
                List.of(equipment),
                user,
                booking.bookingDate(),
                booking.dueDate()
        );

        // Assert
        assertEquals(booking.id(), result.id());

        verify(mockActivityService).logActivity(
                eq(performedBy.getId()),
                eq(ActivityType.BOOKING_CREATED),
                argThat(desc ->
                        desc.contains("A booking was created")
                                && desc.contains(booking.id().toString()))
        );
    }

    @Test
    void getLatestActivitiesShouldReturnNewestFirst() {
        ActivityRepository repository = new InMemoryActivityRepository();

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        repository.save(new Activity(
                1L,
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "First booking",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        repository.save(new Activity(
                2L,
                admin.getId(),
                ActivityType.BOOKING_CANCELED,
                "Second booking",
                LocalDateTime.of(2026, 1, 1, 11, 0)
        ));

        repository.save(new Activity(
                3L,
                admin.getId(),
                ActivityType.BOOKING_RETURNED,
                "Third booking",
                LocalDateTime.of(2026, 1, 1, 12, 0)
        ));

        ActivityService service = new ActivityService(repository);



        List<String> activities =
                service.getFormattedActivities(admin);

        assertEquals(3, activities.size());
        assertTrue(activities.get(0).contains("BOOKING_RETURNED"));
        assertTrue(activities.get(1).contains("BOOKING_CANCELED"));
        assertTrue(activities.get(2).contains("BOOKING_CREATED"));
    }

    @Test
    void getAllActivitiesShouldReturnAllSavedActivities() {
        ActivityRepository repository = new InMemoryActivityRepository();

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        repository.save(new Activity(
                1L,
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "First booking",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        repository.save(new Activity(
                2L,
                admin.getId(),
                ActivityType.BOOKING_CANCELED,
                "Second booking",
                LocalDateTime.of(2026, 1, 1, 11, 0)
        ));

        ActivityService service = new ActivityService(repository);

        List<String> activities =
                service.getFormattedActivities(admin);

        assertEquals(2, activities.size());
        assertTrue(activities.get(0).contains("BOOKING_CANCELED"));
        assertTrue(activities.get(1).contains("BOOKING_CREATED"));
    }

    @Test
    void getFormattedActivitiesShouldReturnReadableText() {
        ActivityRepository repository = new InMemoryActivityRepository();

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        repository.save(new Activity(
                1L,
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "Booking with ID 123",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        ActivityService service = new ActivityService(repository);

        List<String> activities =
                service.getFormattedActivities(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.getFirst().contains("BOOKING_CREATED"));
        assertTrue(activities.getFirst().contains("Booking with ID 123"));
        assertTrue(activities.getFirst().contains("2026-01-01T10:00"));
    }

    @Test
    void getFormattedActivitiesShouldReturnSavedActivities() {
        ActivityRepository repository = new InMemoryActivityRepository();

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        repository.save(new Activity(
                1L,
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "Booking created",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        ActivityService service = new ActivityService(repository);

        List<String> activities =
                service.getFormattedActivities(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.getFirst().contains("Booking created"));
    }

    @Test
    void getFormattedActivitiesShouldThrowWhenUserIsNull() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        assertThrows(
                NullPointerException.class,
                () -> service.getFormattedActivities(null)
        );
    }

    @Test
    void getFormattedActivitiesShouldThrowWhenUserIsNotAdmin() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        User member = new User(
                UUID.randomUUID(),
                "Member",
                "member@example.com",
                UserRole.MEMBER
        );

        assertThrows(
                SecurityException.class,
                () -> service.getFormattedActivities(member)
        );
    }
}
