package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

public class PrintOutAllThroughServicesFromRepositories {
    public static void printOutAll(EquipmentService equipmentService, UserService userService, CategoryService categoryService) {
        IO.println("Equipment:");
        equipmentService.getAll().forEach(IO::println);
        IO.println("Users:");
        userService.getAll().forEach(IO::println);
        IO.println("Categories:");
        categoryService.getAll().forEach(IO::println);
    }
}
