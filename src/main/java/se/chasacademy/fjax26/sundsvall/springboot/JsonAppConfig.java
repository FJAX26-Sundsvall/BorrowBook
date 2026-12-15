package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.json.*;

import java.nio.file.Path;

@Configuration
@Profile("json")
public class JsonAppConfig {

    @Bean
    public EquipmentRepository jsonEquipmentRepository() {
        return new JsonEquipmentRepository(Path.of("data", "equipment.json"));
    }

    @Bean
    public BookingRepository jsonBookingRepository() {
        return new JsonBookingRepository(Path.of("data", "bookings.json"));
    }

    @Bean
    public CategoryRepository jsonCategoryRepository() {
        return new JsonCategoryRepository(Path.of("data", "categories.json"));
    }

    @Bean
    public UserRepository jsonUserRepository() {
        return new JsonUserRepository(Path.of("data", "users.json"));
    }

    @Bean
    public ActivityRepository jsonActivityRepository() {
        return new JsonActivityRepository(Path.of("data", "activity_log.json"));
    }
}
