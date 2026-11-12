package se.chasacademy.fjax26.sundsvall.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class DateFormatter {

    private DateFormatter() {}

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());
}