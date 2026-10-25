
package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActivityServiceTest {

    @Test
    void logActivityShouldSaveActivity() {
        // Arrange
        ActivityService service = new ActivityService(
                new InMemoryActivityRepository()
        );

        // Act
        Activity result = service.logActivity(
                "BOOKING_CREATED",
                "En bokning skapades"
        );

        // Assert
        assertNotNull(result);
        assertEquals("BOOKING_CREATED", result.type());
        assertEquals("En bokning skapades", result.description());
        assertNotNull(result.id());
        assertNotNull(result.timestamp());

        assertEquals(1, service.getFormattedActivitiesForAdmin(
                new User(UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN)
        ).size());
    }

    @Test
    void createBookingShouldLogActivity() {
        // Arrange
        BookingRepository repository = mock(BookingRepository.class);

        ActivityService activityService = new ActivityService(
                new InMemoryActivityRepository()
        );

        BookingService service = new BookingService(repository, activityService);

        UUID bookingId = UUID.randomUUID();
        when(repository.generateRandomId()).thenReturn(bookingId);

        Equipment equipment = new Equipment(
                UUID.randomUUID(), "Fotboll", "Round ball", "BALL"
        );

        User user = new User(
                UUID.randomUUID(),
                "Ahmet",
                "ahmet@example.com",
                UserRole.MEMBER
        );

        LocalDateTime start = LocalDateTime.of(2026, 10, 20, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 10, 22, 10, 0);

        when(repository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        service.createBooking(equipment, user, start, end);

        // Assert
        User admin = new User(
                UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN
        );

        var activities = activityService.getFormattedActivitiesForAdmin(admin);
        assertEquals(1, activities.size());
        assertTrue(activities.get(0).contains("Bokning skapades"));
        assertTrue(activities.get(0).contains(bookingId.toString()));
    }


    @Test
    void getLatestActivitiesShouldReturnNewestFirst() {
        // Arrange
        InMemoryActivityRepository repository =
                new InMemoryActivityRepository();

        ActivityService service = new ActivityService(repository);
//TODO: try without manuel time
        LocalDateTime firstTime =
                LocalDateTime.of(2026, 10, 20, 10, 0);

        LocalDateTime secondTime =
                LocalDateTime.of(2026, 10, 20, 11, 0);

        LocalDateTime thirdTime =
                LocalDateTime.of(2026, 10, 20, 12, 0);

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CREATED",
                "First activity",
                firstTime
        ));

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CANCELED",
                "Second activity",
                secondTime
        ));

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_RETURNED",
                "Third activity",
                thirdTime
        ));

        // Act
        User admin = new User(
                UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN
        );

        var activities = service.getFormattedActivitiesForAdmin(admin);

        // Assert
        assertEquals(3, activities.size());
        assertTrue(activities.get(0).contains("Bokning återlämnades"));
        assertTrue(activities.get(1).contains("Bokning avbröts"));
        assertTrue(activities.get(2).contains("Bokning skapades"));
    }

    @Test
    void getAllActivitiesShouldReturnAllSavedActivities() {
        // Arrange
        InMemoryActivityRepository repository = new InMemoryActivityRepository();
        ActivityService service = new ActivityService(repository);

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CREATED",
                "First activity",
                LocalDateTime.of(2026, 10, 20, 10, 0)
        ));

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CANCELED",
                "Second activity",
                LocalDateTime.of(2026, 10, 20, 11, 0)
        ));

        // Act
        User admin = new User(
                UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN
        );

        var activities = service.getFormattedActivitiesForAdmin(admin);

        // Assert
        assertEquals(2, activities.size());
        assertTrue(activities.get(0).contains("Bokning avbröts"));
        assertTrue(activities.get(1).contains("Bokning skapades"));
    }

    @Test
    void getFormattedActivitiesShouldReturnReadableText() {
        InMemoryActivityRepository repository = new InMemoryActivityRepository();
        ActivityService service = new ActivityService(repository);

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CREATED",
                "En bokning skapades: 1234",
                LocalDateTime.of(2026, 10, 20, 10, 0)
        ));

        User admin = new User(
                UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN
        );

        var formattedActivities = service.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, formattedActivities.size());
        assertTrue(formattedActivities.get(0).contains("Bokning skapades"));
        assertTrue(formattedActivities.get(0).contains("En bokning skapades: 1234"));
    }


    @Test
    void getFormattedActivitiesForAdminShouldAllowAdmin() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        User admin = new User(
                UUID.randomUUID(),
                "Mr Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        List<String> activities = service.getFormattedActivitiesForAdmin(admin);

        assertNotNull(activities);
    }

    @Test
    void getFormattedActivitiesForAdminShouldRejectMember() {
        ActivityService service =
                new ActivityService(new InMemoryActivityRepository());

        User member = new User(
                UUID.randomUUID(),
                "Kalle",
                "member@example.com",
                UserRole.MEMBER
        );

        assertThrows(
                SecurityException.class,
                () -> service.getFormattedActivitiesForAdmin(member)
        );
    }

    @Test
    void getFormattedActivitiesForAdminShouldReturnSavedActivities() {
        InMemoryActivityRepository repository = new InMemoryActivityRepository();
        ActivityService service = new ActivityService(repository);

        User admin = new User(
                UUID.randomUUID(),
                "Mr Admin",
                "admin@example.com",
                UserRole.ADMIN
        );

        repository.save(new Activity(
                UUID.randomUUID(),
                "BOOKING_CREATED",
                "En bokning skapades: 1234",
                LocalDateTime.of(2026, 10, 26, 10, 0)
        ));

        List<String> activities = service.getFormattedActivitiesForAdmin(admin);

        assertEquals(1, activities.size());
        assertTrue(activities.get(0).contains("Bokning skapades"));
        assertTrue(activities.get(0).contains("1234"));
    }


}
