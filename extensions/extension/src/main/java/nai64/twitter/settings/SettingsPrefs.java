package nai64.twitter.settings;

import android.content.Context;

public final class SettingsPrefs {
    private static final String PREFS = "nai64_twitter_settings";

    public static final String CLEAR_TRACKING_PARAMS = "clear_tracking_params";

    private static Context appContext() {
        try {
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Object current = threadClass.getMethod("currentActivityThread").invoke(null);
            return (Context) threadClass.getMethod("getApplication").invoke(current);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isEnabled(String key, boolean fallback) {
        Context context = appContext();
        if (context == null) return fallback;
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(key, fallback);
    }

    public static void setEnabled(String key, boolean value) {
        Context context = appContext();
        if (context == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(key, value)
                .apply();
    }

    public static String choose(String computed, String original) {
        return isEnabled(CLEAR_TRACKING_PARAMS, true) ? original : computed;
    }
}
