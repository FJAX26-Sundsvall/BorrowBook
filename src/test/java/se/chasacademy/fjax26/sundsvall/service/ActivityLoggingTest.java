package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.UnauthorizedAccessException;
import se.chasacademy.fjax26.sundsvall.model.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ActivityLoggingTest {

    private InMemoryActivityRepository activityRepository;
    private ActivityService activityService;
    private CategoryService categoryService;
    private EquipmentService equipmentService;
    private UserService userService;
    private BookingService bookingService;

    private User admin;
    private User leader;
    private User member;

    @BeforeEach
    void setUp() {
        activityRepository = new InMemoryActivityRepository();
        activityService = new ActivityService(activityRepository);

        categoryService = new CategoryService(new InMemoryCategoryRepository(), activityService);
        equipmentService = new EquipmentService(new InMemoryEquipmentRepository(), categoryService, activityService);
        userService = new UserService(new InMemoryUserRepository(), equipmentService, activityService);
        bookingService = new BookingService(
                new InMemoryBookingRepository(),
                activityService,
                equipmentService,
                new BookingEventPublisher()
        );

        admin = new User(UUID.randomUUID(), "Admin", "admin@example.com", UserRole.ADMIN);
        leader = new User(UUID.randomUUID(), "Leader", "leader@example.com", UserRole.LEADER);
        member = new User(UUID.randomUUID(), "Member", "member@example.com", UserRole.MEMBER);
    }

    private Activity lastActivity() {
        List<Activity> all = activityRepository.findAll();
        assertFalse(all.isEmpty(), "Expected at least one logged activity");
        return all.getLast();
    }

    // --- CategoryService ---

    @Test
    void categoryService_shouldLogCreateAndRemoveForAuthorizedUsers() {
        categoryService.createCategory(admin, "CAT-1", "Skis", admin.getId(), List.of());
        Activity createdLog = lastActivity();
        assertEquals(ActivityType.CATEGORY_CREATED, createdLog.type());
        assertEquals(admin.getId(), createdLog.userId());

        categoryService.removeCategory(admin, "CAT-1");
        Activity removedLog = lastActivity();
        assertEquals(ActivityType.CATEGORY_REMOVED, removedLog.type());
        assertEquals(admin.getId(), removedLog.userId());
    }

    @Test
    void categoryService_shouldLogUnauthorizedAccessWhenMemberModifiesCategories() {
        assertThrows(UnauthorizedAccessException.class, () ->
                categoryService.createCategory(member, "CAT-1", "Skis", member.getId(), List.of())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(member.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                categoryService.removeCategory(member, "CAT-1")
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(member.getId(), lastActivity().userId());
    }

    @Test
    void categoryService_shouldLogUnauthorizedAccessWhenUnauthorizedUserModifiesCategories() {
        assertThrows(UnauthorizedAccessException.class, () ->
                categoryService.createCategory(member, "CAT-1", "Skis", member.getId(), List.of())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(member.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                categoryService.createCategory(leader, "CAT-1", "Skis", leader.getId(), List.of())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                categoryService.removeCategory(leader, "CAT-1")
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());
    }

    // --- EquipmentService ---

    @Test
    void equipmentService_shouldLogCreateStatusChangesAndRemoveForAuthorizedUsers() {
        categoryService.createCategory(admin, "CAT-1", "Tools", admin.getId(), List.of());

        Equipment eq = equipmentService.createEquipment(
                leader, "Drill", "Cordless drill", "CAT-1", "Makita", "Ahlsell", Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        assertEquals(ActivityType.EQUIPMENT_CREATED, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());

        equipmentService.markUnderMaintenance(leader, eq.getId());
        assertEquals(ActivityType.EQUIPMENT_STATUS_CHANGED, lastActivity().type());
        assertTrue(lastActivity().description().contains("MAINTENANCE"));

        equipmentService.markAsAvailable(admin, eq.getId());
        assertEquals(ActivityType.EQUIPMENT_STATUS_CHANGED, lastActivity().type());
        assertTrue(lastActivity().description().contains("AVAILABLE"));

        equipmentService.retireEquipment(admin, eq.getId());
        assertEquals(ActivityType.EQUIPMENT_STATUS_CHANGED, lastActivity().type());
        assertTrue(lastActivity().description().contains("RETIRED"));

        equipmentService.removeEquipment(admin, eq.getId());
        assertEquals(ActivityType.EQUIPMENT_REMOVED, lastActivity().type());
        assertEquals(admin.getId(), lastActivity().userId());
    }

    @Test
    void equipmentService_shouldLogUnauthorizedAccessWhenMemberModifiesEquipment() {
        categoryService.createCategory(admin, "CAT-1", "Tools", admin.getId(), List.of());
        Equipment eq = equipmentService.createEquipment(
                admin, "Drill", "Cordless drill", "CAT-1", "Makita", "Ahlsell", Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        assertThrows(UnauthorizedAccessException.class, () ->
                equipmentService.createEquipment(member, "Saw", "Hand saw", "CAT-1", "Bosch", "Biltema", Map.of(), LocalDate.of(1970, 1, 1), 12)
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());

        assertThrows(UnauthorizedAccessException.class, () ->
                equipmentService.markUnderMaintenance(member, eq.getId())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());

        assertThrows(UnauthorizedAccessException.class, () ->
                equipmentService.removeEquipment(member, eq.getId())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
    }

    // --- UserService ---

    @Test
    void userService_shouldLogCreateUserForAuthorizedAndUnauthorizedUsers() {
        userService.createUser(admin, "New Member", "new@example.com", UserRole.MEMBER);
        assertEquals(ActivityType.USER_CREATED, lastActivity().type());
        assertEquals(admin.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                userService.createUser(leader, "Another Member", "another@example.com", UserRole.MEMBER)
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                userService.createUser(member, "Hacker", "hacker@example.com", UserRole.ADMIN)
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(member.getId(), lastActivity().userId());
    }

    // --- BookingService ---

    @Test
    void bookingService_shouldLogCreateCancelAndReturnForAuthorizedUsers() {
        categoryService.createCategory(admin, "CAT-1", "Sports", admin.getId(), List.of());
        Equipment eq1 = equipmentService.createEquipment(
                admin, "Ball 1", "Football", "CAT-1", "Adidas", "Stadium", Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        Equipment eq2 = equipmentService.createEquipment(
                admin, "Ball 2", "Football", "CAT-1", "Nike", "Stadium", Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        LocalDateTime now = LocalDateTime.now();

        Booking firstBooking = bookingService.createBooking(
                leader, List.of(eq1), member, now, now.plusDays(3)
        );
        assertEquals(ActivityType.BOOKING_CREATED, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());
        assertTrue(lastActivity().description().contains(firstBooking.id().toString()));

        bookingService.cancelBooking(leader, firstBooking.id());
        assertEquals(ActivityType.BOOKING_CANCELED, lastActivity().type());
        assertEquals(leader.getId(), lastActivity().userId());
        assertTrue(lastActivity().description().contains(firstBooking.id().toString()));

        Booking secondBooking = bookingService.createBooking(
                admin, List.of(eq2), member, now, now.plusDays(3)
        );
        bookingService.returnBooking(admin, secondBooking.id());
        assertEquals(ActivityType.BOOKING_RETURNED, lastActivity().type());
        assertEquals(admin.getId(), lastActivity().userId());
        assertTrue(lastActivity().description().contains(secondBooking.id().toString()));
    }

    @Test
    void bookingService_shouldLogUnauthorizedAccessWhenMemberCallsProtectedMethods() {
        categoryService.createCategory(admin, "CAT-1", "Sports", admin.getId(), List.of());
        Equipment eq = equipmentService.createEquipment(
                admin, "Ball", "Football", "CAT-1", "Adidas", "Stadium", Map.of(),
                LocalDate.of(1970, 1, 1), 12);
        LocalDateTime now = LocalDateTime.now();
        Booking existingBooking = bookingService.createBooking(
                admin, List.of(eq), member, now, now.plusDays(3)
        );

        assertThrows(UnauthorizedAccessException.class, () ->
                bookingService.createBooking(member, List.of(eq), member, now, now.plusDays(1))
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(member.getId(), lastActivity().userId());

        assertThrows(UnauthorizedAccessException.class, () ->
                bookingService.cancelBooking(member, existingBooking.id())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());

        assertThrows(UnauthorizedAccessException.class, () ->
                bookingService.returnBooking(member, existingBooking.id())
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());

        assertThrows(UnauthorizedAccessException.class, () ->
                bookingService.setBookingStatusBorrowed(member, existingBooking, member)
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
    }

    @Test
    void bookingService_shouldLogExtendBookingForOwnerAndAuthorizedUsers() {
        categoryService.createCategory(admin, "CAT-1", "Sports", admin.getId(), List.of());
        Equipment eq = equipmentService.createEquipment(
                admin, "Ball", "Football", "CAT-1", "Adidas", "Stadium", Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime originalDueDate = now.plusDays(3);
        LocalDateTime firstExtension = now.plusDays(5);
        LocalDateTime secondExtension = now.plusDays(7);

        Booking booking = bookingService.createBooking(
                leader, List.of(eq), member, now, originalDueDate
        );

        // 1. Medlem förlänger sin egen bokning
        bookingService.extendBooking(member, booking.id(), firstExtension);
        Activity memberExtendLog = lastActivity();
        assertEquals(ActivityType.BOOKING_EXTENDED, memberExtendLog.type());
        assertEquals(member.getId(), memberExtendLog.userId());
        assertTrue(memberExtendLog.description().contains(booking.id().toString()));
        assertTrue(memberExtendLog.description().contains(originalDueDate.toString()));
        assertTrue(memberExtendLog.description().contains(firstExtension.toString()));

        // 2. Leader förlänger medlemmens bokning
        bookingService.extendBooking(leader, booking.id(), secondExtension);
        Activity leaderExtendLog = lastActivity();
        assertEquals(ActivityType.BOOKING_EXTENDED, leaderExtendLog.type());
        assertEquals(leader.getId(), leaderExtendLog.userId());
        assertTrue(leaderExtendLog.description().contains(booking.id().toString()));
    }

    @Test
    void bookingService_shouldLogUnauthorizedAccessWhenOtherMemberExtendsBooking() {
        categoryService.createCategory(admin, "CAT-1", "Sports", admin.getId(), List.of());
        Equipment eq = equipmentService.createEquipment(
                admin, "Ball", "Football", "CAT-1", "Adidas", "Stadium", Map.of(),
                LocalDate.of(1970, 1, 1), 12);

        LocalDateTime now = LocalDateTime.now();
        Booking booking = bookingService.createBooking(
                admin, List.of(eq), member, now, now.plusDays(3)
        );

        User otherMember = new User(UUID.randomUUID(), "Other Member", "other@example.com", UserRole.MEMBER);

        assertThrows(UnauthorizedAccessException.class, () ->
                bookingService.extendBooking(otherMember, booking.id(), now.plusDays(5))
        );
        assertEquals(ActivityType.UNAUTHORIZED_ACCESS, lastActivity().type());
        assertEquals(otherMember.getId(), lastActivity().userId());
    }
}