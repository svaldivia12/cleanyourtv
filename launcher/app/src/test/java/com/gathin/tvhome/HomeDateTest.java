package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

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
    public void spanishIsTheSameOrderWithItsOwnNamesTitleCased() {
        // The locale writes "viernes, 18 diciembre"; Home shows a capital on each name.
        assertEquals("2026-12-18\nViernes, 18 Diciembre",
                HomeDate.titleCase("es",
                        format(HomeDate.patternFor("es"), LocalDate.of(2026, 12, 18), new Locale("es"))));
    }

    @Test
    public void anAccentedWeekdayKeepsItsLetterAndGainsTheCapital() {
        assertEquals("2026-10-21\nMiércoles, 21 Octubre",
                HomeDate.titleCase("es",
                        format(HomeDate.patternFor("es"), LocalDate.of(2026, 10, 21), new Locale("es"))));
    }

    @Test
    public void theIsoDateKeepsItsDigitsAndTheDayItsNumber() {
        assertEquals("2026-01-05\nLunes, 5 Enero",
                HomeDate.titleCase("es",
                        format(HomeDate.patternFor("es"), LocalDate.of(2026, 1, 5), new Locale("es"))));
    }

    @Test
    public void englishKeepsItsOwnCapitalisation() {
        CharSequence english = format(HomeDate.patternFor("en"), LocalDate.of(2026, 12, 18), Locale.ENGLISH);
        assertEquals(english, HomeDate.titleCase("en", english));
        assertEquals(english, HomeDate.titleCase("fr", english));
        assertNull(HomeDate.titleCase("es", null));
    }

    @Test
    public void onlySpanishIsTitleCased() {
        assertTrue(HomeDate.isSpanish("es"));
        assertFalse(HomeDate.isSpanish("en"));
        assertFalse(HomeDate.isSpanish("es-419"));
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
