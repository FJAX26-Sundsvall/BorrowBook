package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.exceptions.StorageException;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.ExportFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import se.chasacademy.fjax26.sundsvall.repository.*;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.UUID;

public class ReportExportServiceTest {
    BookingRepository bookingRepository;
    EquipmentService equipmentService;
    CategoryService categoryService;
    ActivityService activityService;
    BookingEventPublisher bookingEventPublisher;
    BookingService bookingService;
    EquipmentStatisticsService statisticsService;
    ReportExportService reportExportService;
    UUID createdBy = UUID.fromString("00000000-0000-0000-0000-000000000001");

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
        reportExportService = new ReportExportService(statisticsService, equipmentService);
        categoryService.createCategory(defaultUser, "SPORT", "Sport", createdBy, null);
    }

    @TempDir
    Path tempDir;

    private Equipment createEquipment(String name) {
        return equipmentService.createEquipment(
                defaultUser, name, "Test equipment",
                "SPORT", null, null, null,
                LocalDate.of(1970, 1, 1), 12);
    }

    private Booking saveBookingWithStatus(
            BookingStatus status, UUID... itemIds
    ) {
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

    @Test
    void shouldExportEquipmentUsageReportAsCsv() throws IOException {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");
        saveBookingWithStatus(
                BookingStatus.BORROWED,
                football.getId()
        );

        saveBookingWithStatus(
                BookingStatus.RETURNED,
                football.getId()
        );

        saveBookingWithStatus(
                BookingStatus.BORROWED,
                basketball.getId()
        );

        Path destination = tempDir.resolve("equipment-usage.csv");
        // Act
        reportExportService.exportReport(
                destination,
                ExportFormat.CSV
        );
        // Assert
        assertTrue(Files.exists(destination));
        List<String> actual = Files.readAllLines(destination);
        List<String> expected = List.of(
                "Equipment,Category,UsageCount",
                "Football,SPORT,2",
                "Basketball,SPORT,1"
        );
        assertEquals(expected, actual);
    }

    @Test
    void shouldExportEquipmentUsageReportAsTxt() throws IOException {
        // Arrange
        Equipment football = createEquipment("Football");
        Equipment basketball = createEquipment("Basketball");

        saveBookingWithStatus(BookingStatus.BORROWED, football.getId());
        saveBookingWithStatus(BookingStatus.RETURNED, football.getId());
        saveBookingWithStatus(BookingStatus.BORROWED, basketball.getId());

        Path destination = tempDir.resolve("equipment-usage.txt");

        // Act
        reportExportService.exportReport(
                destination,
                ExportFormat.TXT
        );

        // Assert
        assertTrue(Files.exists(destination));

        List<String> expected = List.of(
                "EQUIPMENT USAGE REPORT",
                "==============================",
                "Football (SPORT) - 2 loans",
                "Basketball (SPORT) - 1 loans"
        );

        List<String> actual = Files.readAllLines(destination);

        assertEquals(expected, actual);
    }

    @Test
    void shouldFormatSpecialCharactersInCsv() throws IOException {
        // Arrange
        Equipment football = createEquipment("Football, \"Pro\"");

        saveBookingWithStatus(
                BookingStatus.BORROWED, football.getId());

        Path destination = tempDir.resolve("equipment-usage.csv");

        // Act
        reportExportService.exportReport(destination, ExportFormat.CSV);

        // Assert
        List<String> expected = List.of(
                "Equipment,Category,UsageCount",
                "\"Football, \"\"Pro\"\"\",SPORT,1"
        );

        List<String> actual = Files.readAllLines(destination);

        assertEquals(expected, actual);
    }

    @Test
    void shouldThrowStorageExceptionWhenExportFails() {
        // Arrange
        Path destination = tempDir.resolve("missing-directory/report.csv");

        // Act & Assert
        assertThrows(StorageException.class, () ->
                reportExportService.exportReport(
                        destination, ExportFormat.CSV));
    }
}
