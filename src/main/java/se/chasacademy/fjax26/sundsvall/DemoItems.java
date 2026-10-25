package se.chasacademy.fjax26.sundsvall;

import se.chasacademy.fjax26.sundsvall.model.EquipmentStatus;
import se.chasacademy.fjax26.sundsvall.model.UserRole;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.SearchService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.util.Map;

public class DemoItems {
    private final EquipmentService equipmentService;
    private final CategoryService categoryService;
    private final UserService userService;


    public DemoItems(EquipmentService equipmentService,
                     CategoryService categoryService,
                     UserService userService)
    {

        this.equipmentService = equipmentService;
        this.categoryService = categoryService;
        this.userService = userService;

    }

    public void demoItems() {

        // Moved and created temporary initial Categories inside InMemoryCategoryRepository: seedInitialCategories()

        equipmentService.createEquipment("Fotboll", "rund", "SPORT", "Adidas", "Unisport", Map.of("size", "M"));
        equipmentService.createEquipment("Baseboll", "liten och hård", "SPORT", "Nike", "Sport & Frtidsgrossisten", Map.of("size", "M"));
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE_CAR", "Mazda", "Auto Center", Map.of("color", "Red"));
        equipmentService.createEquipment("Volvo", "Bra bil", "VEHICLE_CAR", "Volvo", "Auto Center", Map.of("color", "Blue"));
        equipmentService.createEquipment("Yamaha trummor", "Bangbang", "MUSIC_INSTRUMENTS", "Yamaha", "Music Store", Map.of("size", "Large"));
        equipmentService.createEquipment("Gibson Gitarr", "Plinkplonk", "MUSIC_INSTRUMENTS", "Gibson", "Music Store", Map.of("size", "Medium"));
        equipmentService.createEquipment("Soccer ball", "round", "SPORT", null, null, null);
        equipmentService.createEquipment("Mazda", "Zoomzoom", "VEHICLE_CAR", "Mazda", null, Map.of("color", "white", "doors", 5));
        equipmentService.createEquipment("Yamaha drums", "Bangbang", "MUSIC_INSTRUMENTS", null, null, null);

        SearchService.getByName(equipmentService, "Mazda")
                .getFirst()
                .setStatus(EquipmentStatus.BOOKED);

        userService.createUser("Kalle", "gemäjl.com, 0701234567", UserRole.MEMBER);
        userService.createUser("Mr Admin", "gemäjl.com, 0701234567", UserRole.ADMIN);
        userService.createUser("Mr Leader", "gemäjl.com, 0701234567", UserRole.LEADER);

    }

    public void removeSome() {
        SearchService.getByName(equipmentService, "Soccer Ball")
                .stream()
                .findFirst()
                .ifPresent(equipment -> equipmentService.removeEquipment(equipment.getId())
                );


        SearchService.getByName(userService, "Kalle")
                .stream()
                .findFirst()
                .ifPresent(user -> userService.removeUser(user.getId())
                );

        SearchService.getByName(categoryService, "Music Instrument")
                .stream()
                .findFirst()
                .ifPresent(category -> categoryService.removeCategory(category.id())
                );
    }
}
