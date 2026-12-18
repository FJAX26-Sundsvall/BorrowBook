package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.repository.postgres.*;

@Configuration
@Profile("postgres")
public class PostgresAppConfig {

    @Bean
    public UserRepository postgresUserRepository(JdbcClient jdbc) {
        return new PostgresUserRepository(jdbc);
    }

    @Bean
    public EquipmentRepository postgresEquipmentRepository(JdbcClient jdbc) {
        //return new PostgresEquipmentRepository(jdbc);
        return new InMemoryEquipmentRepository();
    }

    @Bean
    public CategoryRepository postgresCategoryRepository(JdbcClient jdbc) {
        //return new PostgresCategoryRepository(jdbc);
        return new InMemoryCategoryRepository();
    }

    @Bean
    public BookingRepository postgresBookingRepository(JdbcClient jdbc) {
        //return new PostgresBookingRepository(jdbc);
        return  new InMemoryBookingRepository();
    }

    @Bean
    public ActivityRepository postgresActivityRepository(JdbcClient jdbc) {
        //return new PostgresActivityRepository(jdbc);
        return new InMemoryActivityRepository();
    }
}