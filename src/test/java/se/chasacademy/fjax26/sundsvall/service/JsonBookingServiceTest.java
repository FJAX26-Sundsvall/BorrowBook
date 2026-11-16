package se.chasacademy.fjax26.sundsvall.service;

import org.junit.jupiter.api.io.TempDir;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.json.JsonBookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.json.JsonEquipmentRepository;

import java.nio.file.Path;

public class JsonBookingServiceTest extends AbstractBookingServiceTest {

    @TempDir
    Path tempDir;

    @Override
    protected BookingRepository createBookingRepository() {
        return new JsonBookingRepository(tempDir.resolve("bookings-test.json"));
    }

    @Override
    protected EquipmentRepository createEquipmentRepository() {
        return new JsonEquipmentRepository(tempDir.resolve("equipment-test.json"));

    }
}
