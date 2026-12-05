package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest {
    Clock clock;
    BookingRepository bookingRepository;
    EquipmentRepository equipmentRepository;
    EquipmentService equipmentService;
    BookingService bookingService;
    CategoryService categoryService;
    ActivityService activityService;
    BookingEventPublisher bookingEventPublisher;
    ReportService reportService;

    private final UUID customerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID tentId = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private final UUID kayakId = UUID.fromString("00000000-0000-0000-0000-0000000000a2");

    private final LocalDateTime bookingDate = LocalDateTime.of(2026, 11, 1, 10, 0);
    LocalDate defaultDate = LocalDate.of(1970, 1, 1);

    @BeforeEach
    void setUp() {
        clock = Clock.systemUTC();
        bookingRepository = new InMemoryBookingRepository();
        equipmentRepository = new InMemoryEquipmentRepository();
        activityService = new ActivityService(new InMemoryActivityRepository());
        categoryService = new CategoryService(new InMemoryCategoryRepository(), activityService);
        equipmentService = new EquipmentService(equipmentRepository, categoryService, activityService);
        bookingEventPublisher = new BookingEventPublisher();
        bookingService = new BookingService(bookingRepository, activityService, equipmentService, bookingEventPublisher, clock);
        reportService = new ReportService(bookingService, equipmentService);

        equipmentRepository.save(new Equipment(tentId, "Tent", "Two-person tent", "SPORT", null, null, Map.of(), defaultDate, 12));
        equipmentRepository.save(new Equipment(kayakId, "Kayak", "Single kayak", "SPORT", null, null, Map.of(), defaultDate, 12));
    }

    private Booking saveBooking(UUID itemId, LocalDateTime dueDate, BookingStatus status) {
        Booking booking = new Booking(UUID.randomUUID(), List.of(itemId), customerId, bookingDate, dueDate, status);
        return bookingRepository.save(booking);
    }

    // --- Tomma listor ---

    @Test
    void activeReport_withNoBookings_returnsEmptyReport() {
        assertEquals("Active bookings: []", reportService.getActiveBookingsReport());
    }

    @Test
    void returnedReport_withNoBookings_returnsEmptyReport() {
        assertEquals("Returned bookings: []", reportService.getReturnedBookingsReport());
    }

    // --- Aktiva bokningar ---

    @Test
    void activeReport_includesPendingAndBorrowed_sortedByDueDate() {
        saveBooking(kayakId, LocalDateTime.of(2026, 11, 22, 10, 0), BookingStatus.PENDING);
        saveBooking(tentId, LocalDateTime.of(2026, 11, 20, 12, 0), BookingStatus.BORROWED);

        String expected = "Active bookings: ["
                + "Tent (BORROWED, due 2026-11-20 12:00:00), "
                + "Kayak (PENDING, due 2026-11-22 10:00:00)]";

        assertEquals(expected, reportService.getActiveBookingsReport());
    }

    @Test
    void activeReport_excludesReturnedAndCanceled() {
        saveBooking(tentId, LocalDateTime.of(2026, 11, 20, 12, 0), BookingStatus.RETURNED);
        saveBooking(kayakId, LocalDateTime.of(2026, 11, 22, 10, 0), BookingStatus.CANCELED);

        assertEquals("Active bookings: []", reportService.getActiveBookingsReport());
    }

    // --- Returnerade bokningar ---

    @Test
    void returnedReport_includesOnlyReturned_sortedByDueDate() {
        saveBooking(kayakId, LocalDateTime.of(2026, 11, 15, 9, 0), BookingStatus.RETURNED);
        saveBooking(tentId, LocalDateTime.of(2026, 11, 10, 18, 0), BookingStatus.RETURNED);
        saveBooking(tentId, LocalDateTime.of(2026, 11, 25, 12, 0), BookingStatus.BORROWED);

        String expected = "Returned bookings: ["
                + "Tent (RETURNED, due 2026-11-10 18:00:00), "
                + "Kayak (RETURNED, due 2026-11-15 09:00:00)]";

        assertEquals(expected, reportService.getReturnedBookingsReport());
    }

    @Test
    void returnedReport_excludesCanceled() {
        saveBooking(tentId, LocalDateTime.of(2026, 11, 20, 12, 0), BookingStatus.CANCELED);

        assertEquals("Returned bookings: []", reportService.getReturnedBookingsReport());
    }

    // --- Specialfall ---

    @Test
    void report_withMissingEquipment_showsUnknownEquipment() {
        UUID missingId = UUID.fromString("00000000-0000-0000-0000-0000000000ff");
        saveBooking(missingId, LocalDateTime.of(2026, 11, 20, 12, 0), BookingStatus.BORROWED);

        assertEquals("Active bookings: [Unknown equipment (BORROWED, due 2026-11-20 12:00:00)]",
                reportService.getActiveBookingsReport());
    }

    @Test
    void constructor_withNullService_throws() {
        assertThrows(NullPointerException.class, () -> new ReportService(null, equipmentService));
        assertThrows(NullPointerException.class, () -> new ReportService(bookingService, null));
    }
}