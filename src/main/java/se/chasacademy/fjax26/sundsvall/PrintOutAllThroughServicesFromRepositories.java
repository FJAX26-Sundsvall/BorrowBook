package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

public class PrintOutAllThroughServicesFromRepositories {
    public static void printOutAll(EquipmentService equipmentService, UserService userService, CategoryService categoryService) {
        IO.println("\nEquipment in Repo:\n");
        equipmentService.getAll().forEach(IO::println);
        IO.println("\nRegistered Users:\n");
        userService.getAll().forEach(IO::println);
        IO.println("\nCategories:\n");
        categoryService.getCategories().forEach(IO::println);
    }
}
