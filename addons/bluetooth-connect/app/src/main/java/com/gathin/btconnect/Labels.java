package com.gathin.btconnect;

/**
 * What a device row says: the line under the name, and the action on the right.
 *
 * <p>The line only ever states what A2DP has: Connected or Not connected. The action carries the request in
 * flight, so a slow speaker shows Connecting… or Disconnecting… on the button rather than a line that looks
 * like a state.
 */
final class Labels {
    private Labels() { }

    /** The line under the name. */
    static int state(boolean connected) {
        return connected ? R.string.connected : R.string.not_connected;
    }

    /**
     * The action on the right. {@code pending} is null when nothing was asked, true when a connect is waiting
     * for A2DP's answer, false when a disconnect is.
     */
    static int action(boolean connected, Boolean pending) {
        if (pending != null) return pending ? R.string.connecting : R.string.disconnecting;
        return connected ? R.string.disconnect : R.string.connect;
    }
}
