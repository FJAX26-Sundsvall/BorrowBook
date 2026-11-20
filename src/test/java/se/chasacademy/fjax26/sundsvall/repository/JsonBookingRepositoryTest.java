package se.chasacademy.fjax26.sundsvall.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chasacademy.fjax26.sundsvall.model.Booking;
import se.chasacademy.fjax26.sundsvall.model.BookingStatus;
import se.chasacademy.fjax26.sundsvall.repository.json.JsonBookingRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JsonBookingRepositoryTest {

    @TempDir
    Path tempDir;

    private Path jsonFile;
    private JsonBookingRepository repository;

    private final UUID customer1 = UUID.randomUUID();
    private final UUID customer2 = UUID.randomUUID();
    private final UUID item1 = UUID.randomUUID();
    private final UUID item2 = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        jsonFile = tempDir.resolve("bookings-test.json");
        repository = new JsonBookingRepository(jsonFile);
    }

    private Booking createBooking(UUID customerId, UUID itemId, BookingStatus status) {
        LocalDateTime now = LocalDateTime.now();
        return new Booking(
                UUID.randomUUID(),
                List.of(itemId),
                customerId,
                now,
                now.plusDays(2),
                status
        );
    }

    @Test
    @DisplayName("Corrupt JSON file should not crash initialization and should start with empty repository")
    void testCorruptJsonFileStartsEmptyWithoutCrashing() throws IOException {
        Files.writeString(jsonFile, "{ this is borkbork borken json [", StandardCharsets.UTF_8);

        JsonBookingRepository corruptRepo = assertDoesNotThrow(() -> new JsonBookingRepository(jsonFile));

        assertTrue(corruptRepo.findAll().isEmpty());
    }

    @Test
    @DisplayName("Wrong JSON structure (object instead of array) should recover as empty repository")
    void testWrongJsonStructureStartsEmptyWithoutCrashing() throws IOException {
        Files.writeString(jsonFile, "{ \"not\": \"an array\" }", StandardCharsets.UTF_8);

        JsonBookingRepository corruptRepo = assertDoesNotThrow(() -> new JsonBookingRepository(jsonFile));

        assertTrue(corruptRepo.findAll().isEmpty());
    }

    @Test
    @DisplayName("Repository initialized from corrupt JSON file should recover and persist on next save")
    void testCorruptJsonFileRecoversOnSave() throws IOException {
        Files.writeString(jsonFile, "corrupt content", StandardCharsets.UTF_8);

        JsonBookingRepository repo = new JsonBookingRepository(jsonFile);
        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(UUID.randomUUID()),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );
        repo.save(booking);

        JsonBookingRepository reloadedRepo = new JsonBookingRepository(jsonFile);
        assertEquals(1, reloadedRepo.findAll().size());
        assertEquals(booking, reloadedRepo.findById(booking.id()).orElseThrow());
    }

    @Test
    @DisplayName("Save and delete should not leave temporary files behind")
    void testNoTempFilesLeftBehindAfterSaveAndDelete() throws IOException {
        JsonBookingRepository repo = new JsonBookingRepository(jsonFile);
        Booking booking = new Booking(
                UUID.randomUUID(),
                List.of(UUID.randomUUID()),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 20, 10, 0),
                LocalDateTime.of(2026, 10, 22, 10, 0)
        );

        repo.save(booking);
        repo.deleteById(booking.id());

        try (var files = Files.list(tempDir)) {
            List<Path> remainingFiles = files.toList();
            assertEquals(1, remainingFiles.size());
            assertEquals(jsonFile, remainingFiles.getFirst());
        }
    }

    @Test
    @DisplayName("save should persist booking to file and findById should retrieve it")
    void testSaveAndFindById() {
        Booking booking = createBooking(customer1, item1, BookingStatus.PENDING);

        repository.save(booking);

        assertTrue(Files.exists(jsonFile), "JSON file should exist after save");
        Optional<Booking> result = repository.findById(booking.id());
        assertTrue(result.isPresent());
        assertEquals(booking.id(), result.get().id());
        assertEquals(booking.customerId(), result.get().customerId());
    }

    @Test
    @DisplayName("Multiple bookings for the same customer should not overwrite each other")
    void testMultipleBookingsSameCustomer() {
        Booking b1 = createBooking(customer1, item1, BookingStatus.PENDING);
        Booking b2 = createBooking(customer1, item2, BookingStatus.BORROWED);

        repository.save(b1);
        repository.save(b2);

        List<Booking> all = repository.findAll();
        assertEquals(2, all.size(), "Repository should contain two distinct bookings");
        assertTrue(repository.findById(b1.id()).isPresent());
        assertTrue(repository.findById(b2.id()).isPresent());
    }

    @Test
    @DisplayName("Data should persist to disk and reload in a new repository instance")
    void testPersistenceAcrossInstances() {
        Booking booking = createBooking(customer1, item1, BookingStatus.BORROWED);
        repository.save(booking);

        // Simulera omstart av systemet genom att peka ett nytt repo mot samma fil
        JsonBookingRepository newInstance = new JsonBookingRepository(jsonFile);

        Optional<Booking> reloaded = newInstance.findById(booking.id());
        assertTrue(reloaded.isPresent());
        assertEquals(booking.id(), reloaded.get().id());
        assertEquals(BookingStatus.BORROWED, reloaded.get().status());
    }

    @Test
    @DisplayName("deleteById should remove booking from memory and disk")
    void testDeleteById() {
        Booking booking = createBooking(customer1, item1, BookingStatus.PENDING);
        repository.save(booking);

        boolean deleted = repository.deleteById(booking.id());

        assertTrue(deleted);
        assertFalse(repository.existsById(booking.id()));

        // Verify deletion on disk as well
        JsonBookingRepository reloadedRepo = new JsonBookingRepository(jsonFile);
        assertFalse(reloadedRepo.existsById(booking.id()));
    }

    @Test
    @DisplayName("countActiveBookingsByCustomerId should only count PENDING and BORROWED bookings")
    void testCountActiveBookingsByCustomerId() {
        repository.save(createBooking(customer1, item1, BookingStatus.PENDING));
        repository.save(createBooking(customer1, item2, BookingStatus.BORROWED));
        repository.save(createBooking(customer1, UUID.randomUUID(), BookingStatus.RETURNED));
        repository.save(createBooking(customer1, UUID.randomUUID(), BookingStatus.CANCELED));

        // different customer
        repository.save(createBooking(customer2, UUID.randomUUID(), BookingStatus.PENDING));

        int activeCustomer1 = repository.countActiveBookingsByCustomerId(customer1);
        assertEquals(2, activeCustomer1);
    }

    @Test
    @DisplayName("findAllActive should filter out RETURNED and CANCELED bookings")
    void testFindAllActive() {
        Booking active1 = repository.save(createBooking(customer1, item1, BookingStatus.PENDING));
        Booking active2 = repository.save(createBooking(customer2, item2, BookingStatus.BORROWED));
        repository.save(createBooking(customer1, UUID.randomUUID(), BookingStatus.RETURNED));
        repository.save(createBooking(customer2, UUID.randomUUID(), BookingStatus.CANCELED));

        List<Booking> activeList = repository.findAllActive();

        assertEquals(2, activeList.size());
        assertTrue(activeList.stream().allMatch(b -> b.status().isActive()));
        assertTrue(activeList.stream().anyMatch(b -> b.id().equals(active1.id())));
        assertTrue(activeList.stream().anyMatch(b -> b.id().equals(active2.id())));
    }

    @Test
    @DisplayName("findByCustomerId and findActiveByCustomerId should filter properly")
    void testCustomerSpecificQueries() {
        Booking b1 = repository.save(createBooking(customer1, item1, BookingStatus.PENDING));
        Booking b2 = repository.save(createBooking(customer1, item2, BookingStatus.RETURNED));
        repository.save(createBooking(customer2, UUID.randomUUID(), BookingStatus.PENDING));

        List<Booking> allCustomer1 = repository.findByCustomerId(customer1);
        List<Booking> activeCustomer1 = repository.findActiveByCustomerId(customer1);

        assertEquals(2, allCustomer1.size());
        assertEquals(1, activeCustomer1.size());
        assertEquals(b1.id(), activeCustomer1.getFirst().id());
    }
}