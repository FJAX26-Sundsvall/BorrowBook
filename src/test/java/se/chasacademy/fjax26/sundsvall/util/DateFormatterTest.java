package se.chasacademy.fjax26.sundsvall.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.UnsupportedTemporalTypeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * DATE_FORMATTER writes a time the way a person reads it, "2026-11-12
 * 09:53:27". It is used for two kinds of time: the booking's own dates
 * (LocalDateTime, already local) and the moment of an event (Instant, UTC),
 * which it moves to the computer's time zone on the way out.
 */
class DateFormatterTest {

    @Test
    void aLocalDateTimeIsWrittenAsItStands() {
        // Arrange
        LocalDateTime time = LocalDateTime.of(2026, 11, 12, 9, 53, 27);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(time);

        // Assert
        assertEquals("2026-11-12 09:53:27", text);
    }

    @Test
    void singleDigitsAreFilledWithZeros() {
        // Arrange
        LocalDateTime time = LocalDateTime.of(2026, 1, 2, 3, 4, 5);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(time);

        // Assert
        assertEquals("2026-01-02 03:04:05", text);
    }

    @Test
    void theClockHasTwentyFourHours() {
        // Arrange
        LocalDateTime afternoon = LocalDateTime.of(2026, 11, 12, 15, 30, 0);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(afternoon);

        // Assert
        assertEquals("2026-11-12 15:30:00", text);
    }

    @Test
    void midnightIsZeroNotTwentyFour() {
        // Arrange
        LocalDateTime midnight = LocalDateTime.of(2026, 11, 12, 0, 0, 0);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(midnight);

        // Assert
        assertEquals("2026-11-12 00:00:00", text);
    }

    @Test
    void theLastWeekOfTheYearKeepsItsYear() {
        // Arrange
        // The Monday of the week that holds New Year's Day. With the pattern
        // "YYYY" (the year of the week) it would be written as 2025.
        LocalDateTime time = LocalDateTime.of(2024, 12, 30, 23, 59, 59);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(time);

        // Assert
        assertEquals("2024-12-30 23:59:59", text);
    }

    @Test
    void fractionsOfASecondAreLeftOut() {
        // Arrange
        LocalDateTime time = LocalDateTime.of(2026, 11, 12, 9, 53, 27, 999_999_999);

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(time);

        // Assert
        assertEquals("2026-11-12 09:53:27", text);
    }

    @Test
    void anInstantIsWrittenInTheComputersTimeZone() {
        // Arrange
        Instant moment = Instant.parse("2026-11-12T08:53:27Z");
        LocalDateTime local = LocalDateTime.ofInstant(moment, ZoneId.systemDefault());

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(moment);

        // Assert
        assertEquals(DateFormatter.DATE_FORMATTER.format(local), text);
    }

    @Test
    void anInstantIsNotJustWrittenAsUtc() {
        // Arrange
        Instant moment = Instant.parse("2026-07-01T12:00:00Z");
        ZoneOffset offset = ZoneId.systemDefault().getRules().getOffset(moment);
        String expected = DateFormatter.DATE_FORMATTER.format(
                LocalDateTime.of(2026, 7, 1, 12, 0, 0).plusSeconds(offset.getTotalSeconds()));

        // Act
        String text = DateFormatter.DATE_FORMATTER.format(moment);

        // Assert
        // In Sweden in July this is 14:00:00, two hours after UTC.
        assertEquals(expected, text);
    }

    @Test
    void aDateWithoutATimeCanNotBeWritten() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 11, 12);

        // Act
        Executable act = () -> DateFormatter.DATE_FORMATTER.format(date);

        // Assert
        assertThrows(UnsupportedTemporalTypeException.class, act);
    }
}
