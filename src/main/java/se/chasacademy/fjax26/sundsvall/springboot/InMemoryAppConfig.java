package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import se.chasacademy.fjax26.sundsvall.repository.*;

@Configuration
@Profile("memory")
public class InMemoryAppConfig {

    @Bean
    public EquipmentRepository inMemoryEquipmentRepository() {
        return new InMemoryEquipmentRepository();
    }

    @Bean
    public BookingRepository inMemoryBookingRepository() {
        return new InMemoryBookingRepository();
    }

    @Bean
    public CategoryRepository inMemoryCategoryRepository() {
        return new InMemoryCategoryRepository();
    }

    @Bean
    public UserRepository inMemoryUserRepository() {
        return new InMemoryUserRepository();
    }

    @Bean
    public ActivityRepository inMemoryActivityRepository() {
        return new InMemoryActivityRepository();
    }

}
