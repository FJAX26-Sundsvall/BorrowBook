package se.chasacademy.fjax26.sundsvall.service;

import se.chasacademy.fjax26.sundsvall.model.Equipment;
import se.chasacademy.fjax26.sundsvall.model.User;

import java.util.function.BiFunction;
import java.util.function.BiPredicate;

/// A single business rule that must hold before a booking can be created.
///
/// Pairs a condition with a function that produces the error message when the condition fails,
/// so rules can be declared as data and evaluated in sequence by [BookingService].
///
/// @param condition    Predicate that returns `true` when the booking is allowed.
/// @param errorMessage Produces the message for the exception thrown when the condition fails.
public record BookingRule(
        BiPredicate<Equipment, User> condition,
        BiFunction<Equipment, User, String> errorMessage
) {

    /// Evaluates the rule and fails loudly if it is violated.
    ///
    /// @param equipment Equipment being booked.
    /// @param user      User making the booking.
    /// @throws IllegalStateException if the condition is not met; the message comes from `errorMessage`.
    public void ruleCheck(Equipment equipment, User user) {
        if (!condition.test(equipment, user)) {
            throw new IllegalStateException(errorMessage.apply(equipment, user));
        }
    }
}