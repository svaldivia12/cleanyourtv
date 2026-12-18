package com.gathin.tvhome;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.provider.Settings;

/** The standard settings intent, or, when nothing usable answers it, the first vendor settings entry
 *  from settings_fallback_components whose activity is installed (Xiaomi China, TCL / FFALCON, Fire OS), else the
 *  AOSP TV settings app's main screen where it is installed. */
final class SystemSettings {
    private SystemSettings() {}

    /** The Bluetooth Connect add-on. Its screen lists the paired speakers and headphones with their state
     *  and connects or disconnects one, which no settings page this launcher may open does: Google TV's
     *  accessories screen wants BLUETOOTH_CONNECT, and AOSP TV settings has no Bluetooth page at all. Named
     *  by package only: the core build never references the add-on folders (tests/test_addons.py). */
    static final String BLUETOOTH_APP = "com.gathin.btconnect";

    /** Google TV's own way to the Remotes & Accessories screen: the pairing list, with the paired devices above
     *  it. AOSP TV settings has no Bluetooth page at all, so on a Google TV the standard action below answers
     *  nothing and the caller would land on the settings main screen. */
    static final String CONNECT_INPUT = "com.google.android.intent.action.CONNECT_INPUT";

    /** The TV's Bluetooth page, in the order that gives the most: the Bluetooth Connect add-on where it is
     *  installed (paired devices with their state), the standard action where the firmware answers it, Google
     *  TV's accessories screen where this build holds BLUETOOTH_CONNECT, and otherwise whatever {@link #intent}
     *  falls back to. */
    static Intent bluetoothIntent(Context context) {
        PackageManager pm = context.getPackageManager();
        Intent app = pm.getLeanbackLaunchIntentForPackage(BLUETOOTH_APP);
        if (app == null) app = pm.getLaunchIntentForPackage(BLUETOOTH_APP);
        if (app != null) return app;
        Intent standard = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
        ResolveInfo resolved = pm.resolveActivity(standard, PackageManager.MATCH_DEFAULT_ONLY);
        if (resolved != null && !resolved.activityInfo.name.contains("CTSDummy")) return standard;
        // Google TV has no Bluetooth page of its own: its accessories screen is the one that lists and pairs
        // remotes, and its manifest puts BLUETOOTH_CONNECT on the caller. This launcher ships without that
        // permission (tests/test_launcher_no_network.py), so the screen is offered only to a build that holds
        // it - a fork that adds the permission gets it, and every other set keeps the settings main screen.
        if (context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED) {
            Intent accessories = new Intent(CONNECT_INPUT);
            if (pm.resolveActivity(accessories, PackageManager.MATCH_DEFAULT_ONLY) != null) return accessories;
        }
        return intent(context, Settings.ACTION_BLUETOOTH_SETTINGS);
    }

    static Intent intent(Context context, String action) {
        PackageManager pm = context.getPackageManager();
        Intent standard = new Intent(action);
        ResolveInfo resolved = pm.resolveActivity(standard, PackageManager.MATCH_DEFAULT_ONLY);
        // Fire OS resolves the standard actions to a CTS compliance stub that opens nothing;
        // treat it as missing so the vendor fallback runs.
        if (resolved != null && !resolved.activityInfo.name.contains("CTSDummy")) return standard;
        Intent vendor = vendorIntent(context);
        if (vendor != null) return vendor;
        // Some firmware ships the AOSP TV settings app with no filter for the standard actions (HY300 Pro+
        // projector, rk3566, Android 14): open its main screen directly. Not a vendor entry, so the Settings
        // menu's "Native settings" row stays as it was.
        Intent aosp = new Intent().setComponent(AOSP_TV_SETTINGS);
        try {
            pm.getPackageInfo(AOSP_TV_SETTINGS.getPackageName(), 0);
            return aosp;
        } catch (PackageManager.NameNotFoundException e) {
            return standard;
        }
    }

    private static final ComponentName AOSP_TV_SETTINGS =
            new ComponentName("com.android.tv.settings", "com.android.tv.settings.MainSettings");

    /** The first vendor settings entry from settings_fallback_components whose activity is installed, or null
     *  when none is. China-market firmware keeps pages the AOSP TV settings has no row for -
     *  Xiaomi's Account & Security, where the ADB switch lives - in the vendor's own settings app;
     *  MainActivity's Settings menu offers it as "Native settings" while one is installed. */
    static Intent vendorIntent(Context context) {
        PackageManager pm = context.getPackageManager();
        for (String value : context.getResources().getStringArray(R.array.settings_fallback_components)) {
            ComponentName component = ComponentName.unflattenFromString(value);
            if (component == null) continue;
            // Check the activity, not only its package: two TCL entries share com.tcl.settings.
            ActivityInfo info;
            try {
                info = pm.getActivityInfo(component, 0);
            } catch (PackageManager.NameNotFoundException e) {
                continue;
            }
            if (!info.exported) continue;
            return new Intent().setComponent(component);
        }
        return null;
    }

    /** The TV's App info page for pkg, or null where the firmware has none (CVTE's settings app, #1202). */
    static Intent appInfo(Context context, String pkg) {
        Intent info = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg));
        return context.getPackageManager().resolveActivity(info, PackageManager.MATCH_DEFAULT_ONLY) != null ? info : null;
    }

    /**
     * The TV's display or picture settings. On Xiaomi sets, the AOSP DISPLAY_SETTINGS action resolves to
     * an empty stub in DroidTvSettings; prefer Xiaomi's own PictureActivity where installed.
     */
    static Intent displayIntent(Context context) {
        ComponentName xiaomi = new ComponentName("com.android.tv.settings",
                "com.xiaomi.mitv.settings.picture.PictureActivity");
        if (context.getPackageManager().resolveActivity(new Intent().setComponent(xiaomi), 0) != null) {
            return new Intent().setComponent(xiaomi);
        }
        return intent(context, Settings.ACTION_DISPLAY_SETTINGS);
    }
}
