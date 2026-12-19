package com.gathin.tvhome;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.TextClock;

/**
 * The date under Home's clock. English and Spanish build it from {@link HomeDate#PATTERN}; Spanish names
 * come out of the locale in lower case ("viernes, 18 diciembre"), so this clock puts a capital on each
 * word as it sets the text, which also covers every minute the clock redraws itself. Any other language
 * keeps its own date_format_home untouched, and the screensaver and the race times keep date_format.
 */
public class HomeDateClock extends TextClock {

    public HomeDateClock(Context context) {
        this(context, null);
    }

    public HomeDateClock(Context context, AttributeSet attrs) {
        super(context, attrs);
        // The layout's textAllCaps would turn the title case into full caps; Spanish wants "Viernes", not
        // "VIERNES". Off for Spanish only, so English and the other locales keep the layout as it is.
        if (HomeDate.isSpanish(language())) setAllCaps(false);
    }

    @Override
    public void setText(CharSequence text, BufferType type) {
        super.setText(HomeDate.titleCase(language(), text), type);
    }

    /** The device's language, "" before the context is ready (TextView sets its own text in the constructor). */
    private String language() {
        Context context = getContext();
        if (context == null) return "";
        return context.getResources().getConfiguration().getLocales().get(0).getLanguage();
    }
}
