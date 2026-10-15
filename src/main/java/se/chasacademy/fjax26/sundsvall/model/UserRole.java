package se.chasacademy.fjax26.sundsvall.model;

public enum UserRole {
    MEMBER("Medlem"),
    LEADER("Ledare"),
    ADMIN("Admin");

    private final String friendlyName;

    UserRole(String friendlyName) {
        this.friendlyName = friendlyName;
    }

    @Override
    public String toString() {
        return friendlyName;
    }
}
