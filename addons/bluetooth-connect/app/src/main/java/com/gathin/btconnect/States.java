package com.gathin.btconnect;

import android.bluetooth.BluetoothAdapter;

/**
 * What the panel's header says for each adapter state, and when an app may switch Bluetooth itself.
 *
 * <p>Taken from the Bluetooth Toggle add-on, which solved this for Android 13: from there {@code enable} and
 * {@code disable} are refused to ordinary apps, so turning on goes through Android's own prompt and turning off is
 * left to the TV's settings.
 */
final class States {
    /** No adapter at all (the TV has no Bluetooth). */
    static final int NONE = -1;

    private States() { }

    static int words(int state) {
        switch (state) {
            case BluetoothAdapter.STATE_ON: return R.string.state_on;
            case BluetoothAdapter.STATE_TURNING_ON: return R.string.state_turning_on;
            case BluetoothAdapter.STATE_TURNING_OFF: return R.string.state_turning_off;
            case BluetoothAdapter.STATE_OFF: return R.string.state_off;
            default: return R.string.state_no_adapter;
        }
    }

    static int icon(int state) {
        return state == BluetoothAdapter.STATE_ON || state == BluetoothAdapter.STATE_TURNING_ON
                ? R.drawable.ic_on : R.drawable.ic_off;
    }

    /** The switch row's label: Turn off while on (or turning on), Turn on otherwise. */
    static int action(int state) {
        return state == BluetoothAdapter.STATE_ON || state == BluetoothAdapter.STATE_TURNING_ON
                ? R.string.turn_off : R.string.turn_on;
    }

    /** On or off, not on the way: only then is a switch sent. */
    static boolean settled(int state) {
        return state == BluetoothAdapter.STATE_ON || state == BluetoothAdapter.STATE_OFF;
    }

    /**
     * BluetoothAdapter.enable and disable work for ordinary apps up to Android 12L (API 32). From Android 13 they
     * return false: turning on goes through Android's own prompt then, and turning off is left to Settings.
     */
    static boolean appsMaySwitch(int sdk) {
        return sdk <= 32;
    }

    /** Whether the panel can offer to switch Bluetooth at all: no switch row without an adapter. */
    static boolean switchable(int state) {
        return state != NONE;
    }
}
