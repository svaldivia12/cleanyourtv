package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.junit.Test;

/** Home's date in English and Spanish, with the ISO date in brackets; other languages keep their own. */
public class HomeDateTest {

    private static String format(String pattern, LocalDate day, Locale locale) {
        return DateTimeFormatter.ofPattern(pattern, locale).format(day);
    }

    @Test
    public void englishIsTheWeekdayTheMonthAndTheIsoDate() {
        assertEquals("Friday, 18 December [2026-12-18]",
                format(HomeDate.patternFor("en"), LocalDate.of(2026, 12, 18), Locale.ENGLISH));
    }

    @Test
    public void spanishIsTheSameOrderWithItsOwnNames() {
        // The header uppercases the line (textAllCaps), so compare what the TV shows.
        assertEquals("VIERNES, 18 DICIEMBRE [2026-12-18]",
                format(HomeDate.patternFor("es"), LocalDate.of(2026, 12, 18), new Locale("es"))
                        .toUpperCase(new Locale("es")));
    }

    @Test
    public void theMonthAndTheDayKeepTheirLeadingZero() {
        assertEquals("Monday, 5 January [2026-01-05]",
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
