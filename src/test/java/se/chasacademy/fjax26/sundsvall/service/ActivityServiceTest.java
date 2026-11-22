package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.model.Activity;
import se.chasacademy.fjax26.sundsvall.model.ActivityType;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryActivityRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ActivityServiceTest {

    private InMemoryActivityRepository repository;
    private ActivityService activityService;
    private User admin;
    private User leader;
    private User member;

    @BeforeEach
    void setUp() {
        repository = new InMemoryActivityRepository();
        activityService = new ActivityService(repository);
        admin = new User(UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN);
        leader = new User(UUID.randomUUID(), "Leader", "leader@example.com", UserRole.LEADER);
        member = new User(UUID.randomUUID(), "Member", "member@example.com", UserRole.MEMBER);
    }

    @Test
    void logActivity_shouldSaveActivityWithIncrementingIdAndTimestamp() {
        Activity first = activityService.logActivity(
                admin.getId(),
                ActivityType.BOOKING_CREATED,
                "First activity"
        );
        Activity second = activityService.logActivity(
                leader.getId(),
                ActivityType.EQUIPMENT_CREATED,
                "Second activity"
        );

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
        assertEquals(admin.getId(), first.userId());
        assertEquals(ActivityType.BOOKING_CREATED, first.type());
        assertEquals("First activity", first.description());
        assertNotNull(first.timestamp());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void getFormattedActivities_shouldReturnNewestFirstWithExpectedFormat() {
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

        List<String> formatted = activityService.getFormattedActivities(admin);

        assertEquals(2, formatted.size());
        assertTrue(formatted.get(0).contains("BOOKING_CANCELED"));
        assertTrue(formatted.get(0).contains("Second booking"));
        assertTrue(formatted.get(0).contains(admin.getId().toString()));
        assertTrue(formatted.get(0).contains("2026-01-01T11:00"));
        assertTrue(formatted.get(1).contains("BOOKING_CREATED"));
    }

    @Test
    void getFormattedActivities_shouldThrowWhenUserIsNull() {
        assertThrows(NullPointerException.class, () -> activityService.getFormattedActivities(null));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void getFormattedActivities_shouldLogUnauthorizedAccessAndThrowWhenUserIsNotAdmin() {
        assertThrows(SecurityException.class, () -> activityService.getFormattedActivities(member));
        assertThrows(SecurityException.class, () -> activityService.getFormattedActivities(leader));

        List<Activity> logged = repository.findAll();
        assertEquals(2, logged.size());
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, logged.get(0).type());
        assertEquals(member.getId(), logged.get(0).userId());
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, logged.get(1).type());
        assertEquals(leader.getId(), logged.get(1).userId());
    }
}