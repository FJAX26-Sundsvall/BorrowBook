
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.ActivityRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ActivityServiceTest {

    @Test
    void logActivityShouldSaveActivity() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        Activity result = service.logActivity(
                ActivityType.BOOKING_CREATED,
                "A booking was created"
        );

        assertNotNull(result);
        assertEquals(ActivityType.BOOKING_CREATED, result.type());
        assertEquals("A booking was created", result.description());
        assertEquals(1L, result.id());
        assertNotNull(result.timestamp());

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        assertEquals(
                1,
                service.getFormattedActivitiesForAdmin(admin).size()
        );
    }

    @Test
    void createBookingShouldLogActivity() {
        BookingRepository repository = mock(BookingRepository.class);
        ActivityService activityService =
                new ActivityService(new InMemoryActivityRepository());

        UUID itemId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();

        Booking booking = new Booking(
                UUID.randomUUID(),
                itemId,
                customerId,
                LocalDateTime.now(),
                LocalDateTime.now().plusDays(7)
        );

        when(repository.generateRandomId()).thenReturn(booking.id());
        when(repository.save(any(Booking.class))).thenReturn(booking);

        BookingService bookingService =
                new BookingService(repository, activityService);

        Equipment equipment = mock(Equipment.class);
        User user = mock(User.class);

        when(equipment.getId()).thenReturn(itemId);
        when(equipment.isAvailable()).thenReturn(true);
        when(user.getId()).thenReturn(customerId);
        when(user.getRole()).thenReturn(UserRole.MEMBER);

        Booking result = bookingService.createBooking(
                equipment,
                user,
                booking.bookingDate(),
                booking.dueDate()
        );

        assertEquals(booking.id(), result.id());

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                activityService.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.getFirst().contains("Booking created"));
        assertTrue(activities.getFirst().contains(booking.id().toString()));
    }

    @Test
    void getLatestActivitiesShouldReturnNewestFirst() {
        ActivityRepository repository = new InMemoryActivityRepository();

        repository.save(new Activity(
                1L,
                ActivityType.BOOKING_CREATED,
                "First booking",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        repository.save(new Activity(
                2L,
                ActivityType.BOOKING_CANCELED,
                "Second booking",
                LocalDateTime.of(2026, 1, 1, 11, 0)
        ));

        repository.save(new Activity(
                3L,
                ActivityType.BOOKING_RETURNED,
                "Third booking",
                LocalDateTime.of(2026, 1, 1, 12, 0)
        ));

        ActivityService service = new ActivityService(repository);

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                service.getFormattedActivitiesForAdmin(admin);

        assertEquals(3, activities.size());
        assertTrue(activities.get(0).contains("Booking returned"));
        assertTrue(activities.get(1).contains("Booking canceled"));
        assertTrue(activities.get(2).contains("Booking created"));
    }

    @Test
    void getAllActivitiesShouldReturnAllSavedActivities() {
        ActivityRepository repository = new InMemoryActivityRepository();

        repository.save(new Activity(
                1L,
                ActivityType.BOOKING_CREATED,
                "First booking",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        repository.save(new Activity(
                2L,
                ActivityType.BOOKING_CANCELED,
                "Second booking",
                LocalDateTime.of(2026, 1, 1, 11, 0)
        ));

        ActivityService service = new ActivityService(repository);

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                service.getFormattedActivitiesForAdmin(admin);

        assertEquals(2, activities.size());
        assertTrue(activities.get(0).contains("Booking canceled"));
        assertTrue(activities.get(1).contains("Booking created"));
    }

    @Test
    void getFormattedActivitiesShouldReturnReadableText() {
        ActivityRepository repository = new InMemoryActivityRepository();

        repository.save(new Activity(
                1L,
                ActivityType.BOOKING_CREATED,
                "Booking with ID 123",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        ActivityService service = new ActivityService(repository);

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                service.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.getFirst().contains("Booking created"));
        assertTrue(activities.getFirst().contains("Booking with ID 123"));
        assertTrue(activities.getFirst().contains("2026-01-01T10:00"));
    }

    @Test
    void getFormattedActivitiesForAdminShouldReturnSavedActivities() {
        ActivityRepository repository = new InMemoryActivityRepository();

        repository.save(new Activity(
                1L,
                ActivityType.BOOKING_CREATED,
                "Booking created",
                LocalDateTime.of(2026, 1, 1, 10, 0)
        ));

        ActivityService service = new ActivityService(repository);

        User admin = new User(
                UUID.randomUUID(),
                "Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities =
                service.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.getFirst().contains("Booking created"));
    }

    @Test
    void getFormattedActivitiesForAdminShouldThrowWhenUserIsNull() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        assertThrows(
                SecurityException.class,
                () -> service.getFormattedActivitiesForAdmin(null)
        );
    }

    @Test
    void getFormattedActivitiesForAdminShouldThrowWhenUserIsNotAdmin() {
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
                () -> service.getFormattedActivitiesForAdmin(member)
        );
    }
}
