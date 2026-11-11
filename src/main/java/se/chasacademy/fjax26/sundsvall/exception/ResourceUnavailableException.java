
package se.chasacademy.fjax26.sundsvall.exception;

import java.util.UUID;

public class ResourceUnavailableException extends RuntimeException {

    private final UUID resourceId;

    public ResourceUnavailableException(UUID resourceId) {
        super("Resource is not available for booking. ID: " + resourceId);
        this.resourceId = resourceId;
    }

    public UUID getResourceId() {
        return resourceId;
    }
}
