package com.gathin.tvhome;

/**
 * Home's date in English and Spanish: the ISO date on one line with the weekday and month names under
 * it, "2026-12-18" over "Friday, 18 December", and the Spanish names title-cased ("Viernes, 18
 * Diciembre") because that locale writes them in lower case. Every other language keeps its own
 * date_format_home, and the clock screensaver and the race times keep date_format.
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

    /** Spanish writes its weekday and month names in lower case ("viernes, 18 diciembre"); Home shows a capital on each. */
    static boolean isSpanish(String language) {
        return "es".equals(language);
    }

    /**
     * The Spanish names with a capital on each word, "viernes, 18 diciembre" to "Viernes, 18 Diciembre".
     * Only the first character of a word is touched, so the ISO date above them keeps its digits and the
     * accented letters come out as they went in ("miércoles" to "Miércoles"). Any other language, and a
     * null text, comes back exactly as it arrived.
     */
    static CharSequence titleCase(String language, CharSequence text) {
        if (text == null || !isSpanish(language)) return text;
        StringBuilder out = new StringBuilder(text.length());
        boolean wordStart = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            out.append(wordStart ? Character.toUpperCase(c) : c);
            wordStart = !Character.isLetterOrDigit(c);
        }
        return out.toString();
    }
}
