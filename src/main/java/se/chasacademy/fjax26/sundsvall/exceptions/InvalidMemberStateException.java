
package se.chasacademy.fjax26.sundsvall.exceptions;

import java.util.UUID;

public class InvalidMemberStateException extends RuntimeException {

    public InvalidMemberStateException(UUID customerId, String memberState) {
        super("Member " + customerId +
                " cannot perform this action. Current state: " + memberState);
    }
}
