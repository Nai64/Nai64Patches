package nai64.twitter.settings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public final class TabPrefs {
    private TabPrefs() {
    }

    public static boolean isHidden(String name) {
        return SettingsPrefs.isEnabled("tab_" + name.toLowerCase(Locale.US), false);
    }

    public static List<?> filter(List<?> tabs) {
        if (tabs == null || tabs.isEmpty()) return tabs;
        LinkedHashSet<Object> kept = new LinkedHashSet<>();
        for (Object tab : tabs) {
            String name = nameOf(tab);
            if (name != null && isHidden(name)) continue;
            kept.add(tab);
        }
        if (kept.isEmpty()) kept.add(tabs.get(0));
        return new ArrayList<>(kept);
    }

    private static String nameOf(Object value) {
        try {
            return (String) value.getClass().getMethod("name").invoke(value);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
