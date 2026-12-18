package com.gathin.btconnect;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * One speaker or headphones in the panel: its name and state on the left, the action it runs on the right; OK runs
 * it. Built in code because the rows come and go with the bonded device list.
 *
 * <p>The row is the focusable view, not its labels, so a colour selector on a label never sees state_focused: the
 * colours are swapped here, on the row's own focus change, as the panel's white focused fill comes in.
 */
final class Row extends LinearLayout {
    private static final int INK = 0xFFFFFFFF;          // the name and the action, white on the glass
    private static final int INK_DIM = 0x99FFFFFF;      // the state line under the name
    private static final int FOCUSED_INK = 0xFF111111;  // both, dark on the focused white fill
    private static final int FOCUSED_DIM = 0x99111111;

    private final TextView name;
    private final TextView state;
    private final TextView action;

    Row(Context context, String deviceName, String description, String actionLabel, Runnable onClick) {
        super(context);
        float dp = context.getResources().getDisplayMetrics().density;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int ph = Math.round(14 * dp), pv = Math.round(11 * dp);
        setPadding(ph, pv, ph, pv);
        setBackgroundResource(R.drawable.row);
        setFocusable(true);
        setClickable(true);
        setOnClickListener(v -> onClick.run());

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(VERTICAL);
        name = new TextView(context);
        name.setText(deviceName);
        name.setTextSize(16);
        text.addView(name);
        state = new TextView(context);
        state.setTextSize(13);
        state.setPadding(0, Math.round(2 * dp), Math.round(12 * dp), 0);
        text.addView(state);
        addView(text, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        action = new TextView(context);
        action.setTextSize(15);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        action.setGravity(Gravity.END);
        addView(action, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

        setState(description, actionLabel);
        ink(false);
        setOnFocusChangeListener((v, focused) -> ink(focused));
    }

    /** The line under the name ("Connected") and the action on the right ("Disconnect"); null leaves one out. */
    void setState(String description, String actionLabel) {
        state.setText(description == null ? "" : description);
        state.setVisibility(description == null || description.isEmpty() ? GONE : VISIBLE);
        action.setText(actionLabel == null ? "" : actionLabel);
        action.setVisibility(actionLabel == null || actionLabel.isEmpty() ? GONE : VISIBLE);
    }

    private void ink(boolean focused) {
        name.setTextColor(focused ? FOCUSED_INK : INK);
        action.setTextColor(focused ? FOCUSED_INK : INK);
        state.setTextColor(focused ? FOCUSED_DIM : INK_DIM);
    }
}
