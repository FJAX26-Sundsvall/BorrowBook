
package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class EquipmentNotFoundException extends RuntimeException {

    public EquipmentNotFoundException(UUID resourceId) {
        super("Equipment not found with ID: " + resourceId);
    }
}
