package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.List;
import java.util.UUID;

public class DemoItems {
    EquipmentService equipmentService;
    CategoryService categoryService;
    UserService userService;

    public DemoItems(EquipmentService equipmentService,
                     CategoryService categoryService,
                     UserService userService) {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    public void demoItems() {

        UUID fakeId = UUID.randomUUID();
        UUID fakeId2 = UUID.randomUUID();
        UUID fakeId3 = UUID.randomUUID();

        categoryService.createCategory("BALL", "Ball", fakeId);
        categoryService.createCategory("VEHICLE", "Vehicle", fakeId2);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", fakeId3);

        equipmentService.createEquipment("Soccer ball", "round", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE");
        equipmentService.createEquipment("Yamaha drums", "Bangbang", "MUSIC_INSTRUMENTS");

        userService.createUser("Kalle", "gemäjl.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "gemäjl.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "gemäjl.com, 0701234567", UserRole.LEADER);

        List<User> foundUsers = userService.getUsersByName("Kalle");
        userService.removeUser(foundUsers.getFirst().getId());

        List<Equipment> foundEquipments = equipmentService.getEquipmentByName("Soccer ball");
        equipmentService.removeEquipment(foundEquipments.getFirst().getId());
    }

    public void removeSome() {
        equipmentService.getEquipmentByName("Soccer Ball")
                .stream()
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId())
                );


        userService.getUsersByName("Kalle")
                .stream()
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId())
                );

        categoryService.getCategoryByName("Music Instrument")
                .stream()
                .findFirst()
                .ifPresent(category -> categoryService.removeCategory(category.idName())
                );
    }
}
