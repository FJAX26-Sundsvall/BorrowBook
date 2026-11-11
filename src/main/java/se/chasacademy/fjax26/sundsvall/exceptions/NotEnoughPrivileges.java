package se.chasacademy.fjax26.sundsvall.exceptions;

public class NotEnoughPrivileges extends IllegalArgumentException {
    public NotEnoughPrivileges(String message) {
        super(message);
    }
}
