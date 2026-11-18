package se.chasacademy.fjax26.sundsvall.exceptions;

public class EquipmentNotAvailable extends IllegalStateException {
    public EquipmentNotAvailable(String message) {
        super(message);
    }
}
