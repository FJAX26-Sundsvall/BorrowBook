package se.chasacademy.fjax26.sundsvall.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ResourceUnavailableExceptionTest {

    @Test
    void shouldStoreResourceIdAndErrorMessage() {
        // Arrange
        UUID resourceId = UUID.randomUUID();

        // Act
        ResourceUnavailableException exception =
                new ResourceUnavailableException(resourceId);

        // Assert
        assertEquals(resourceId, exception.getResourceId());
        assertEquals(
                "Resource is not available for booking. ID: " + resourceId,
                exception.getMessage()
        );
    }
}