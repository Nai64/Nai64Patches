package nai64.twitter.settings;

import android.content.Context;

public final class SettingsPrefs {
    private static final String PREFS = "nai64_twitter_settings";

    public static final String CLEAR_TRACKING_PARAMS = "clear_tracking_params";
    public static final String DISABLE_CHIRP_FONT = "disable_chirp_font";
    public static final String FULL_TIMESTAMPS = "full_timestamps";
    public static final String HIDE_POST_COUNTERS = "hide_post_counters";
    public static final String HIDE_COMMUNITY_NOTES = "hide_community_notes";
    public static final String HIDE_TRENDS_MODULE = "hide_trends_module";
    public static final String HIDE_WHO_TO_FOLLOW = "hide_who_to_follow";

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

    public static boolean disableChirp(boolean original) {
        return !isEnabled(DISABLE_CHIRP_FONT, true) && original;
    }

    public static String blankIfEnabled(String original) {
        return isEnabled(HIDE_POST_COUNTERS, true) ? "" : original;
    }

    public static Object noteOrNull(Object note) {
        return isEnabled(HIDE_COMMUNITY_NOTES, true) ? null : note;
    }
}
