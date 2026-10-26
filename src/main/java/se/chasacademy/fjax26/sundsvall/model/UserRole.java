package se.chasacademy.fjax26.sundsvall.model;

public enum UserRole {
    MEMBER("Member", 3),
    LEADER("Leader", 5),
    ADMIN("Admin", 10);

    private final String friendlyName;
    private final int maxActiveBookings;

    UserRole(String friendlyName, int maxActiveBookings) {
        this.friendlyName = friendlyName;
        this.maxActiveBookings = maxActiveBookings;
    }

    public int getMaxActiveBookings() {
        return maxActiveBookings;
    }

    @Override
    public String toString() {
        return friendlyName;
    }
}
