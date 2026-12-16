package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.web.bind.annotation.*;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.service.BookingService;
import se.chasacademy.fjax26.sundsvall.service.CategoryService;
import se.chasacademy.fjax26.sundsvall.service.EquipmentService;
import se.chasacademy.fjax26.sundsvall.service.UserService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/equipment")
public class EquipmentController {
    private final BookingService bookingService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final CategoryService categoryService;

    EquipmentController(
            BookingService bookingService,
            EquipmentService equipmentService,
            UserService userService,
            CategoryService categoryService) {
        this.bookingService = bookingService;
        this.equipmentService = equipmentService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/available")
    List<Equipment> getAvailableEquipment(
            @RequestParam LocalDateTime bookingDate,
            @RequestParam LocalDateTime dueDate) {
        return bookingService.getAvailableEquipment(bookingDate, dueDate);
    }

    @GetMapping("/all_equipment")
    List<Equipment> getAllEquipment() {
        return equipmentService.getAll();
    }

    @PostMapping("create_equipment")
    Equipment create_equipment(
            @RequestParam String userId,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String categoryId,
            @RequestParam String manufacturer,
            @RequestParam String supplier,
            @RequestParam Map<String, Object> attributes,
            @RequestParam LocalDate purchaseDate,
            @RequestParam int warrantyDurationMonths) {

        User performedBy = userService.getUserById(UUID.fromString(userId));

        return equipmentService.createEquipment(performedBy, name, description, categoryId, manufacturer, supplier, attributes, purchaseDate, warrantyDurationMonths);
    }
}
