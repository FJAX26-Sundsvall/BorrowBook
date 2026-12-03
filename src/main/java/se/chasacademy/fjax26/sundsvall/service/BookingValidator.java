package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.exceptions.BookingLimitExceededException;
import se.chasacademy.fjax26.sundsvall.exceptions.EquipmentUnavailableException;
import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;
import se.chasacademy.fjax26.sundsvall.repository.BookingRepository;

import java.util.List;
import java.util.Objects;

public class BookingValidator {

    private final BookingRepository repository;
    private final List<BookingRule> rules;

    public BookingValidator(BookingRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository cannot be null");
        this.rules = createRules();
    }

    public void validateCreate(List<Equipment> equipments, User user) {
        equipments.forEach(equipment -> createRules().forEach(rule -> rule.ruleCheck(equipment, user)));
    }



    private List<BookingRule> createRules() {
        return List.of(
                new BookingRule(
                        (equipment, _) -> equipment.isAvailable(),
                        (equipment, _) -> new EquipmentUnavailableException(equipment.getId())
                ),
                new BookingRule(
                        (_, user) -> repository.countActiveBookingsByCustomerId(user.getId())
                                < user.getRole().getMaxActiveBookings(),
                        (_, user) -> new BookingLimitExceededException(
                                user.getId(), user.getRole().getMaxActiveBookings())
                )
        );

    }
}
