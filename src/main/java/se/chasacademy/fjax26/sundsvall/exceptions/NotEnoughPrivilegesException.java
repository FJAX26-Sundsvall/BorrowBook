package se.chasacademy.fjax26.sundsvall.exceptions;

public class NotEnoughPrivilegesException extends IllegalArgumentException {
    public NotEnoughPrivilegesException(String message) {
        super(message);
    }
}
