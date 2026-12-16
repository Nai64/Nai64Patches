package nai64.twitter.settings;

import android.content.res.Resources;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class TimeFormatter {
    private static final int DATETIME_FORMAT_LONG = 0x7f1506ec;

    private TimeFormatter() {
    }

    public static String fullInstant(Object instant, Resources resources) {
        try {
            long millis = (Long) instant.getClass().getMethod("f").invoke(instant);
            return full(resources, 0L, millis);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String fullOrOriginal(Resources resources, long now, long millis, String original) {
        if (!SettingsPrefs.isEnabled(SettingsPrefs.FULL_TIMESTAMPS, true)) return original;
        return full(resources, now, millis);
    }

    public static String fullInstantOrOriginal(Object instant, Resources resources, String original) {
        if (!SettingsPrefs.isEnabled(SettingsPrefs.FULL_TIMESTAMPS, true)) return original;
        String result = fullInstant(instant, resources);
        return result == null ? original : result;
    }

    public static String full(Resources resources, long now, long millis) {
        String pattern;
        try {
            pattern = resources.getString(DATETIME_FORMAT_LONG);
        } catch (Throwable ignored) {
            pattern = "h:mm a · dd MMM yy";
        }
        try {
            return new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date(millis));
        } catch (Throwable ignored) {
            return new Date(millis).toString();
        }
    }
}
