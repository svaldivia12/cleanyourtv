package com.gathin.btconnect;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/**
 * A compact glass panel at the top right, over whatever is on screen: the adapter state, then one row per paired
 * speaker or headphones with its state, and OK on a row connects it or, when it is connected, disconnects it. The
 * TV's own Bluetooth settings only offer Connect and Unpair.
 *
 * <p>A panel, not a page: it closes itself after {@code close_after_seconds} without a key press (options.xml) or
 * as soon as anything else comes to the front, and Back closes it at once. Nothing runs once it is closed.
 */
public class MainActivity extends Activity {
    private static final int ASK = 1;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable close = this::finish;
    private final BroadcastReceiver changed = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) pending.remove(device.getAddress());
            refresh();
        }
    };

    private LinearLayout rows;
    private TextView state;
    private TextView note;
    private BluetoothAdapter adapter;
    private BluetoothA2dp a2dp;
    /** Addresses asked to change a moment ago, shown as "Working…" until the state change arrives. */
    private final Set<String> pending = new HashSet<>();
    private long closeMs;
    /** Android's permission prompt is up: the panel must not close itself under it, which would cancel it. */
    private boolean asking;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_main);
        state = findViewById(R.id.state);
        note = findViewById(R.id.note);
        rows = findViewById(R.id.rows);
        closeMs = Math.max(0, getResources().getInteger(R.integer.close_after_seconds)) * 1000L;
        BluetoothManager manager = getSystemService(BluetoothManager.class);
        adapter = manager != null ? manager.getAdapter() : null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (needsPermission()) {
            asking = true;
            main.removeCallbacks(close);
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, ASK);
            return;
        }
        start();
        armClose();
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request != ASK) return;
        asking = false;
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) start();
        else showNote(R.string.need_permission);
        armClose();
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(changed);
        } catch (IllegalArgumentException notRegistered) {
        }
        main.removeCallbacksAndMessages(null);
        pending.clear();   // The expiries just dropped would have cleared these; onResume shows the real state.
    }

    @Override
    protected void onStop() {
        super.onStop();
        // A panel, not a page: once something else is on screen it has done its job.
        if (!isChangingConfigurations() && !asking) finish();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        armClose();
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onDestroy() {
        if (a2dp != null && adapter != null) adapter.closeProfileProxy(BluetoothProfile.A2DP, a2dp);
        super.onDestroy();
    }

    private void armClose() {
        main.removeCallbacks(close);
        if (closeMs > 0 && !asking) main.postDelayed(close, closeMs);
    }

    private boolean needsPermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
    }

    private void start() {
        if (adapter == null) {
            state.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_off, 0, 0, 0);
            state.setText(R.string.state_no_adapter);
            showNote(0);
            return;
        }
        if (!adapter.isEnabled()) {
            state.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_off, 0, 0, 0);
            state.setText(R.string.state_off);
            showNote(R.string.turn_on_hint);
            return;
        }
        state.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_on, 0, 0, 0);
        state.setText(R.string.state_on);
        showNote(0);
        registerReceiver(changed, new IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED));
        if (a2dp != null) {
            refresh();
            return;
        }
        adapter.getProfileProxy(this, new BluetoothProfile.ServiceListener() {
            @Override public void onServiceConnected(int profile, BluetoothProfile proxy) {
                a2dp = (BluetoothA2dp) proxy;
                refresh();
            }
            @Override public void onServiceDisconnected(int profile) {
                a2dp = null;
            }
        }, BluetoothProfile.A2DP);
    }

    /** Only runs after onResume has checked Nearby devices on Android 12+. */
    @SuppressLint("MissingPermission")
    private void refresh() {
        if (a2dp == null) return;
        int focus = 0;
        for (int i = 0; i < rows.getChildCount(); i++) if (rows.getChildAt(i).isFocused()) focus = i;
        rows.removeAllViews();
        Set<String> on = new HashSet<>();
        for (BluetoothDevice d : a2dp.getConnectedDevices()) on.add(d.getAddress());
        for (BluetoothDevice device : adapter.getBondedDevices()) {
            if (!Link.isAudio(device.getBluetoothClass())) continue;
            String address = device.getAddress();
            boolean connected = on.contains(address);
            String deviceState = pending.contains(address) ? getString(R.string.working)
                    : getString(connected ? R.string.connected : R.string.not_connected);
            String actionLabel = getString(connected ? R.string.disconnect : R.string.connect);
            Row row = new Row(this, device.getName() == null ? address : device.getName(),
                    deviceState, actionLabel, () -> toggle(device, connected));
            rows.addView(row, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
        }
        // The note is for what the rows cannot say: no devices, or a change Android refused.
        showNote(rows.getChildCount() == 0 ? R.string.no_devices : 0);
        if (rows.getChildCount() > 0) rows.getChildAt(Math.min(focus, rows.getChildCount() - 1)).requestFocus();
    }

    private void toggle(BluetoothDevice device, boolean connected) {
        if (a2dp == null || pending.contains(device.getAddress())) return;
        if (!Link.set(a2dp, device, !connected)) {
            showNote(R.string.refused);
            return;
        }
        pending.add(device.getAddress());
        refresh();
        // A state change normally clears it; if none arrives (a speaker that is off), stop saying Working.
        main.postDelayed(() -> {
            pending.remove(device.getAddress());
            refresh();
        }, 12000);
    }

    /** The line under the header, or gone for 0. */
    private void showNote(int words) {
        note.setText(words == 0 ? "" : getString(words));
        note.setVisibility(words == 0 ? View.GONE : View.VISIBLE);
    }
}
