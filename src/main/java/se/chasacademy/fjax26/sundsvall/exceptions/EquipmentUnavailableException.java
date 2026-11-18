
package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class EquipmentUnavailableException extends RuntimeException {

    public EquipmentUnavailableException(UUID resourceId) {
        super("Equipment is not available for booking. ID: " + resourceId);
    }
}
