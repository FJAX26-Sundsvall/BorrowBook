package se.chasacademy.fjax26.sundsvall.exception;

import java.util.UUID;

public class InvalidMemberStateException extends RuntimeException {

    private final UUID customerId;
    private final String memberState;

    public InvalidMemberStateException(UUID customerId, String memberState) {
        super("Member " + customerId +
                " cannot perform this action. Current state: " + memberState);
        this.customerId = customerId;
        this.memberState = memberState;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getMemberState() {
        return memberState;
    }
}