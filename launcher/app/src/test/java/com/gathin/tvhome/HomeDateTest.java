package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.junit.Test;

/** Home's date in English and Spanish, with the ISO date above the weekday; other languages keep their own. */
public class HomeDateTest {

    private static String format(String pattern, LocalDate day, Locale locale) {
        return DateTimeFormatter.ofPattern(pattern, locale).format(day);
    }

    @Test
    public void englishIsTheIsoDateOverTheWeekdayAndTheMonth() {
        assertEquals("2026-12-18\nFriday, 18 December",
                format(HomeDate.patternFor("en"), LocalDate.of(2026, 12, 18), Locale.ENGLISH));
    }

    @Test
    public void spanishIsTheSameOrderWithItsOwnNames() {
        // The header uppercases the line (textAllCaps), so compare what the TV shows.
        assertEquals("2026-12-18\nVIERNES, 18 DICIEMBRE",
                format(HomeDate.patternFor("es"), LocalDate.of(2026, 12, 18), new Locale("es"))
                        .toUpperCase(new Locale("es")));
    }

    @Test
    public void theMonthAndTheDayKeepTheirLeadingZero() {
        assertEquals("2026-01-05\nMonday, 5 January",
                format(HomeDate.patternFor("en"), LocalDate.of(2026, 1, 5), Locale.ENGLISH));
    }

    @Test
    public void otherLanguagesKeepTheirOwnDate() {
        assertNull(HomeDate.patternFor("fr"));
        assertNull(HomeDate.patternFor("de"));
        assertNull(HomeDate.patternFor("pt"));
        assertNull(HomeDate.patternFor(""));
    }
}
