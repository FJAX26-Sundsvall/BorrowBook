
package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(UUID resourceId) {
        super("Resource not found with ID: " + resourceId);
    }
}
