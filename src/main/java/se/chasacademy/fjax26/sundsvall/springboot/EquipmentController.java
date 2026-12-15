package se.chasacademy.fjax26.sundsvall.springboot;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.service.BookingService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/equipment")
public class EquipmentController {
    private final BookingService bookingService;

    EquipmentController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/available")
    List<Equipment> getAvailableEquipment(
            @RequestParam LocalDateTime bookingDate,
            @RequestParam LocalDateTime dueDate) {
        return bookingService.getAvailableEquipment(bookingDate, dueDate);
    }

}
