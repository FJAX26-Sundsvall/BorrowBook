package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import se.chasacademy.fjax26.sundsvall.DemoItems;
import se.chasacademy.fjax26.sundsvall.event.BookingEventPublisher;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.service.*;

@Configuration
public class ServiceConfig {

    @Bean
    CommandLineRunner seedDemoData(
            EquipmentService equipmentService,
            CategoryService categoryService,
            UserService userService,
            BookingService bookingService) {
        return args -> new DemoItems(
                equipmentService,
                categoryService,
                userService,
                bookingService
        ).demoItems();
    }

    @Bean
    UserService userService(
            UserRepository repository,
            EquipmentService equipmentService,
            ActivityService activityService) {
        return new UserService(repository, equipmentService, activityService);
    }

    @Bean
    ActivityService activityService(ActivityRepository repository) {
        return new ActivityService(repository);
    }

    @Bean
    CategoryService categoryService(
            CategoryRepository repository, ActivityService activityService) {
        return new CategoryService(repository, activityService);
    }

    @Bean
    EquipmentService equipmentService(
            EquipmentRepository repository,
            CategoryService categoryService,
            ActivityService activityService) {
        return new EquipmentService(repository, categoryService, activityService);
    }

    @Bean
    BookingEventPublisher bookingEventPublisher() {
        return new BookingEventPublisher();
    }

    @Bean
    BookingService bookingService(
            BookingRepository repository,
            ActivityService activityService,
            EquipmentService equipmentService,
            BookingEventPublisher publisher) {
        return new BookingService(
                repository, activityService, equipmentService, publisher);
    }
}

