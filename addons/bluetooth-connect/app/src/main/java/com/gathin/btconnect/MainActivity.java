package com.gathin.btconnect;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

/**
 * A compact glass panel at the top right, over whatever is on screen, with everything basic about Bluetooth in one
 * place: the adapter state, one row per paired speaker or headphones with its state (OK connects or disconnects it),
 * then Pair accessory and Turn on / Turn off.
 *
 * <p>A panel, not a page: it closes itself after {@code close_after_seconds} without a key press (options.xml) or
 * as soon as anything else comes to the front, and Back closes it at once. Nothing runs once it is closed.
 */
public class MainActivity extends Activity {
    private static final int ASK = 1;
    /** Google TV's and Android TV's own "Pair accessory" screen. */
    private static final String CONNECT_INPUT = "com.google.android.intent.action.CONNECT_INPUT";

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable close = this::finish;
    private final BroadcastReceiver changed = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) pending.remove(device.getAddress());
            refresh();
        }
    };
    private final BroadcastReceiver adapterChanged = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            show();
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
    /** The adapter is on and the A2DP proxy is up: the device rows can be drawn. */
    private boolean started;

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
        show();
        armClose();
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request != ASK) return;
        asking = false;
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) show();
        else showNote(R.string.need_permission);
        armClose();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterQuietly(changed);
        unregisterQuietly(adapterChanged);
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

    @SuppressLint("MissingPermission")
    private int adapterState() {
        if (adapter == null) return States.NONE;
        try {
            return adapter.getState();
        } catch (SecurityException notGranted) {
            return States.NONE;
        }
    }

    /** The header, the device rows, and the two rows that are always there. */
    private void show() {
        int now = adapterState();
        state.setCompoundDrawablesRelativeWithIntrinsicBounds(States.icon(now), 0, 0, 0);
        state.setText(States.words(now));
        registerForAdapter(now);
        if (now != BluetoothAdapter.STATE_ON) {
            // No A2DP to list with Bluetooth off: the panel still offers to turn it on and to pair.
            started = false;
            buildRows(null);
            return;
        }
        if (started) {
            refresh();
            return;
        }
        started = true;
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

    /** Watches the adapter while the panel shows, so a switch it sends (or the TV's own settings do) lands here. */
    private void registerForAdapter(int now) {
        unregisterQuietly(adapterChanged);
        if (now == States.NONE) return;
        IntentFilter filter = new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(adapterChanged, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(adapterChanged, filter);
        }
    }

    /** Only runs after onResume has checked Nearby devices on Android 12+. */
    @SuppressLint("MissingPermission")
    private void refresh() {
        if (a2dp == null) {
            buildRows(null);
            return;
        }
        Set<String> on = new HashSet<>();
        for (BluetoothDevice d : a2dp.getConnectedDevices()) on.add(d.getAddress());
        buildRows(on);
    }

    /** The device rows (when there are devices to list), then Pair accessory and Turn on / Turn off. */
    @SuppressLint("MissingPermission")
    private void buildRows(Set<String> connectedAddresses) {
        int focus = 0;
        for (int i = 0; i < rows.getChildCount(); i++) if (rows.getChildAt(i).isFocused()) focus = i;
        rows.removeAllViews();

        int devices = 0;
        if (connectedAddresses != null && adapter != null) {
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                if (!Link.isAudio(device.getBluetoothClass())) continue;
                String address = device.getAddress();
                boolean connected = connectedAddresses.contains(address);
                String deviceState = pending.contains(address) ? getString(R.string.working)
                        : getString(connected ? R.string.connected : R.string.not_connected);
                String actionLabel = getString(connected ? R.string.disconnect : R.string.connect);
                Row row = new Row(this, device.getName() == null ? address : device.getName(),
                        deviceState, actionLabel, () -> toggle(device, connected));
                add(row);
                devices++;
            }
        }
        add(new Row(this, getString(R.string.pair), null, null, this::openPairing));
        int now = adapterState();
        if (States.switchable(now)) {
            add(new Row(this, getString(States.action(now)), null, null, this::flip));
        }

        boolean on = now == BluetoothAdapter.STATE_ON;
        showNote(devices > 0 || on ? 0 : now == BluetoothAdapter.STATE_OFF ? R.string.turn_on_hint : 0);
        if (rows.getChildCount() > 0) rows.getChildAt(Math.min(focus, rows.getChildCount() - 1)).requestFocus();
    }

    private void add(Row row) {
        float dp = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        // A gap between rows: they read as separate buttons rather than one block. 6dp measured only 12px at
        // 1080p and read as touching, so it is 10dp.
        lp.topMargin = Math.round(10 * dp);
        rows.addView(row, lp);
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

    /** Turn on / Turn off, exactly as the Bluetooth Toggle add-on does it: an app may switch Bluetooth itself up to
     *  Android 12L; from Android 13 the switch is refused and the panel says so rather than sending you somewhere
     *  else - Pair accessory is the row that opens a screen, and it stays the only one. */
    @SuppressLint("MissingPermission")
    @SuppressWarnings("deprecation")
    private void flip() {
        int now = adapterState();
        if (!States.settled(now)) return;
        boolean on = now == BluetoothAdapter.STATE_ON;
        boolean sent = false;
        if (States.appsMaySwitch(Build.VERSION.SDK_INT)) {
            try {
                sent = on ? adapter.disable() : adapter.enable();
            } catch (SecurityException notGranted) {
                sent = false;
            }
        }
        if (!sent) {
            if (!on && open(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))) return;
            // show() rebuilds the rows and would clear the note, so the note is set after it.
            show();
            showNote(on && !States.appsMaySwitch(Build.VERSION.SDK_INT) ? R.string.settings_only : R.string.not_switched);
            return;
        }
        show();
    }

    /** Pair accessory: the TV's own pairing screen, in the order each firmware is likeliest to answer. This add-on
     *  holds BLUETOOTH_CONNECT (granted by install.sh), so Google TV's accessories screen opens here where a
     *  permission-less app would be refused. The panel closes: pairing happens on that screen. */
    private void openPairing() {
        if (open(new Intent(CONNECT_INPUT)) || open(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                || open(new Intent(Settings.ACTION_SETTINGS))) {
            finish();
        }
    }

    private boolean open(Intent intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            return false;
        }
    }

    private void unregisterQuietly(BroadcastReceiver receiver) {
        try {
            unregisterReceiver(receiver);
        } catch (IllegalArgumentException notRegistered) {
        }
    }

    /** The line under the header, or gone for 0. */
    private void showNote(int words) {
        note.setText(words == 0 ? "" : getString(words));
        note.setVisibility(words == 0 ? View.GONE : View.VISIBLE);
    }
}
