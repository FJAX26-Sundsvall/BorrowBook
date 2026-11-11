package se.chasacademy.fjax26.sundsvall.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void shouldStoreResourceIdAndErrorMessage() {
        // Arrange
        UUID resourceId = UUID.randomUUID();

        // Act
        ResourceNotFoundException exception =
                new ResourceNotFoundException(resourceId);

        // Assert
        assertEquals(resourceId, exception.getResourceId());
        assertEquals(
                "Resource not found with ID: " + resourceId,
                exception.getMessage()
        );
    }
}