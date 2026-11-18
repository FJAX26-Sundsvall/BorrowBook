
package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class ResourceUnavailableException extends RuntimeException {

    public ResourceUnavailableException(UUID resourceId) {
        super("Resource is not available for booking. ID: " + resourceId);
    }
}
