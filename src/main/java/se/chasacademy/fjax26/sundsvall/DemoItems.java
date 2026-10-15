package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;

public class DemoItems {
    EquipmentService equipmentService;
    CategoryService categoryService;
    PrintOutAllThroughServicesFromRepositories printOutAllServiceFromRepository;
    UserService userService;

    public DemoItems(EquipmentService equipmentService,
                     CategoryService categoryService,
                     UserService userService) {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    public void demoItems() {

        categoryService.createCategory("Boll");
        categoryService.createCategory("Bil");
        categoryService.createCategory("Trummor");

        equipmentService.createEquipment("Fotboll", "rund", "Ball");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "Bil");
        equipmentService.createEquipment("Yamaha trummor", "Bangbang", "Trummor");

        userService.createUser("Kalle", "gemäjl.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "gemäjl.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "gemäjl.com, 0701234567", UserRole.LEADER);

        List<User> foundUsers = userService.getUsersByName("Kalle");
        userService.removeUser(foundUsers.getFirst().getId());

        List<Equipment> foundEquipments = equipmentService.getEquipmentByName("Fotboll");
        equipmentService.removeEquipment(foundEquipments.getFirst().getId());
    }

    public void removeSome() {
        equipmentService.getEquipmentByName("Fotboll")
                .stream()
                .filter(e -> e.getName()
                        .equals("Fotboll"))
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId())
                );


        userService.getUsersByName("Kalle")
                .stream()
                .filter(user -> user.getName()
                        .equals("Kalle"))
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId())
                );

        categoryService.removeCategory("Trummor");
    }
}
