package com.gathin.btconnect;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** What each device row says, with and without a request waiting for A2DP's answer. */
public class LabelsTest {
    @Test
    public void theLineOnlyStatesWhatA2dpHas() {
        assertEquals(R.string.connected, Labels.state(true));
        assertEquals(R.string.not_connected, Labels.state(false));
    }

    @Test
    public void aWaitingRequestMovesTheActionNotTheLine() {
        assertEquals(R.string.connect, Labels.action(false, null));
        assertEquals(R.string.disconnect, Labels.action(true, null));
        assertEquals(R.string.connecting, Labels.action(false, true));
        assertEquals(R.string.disconnecting, Labels.action(true, false));
    }

    @Test
    public void aWaitingRequestKeepsSayingSoWhileTheOtherSideLands() {
        // Connected already, but the disconnect asked for is still in flight.
        assertEquals(R.string.disconnecting, Labels.action(true, false));
        // Not connected yet, but the connect asked for is still in flight.
        assertEquals(R.string.connecting, Labels.action(false, true));
    }
}
