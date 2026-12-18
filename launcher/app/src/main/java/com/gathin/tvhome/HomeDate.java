package com.gathin.tvhome;

/**
 * Home's date in English and Spanish: the ISO date on one line with the weekday and month names under
 * it, "2026-12-18" over "Friday, 18 December". Every other language keeps its own date_format_home, and
 * the clock screensaver and the race times keep date_format.
 */
final class HomeDate {

    /** The line break puts the weekday under the ISO date, as the two-line locales do; MM and dd carry the leading zero. */
    static final String PATTERN = "yyyy-MM-dd\nEEEE, d MMMM";

    private HomeDate() {
    }

    /** PATTERN for English and Spanish (Spain and Latin America both report "es"), null for any other language. */
    static String patternFor(String language) {
        return "en".equals(language) || "es".equals(language) ? PATTERN : null;
    }
}
