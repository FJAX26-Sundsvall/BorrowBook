package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.Category;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.UUID;

public class DemoItems {
    EquipmentService equipmentService;
    CategoryService categoryService;
    UserService userService;
    SearchService<Equipment> equipmentSearchService;
    SearchService<User> userSearchService;
    SearchService<Category> categorySearchService;

    public DemoItems(EquipmentService equipmentService,
                     CategoryService categoryService,
                     UserService userService,
                     SearchService<Equipment> equipmentSearchService,
                     SearchService<User> userSearchService,
                     SearchService<Category> categorySearchService)
    {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.equipmentSearchService = equipmentSearchService;
        this.userSearchService = userSearchService;
        this.categorySearchService = categorySearchService;
    }

    public void demoItems() {

        UUID fakeId = UUID.randomUUID();
        UUID fakeId2 = UUID.randomUUID();
        UUID fakeId3 = UUID.randomUUID();

        categoryService.createCategory("BALL", "Ball", fakeId);
        categoryService.createCategory("VEHICLE", "Vehicle", fakeId2);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", fakeId3);

        equipmentService.createEquipment("Fotboll", "rund", "BALL");
        equipmentService.createEquipment("Baseboll", "liten och hård", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE");
        equipmentService.createEquipment("Volvo", "Bra bil", "VEHICLE");
        equipmentService.createEquipment("Yamaha trummor", "Bangbang", "MUSIC_INSTRUMENTS");
        equipmentService.createEquipment("Gibson Gitarr", "Plinkplonk", "MUSIC_INSTRUMENTS");
        equipmentService.createEquipment("Soccer Ball", "round", "BALL");
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE");
        equipmentService.createEquipment("Yamaha drums", "Bangbang", "MUSIC_INSTRUMENTS");

        equipmentSearchService.getByName("Mazda")
                .getFirst()
                .setAvailable(false);

        userService.createUser("Kalle", "gemäjl.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "gemäjl.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "gemäjl.com, 0701234567", UserRole.LEADER);

    }

    public void removeSome() {
        equipmentSearchService.getByName("Soccer Ball")
                .stream()
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId())
                );


        userSearchService.getByName("Kalle")
                .stream()
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId())
                );

        categorySearchService.getByName("Music Instrument")
                .stream()
                .findFirst()
                .ifPresent(category -> categoryService.removeCategory(category.idName())
                );
    }
}
