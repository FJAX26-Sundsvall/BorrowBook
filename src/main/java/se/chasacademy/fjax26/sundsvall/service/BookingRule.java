package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public record BookingRule(
        BiPredicate<Equipment, User> condition,
        BiFunction<Equipment, User, String> errorMessage
) {

    public void ruleCheck(Equipment equipment, User user) {
        if (!condition.test(equipment, user)) {
            throw new IllegalStateException(errorMessage.apply(equipment, user));
        }
    }
}