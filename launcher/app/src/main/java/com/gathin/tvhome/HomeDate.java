package com.gathin.tvhome;

/**
 * Home's date in English and Spanish: the weekday and month names with the ISO date after them, on one
 * line, "Friday, 18 December [2026-12-18]". Every other language keeps its own date_format_home, and the
 * clock screensaver and the race times keep date_format.
 */
final class HomeDate {

    /** The brackets are quoted so the formatter prints them; MM and dd carry the leading zero. */
    static final String PATTERN = "EEEE, d MMMM '['yyyy-MM-dd']'";

    private HomeDate() {
    }

    /** PATTERN for English and Spanish (Spain and Latin America both report "es"), null for any other language. */
    static String patternFor(String language) {
        return "en".equals(language) || "es".equals(language) ? PATTERN : null;
    }
}
