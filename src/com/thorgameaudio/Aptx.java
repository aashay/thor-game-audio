package com.thorgameaudio;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.List;

/** Finds Qualcomm's hidden aptX settings screen. */
final class Aptx {
    static final String PKG = "com.qualcomm.qtil.aptxacu";
    static final ComponentName SETTINGS = new ComponentName(PKG, PKG + ".aptxacuSettingsActivity");

    private Aptx() { }

    /** Returns an intent for the settings screen, or null if this device doesn't have it. */
    static Intent settingsIntent(Context c) {
        PackageManager pm = c.getPackageManager();
        Intent exact = new Intent(Intent.ACTION_MAIN).setComponent(SETTINGS);
        if (pm.resolveActivity(exact, 0) != null) return exact;

        // Fallback in case a firmware update renames the screen: pick an exported
        // MAIN activity in Qualcomm's package whose name mentions settings.
        List<ResolveInfo> found = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).setPackage(PKG), 0);
        for (ResolveInfo r : found) {
            if (r.activityInfo.exported && r.activityInfo.name.toLowerCase().contains("setting")) {
                return new Intent(Intent.ACTION_MAIN).setClassName(PKG, r.activityInfo.name);
            }
        }
        return null;
    }

    /** Opens the settings screen. Returns false if it couldn't. */
    static boolean open(Context c) {
        Intent i = settingsIntent(c);
        if (i == null) return false;
        try {
            c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
