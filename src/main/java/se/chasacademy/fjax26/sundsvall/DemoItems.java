package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.Map;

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
        this.equipmentSearchService = equipmentSearchService;
        this.userSearchService = userSearchService;
        this.categorySearchService = categorySearchService;
    }

    public void demoItems() {

        // Moved and created temporary initial Categories inside InMemoryCategoryRepository: seedInitialCategories()

        categoryService.createCategory("BALL", "Ball", fakeId);
        categoryService.createCategory("VEHICLE", "Vehicle", fakeId2);
        categoryService.createCategory("MUSIC_INSTRUMENTS", "Music Instrument", fakeId3);

        equipmentService.markUnderMaintenance(equipmentService.getEquipmentByName("Mazda").getFirst().getId());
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
                .ifPresent(category -> categoryService.removeCategory(category.id())
                );
    }
}
