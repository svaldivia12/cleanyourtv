package com.gathin.btconnect;

import android.bluetooth.BluetoothAdapter;

/**
 * What the panel's header says and shows for each adapter state.
 *
 * <p>Only the header: the panel does not switch Bluetooth. Android 13 and newer refuse {@code enable} and
 * {@code disable} to ordinary apps, and on a TV whose remote is Bluetooth, switching the radio off is what would
 * take the remote away - so the panel lists, pairs and connects devices and leaves the radio to the TV.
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
}
