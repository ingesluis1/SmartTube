package com.liskovsoft.smartyoutubetv2.common.misc;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

/**
 * MOD (Inge): profielkeuze alleen bij een echte nieuwe start, niet als je even uit de app bent geweest.
 * De app stopt zijn eigen proces bij afsluiten met Terug, dus alleen op een nieuw proces letten is niet genoeg:
 * ook na een nieuw proces blijft het scherm weg als de app kort geleden nog in beeld was.
 */
public final class ProfilePickerGate {
    private static final long SHORT_BREAK_MS = 30 * 60 * 1_000;
    private static final String PREFS = "profile_picker";
    private static final String KEY_WALL = "last_seen_wall";
    private static final String KEY_UPTIME = "last_seen_uptime";
    private static boolean sChecked;

    private ProfilePickerGate() {
    }

    /** Aanroepen zodra een scherm van de app uit beeld gaat. */
    public static void onAppLeft(Context context) {
        prefs(context).edit()
                .putLong(KEY_WALL, System.currentTimeMillis())
                .putLong(KEY_UPTIME, SystemClock.elapsedRealtime())
                .apply();
    }

    /** Eén keer per proces true, tenzij de app kort geleden nog in beeld was. */
    public static boolean isFreshStart(Context context) {
        if (sChecked) {
            return false;
        }
        sChecked = true;

        SharedPreferences prefs = prefs(context);
        // De uptime begint na een herstart van de tv opnieuw, dan is het wel een nieuwe start
        return !(isRecent(System.currentTimeMillis(), prefs.getLong(KEY_WALL, -1))
                && isRecent(SystemClock.elapsedRealtime(), prefs.getLong(KEY_UPTIME, -1)));
    }

    private static boolean isRecent(long now, long then) {
        return then >= 0 && now >= then && now - then < SHORT_BREAK_MS;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
