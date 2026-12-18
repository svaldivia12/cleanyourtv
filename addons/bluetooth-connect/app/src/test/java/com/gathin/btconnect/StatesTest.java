package com.gathin.btconnect;

import static org.junit.Assert.assertEquals;

import android.bluetooth.BluetoothAdapter;

import org.junit.Test;

/** The table behind the panel's header, for each adapter state. */
public class StatesTest {
    @Test
    public void wordsFollowTheAdapter() {
        assertEquals(R.string.state_on, States.words(BluetoothAdapter.STATE_ON));
        assertEquals(R.string.state_off, States.words(BluetoothAdapter.STATE_OFF));
        assertEquals(R.string.state_turning_on, States.words(BluetoothAdapter.STATE_TURNING_ON));
        assertEquals(R.string.state_turning_off, States.words(BluetoothAdapter.STATE_TURNING_OFF));
        assertEquals(R.string.state_no_adapter, States.words(States.NONE));
    }

    @Test
    public void theIconFollowsTheAdapter() {
        assertEquals(R.drawable.ic_on, States.icon(BluetoothAdapter.STATE_ON));
        assertEquals(R.drawable.ic_on, States.icon(BluetoothAdapter.STATE_TURNING_ON));
        assertEquals(R.drawable.ic_off, States.icon(BluetoothAdapter.STATE_OFF));
        assertEquals(R.drawable.ic_off, States.icon(BluetoothAdapter.STATE_TURNING_OFF));
        assertEquals(R.drawable.ic_off, States.icon(States.NONE));
    }
}
