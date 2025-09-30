package com.example.a20250930t1.storage;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

public final class BackgroundImageStore {

    private static final String PREFS_NAME = "bpm_tap_prefs";
    private static final String KEY_BACKGROUND_URI = "home_background_uri";
    private static final String KEY_BACKGROUND_BLUR = "home_background_blur";

    private BackgroundImageStore() {
    }

    public static void save(Context context, Uri uri) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BACKGROUND_URI, uri.toString())
                .apply();
    }

    public static void clear(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_BACKGROUND_URI)
                .apply();
    }

    @Nullable
    public static Uri get(Context context) {
        String value = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_BACKGROUND_URI, null);
        if (value == null || value.isEmpty()) {
            return null;
        }
        return Uri.parse(value);
    }

    public static void setBlurEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_BACKGROUND_BLUR, enabled)
                .apply();
    }

    public static boolean isBlurEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_BACKGROUND_BLUR, false);
    }
}
