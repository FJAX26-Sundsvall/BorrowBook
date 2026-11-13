package se.chasacademy.fjax26.sundsvall.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/// Shared date/time formatting for console output. Not instantiable.
public class DateFormatter {

    /// Prevents instantiation; all members are static.
    private DateFormatter() {}

    /// Formatter producing `yyyy-MM-dd HH:mm:ss` in the system default time zone.
    /// Because a zone is attached it can format both `Instant` and `LocalDateTime` values.
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());
}