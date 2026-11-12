package se.chasacademy.fjax26.sundsvall.model;

/// Role of a [User]. Each role carries a friendly name (returned by `toString()`)
/// and the maximum number of active bookings the user may hold at once.
/// `ADMIN` additionally unlocks administrative operations such as viewing the activity log.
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

    /// Returns how many active bookings a user with this role may have at the same time.
    ///
    /// @return Maximum number of concurrent active bookings.
    public int getMaxActiveBookings() {
        return maxActiveBookings;
    }

    @Override
    public String toString() {
        return friendlyName;
    }
}
