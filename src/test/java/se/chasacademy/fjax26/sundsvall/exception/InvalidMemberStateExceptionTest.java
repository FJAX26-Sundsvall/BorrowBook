package se.chasacademy.fjax26.sundsvall.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InvalidMemberStateExceptionTest {

    @Test
    void shouldStoreCustomerIdMemberStateAndErrorMessage() {
        // Arrange
        UUID customerId = UUID.randomUUID();
        String memberState = "SUSPENDED";

        // Act
        InvalidMemberStateException exception =
                new InvalidMemberStateException(customerId, memberState);

        // Assert
        assertEquals(customerId, exception.getCustomerId());
        assertEquals(memberState, exception.getMemberState());
        assertEquals(
                "Member " + customerId +
                        " cannot perform this action. Current state: " + memberState,
                exception.getMessage()
        );
    }
}