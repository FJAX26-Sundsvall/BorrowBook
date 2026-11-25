package se.chasacademy.fjax26.sundsvall.model;

import java.util.EnumSet;
import java.util.Set;

public enum UserRole {
    MEMBER("Member", 3, Set.of()),
    LEADER("Leader", 5, Set.of(
            Permission.MANAGE_BOOKINGS,
            Permission.MANAGE_EQUIPMENT,
            Permission.VIEW_REPORTS_AND_LOGS
    )),
    ADMIN("Admin", 10, EnumSet.allOf(Permission.class));

    private final String friendlyName;
    private final int maxActiveBookings;
    private final Set<Permission> permissions;

    UserRole(String friendlyName, int maxActiveBookings, Set<Permission> permissions) {
        this.friendlyName = friendlyName;
        this.maxActiveBookings = maxActiveBookings;
        this.permissions = permissions;
    }

    public int getMaxActiveBookings() {
        return maxActiveBookings;
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    @Override
    public String toString() {
        return friendlyName;
    }
}
