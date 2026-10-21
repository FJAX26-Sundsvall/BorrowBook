package se.chasacademy.fjax26.sundsvall;


import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.CategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.EquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryBookingRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryCategoryRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryEquipmentRepository;
import se.chasacademy.fjax26.sundsvall.repository.InMemoryUserRepository;
import se.chasacademy.fjax26.sundsvall.repository.UserRepository;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;
import se.chasacademy.fjax26.sundsvall.service.searchservice.CategorySearchService;
import se.chasacademy.fjax26.sundsvall.service.searchservice.EquipmentSearchService;
import se.chasacademy.fjax26.sundsvall.service.searchservice.UserSearchService;

public class Main {

    static void main() {
        EquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        CategoryRepository categoryRepository = new InMemoryCategoryRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();

        CategoryService categoryService = new CategoryService(categoryRepository);
        UserService userService = new UserService(userRepository);
        BookingService bookingService = new BookingService(bookingRepository);

        EquipmentService equipmentService = new EquipmentService(equipmentRepository, categoryService);
        SearchService<Equipment> equipmentSearchService = new EquipmentSearchService(equipmentService);
        SearchService<User> userSearchService = new UserSearchService(userService);
        SearchService<Category> categorySearchService = new CategorySearchService(categoryService);

        DemoItems demoItems = new DemoItems(
                equipmentService,
                categoryService,
                userService,
                equipmentSearchService,
                userSearchService,
                categorySearchService);

        demoItems.demoItems();
        PrintOutAllThroughServicesFromRepositories.printOutAll(equipmentService, userService, categoryService);

        demoItems.removeSome();
        PrintOutAllThroughServicesFromRepositories.printOutAll(equipmentService, userService, categoryService);

        IO.println("\nGet equipment by category:");
        equipmentSearchService.getByCategory("BALL").forEach(IO::println);
        equipmentSearchService.getByCategory("VEHICLE").forEach(IO::println);
        equipmentSearchService.getByCategory("MUSIC_INSTRUMENTS").forEach(IO::println);
    }

}
