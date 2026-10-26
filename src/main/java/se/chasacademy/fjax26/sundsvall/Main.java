package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.*;
import se.chasacademy.fjax26.sundsvall.service.*;

public class Main {

    static void main() {
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        ActivityRepository activityRepository = new InMemoryActivityRepository();

        CategoryService categoryService = new CategoryService(categoryRepository);
        UserService userService = new UserService(userRepository);
        ActivityService activityService = new ActivityService(activityRepository);

        BookingService bookingService = new BookingService(new InMemoryBookingRepository(), activityService);
        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);

        DemoItems demoItems = new DemoItems(
                equipmentService,
                categoryService,
                userService);

        demoItems.demoItems();


        Equipment equipment = equipmentService.getEquipmentByName("Fotboll").getFirst();
        User user = userService.getUsersByName("Kalle").getFirst();

        bookingService.createBooking(
                equipment,
                user,
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now().plusDays(7)
        );


        PrintOutAllThroughServicesFromRepositories.printOutAll(equipmentService, userService, categoryService);

        demoItems.removeSome();
        PrintOutAllThroughServicesFromRepositories.printOutAll(equipmentService, userService, categoryService);

        IO.println("\nGet equipment by category:");
        equipmentService.getEquipmentByCategory("BALL").forEach(IO::println);
        equipmentService.getEquipmentByCategory("VEHICLE").forEach(IO::println);
        equipmentService.getEquipmentByCategory("MUSIC_INSTRUMENTS").forEach(IO::println);


        User admin = userService.getUsersByName("Mr Admin").getFirst();

        IO.println("\n=== Latest activities ===");

        for (String activity : activityService.getFormattedActivitiesForAdmin(admin)) {
            System.out.println(activity);
        }

    }

}
