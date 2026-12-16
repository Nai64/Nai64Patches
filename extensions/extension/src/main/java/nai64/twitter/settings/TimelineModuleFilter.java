package nai64.twitter.settings;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TimelineModuleFilter {
    public static final int TRENDS = 1;
    public static final int WHO_TO_FOLLOW = 2;

    private TimelineModuleFilter() {
    }

    public static List<?> filter(List<?> items, int mode) {
        if (items == null) return items;
        String key = mode == TRENDS
                ? SettingsPrefs.HIDE_TRENDS_MODULE
                : SettingsPrefs.HIDE_WHO_TO_FOLLOW;
        if (!SettingsPrefs.isEnabled(key, true)) return items;
        List<Object> kept = new ArrayList<>();
        for (Object item : items) {
            if (!matches(item, mode)) kept.add(item);
        }

        try {
            final List<Object> source = kept;
            Class<?> type = Class.forName("kotlinx.collections.immutable.c");
            Object proxy = Proxy.newProxyInstance(
                    type.getClassLoader(),
                    new Class<?>[]{type},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object instance, Method method, Object[] args) throws Throwable {
                            String name = method.getName();
                            if ("equals".equals(name) && args != null && args.length == 1) {
                                return instance == args[0];
                            }
                            if ("hashCode".equals(name)) return System.identityHashCode(instance);
                            if ("toString".equals(name)) return source.toString();
                            return method.invoke(source, args);
                        }
                    });
            return (List<?>) proxy;
        } catch (Throwable ignored) {
            return kept;
        }
    }

    private static boolean matches(Object item, int mode) {
        if (item == null) return false;
        if (!item.getClass().getName().endsWith("UrtTimelineModule")) return false;

        Object info = call(item, "getClientEventInfo");
        if (info == null) return false;

        if (mode == TRENDS) {
            if (call(info, "getTrendsDetails") != null) return true;
            return contains(info, "getComponent", "trend")
                    || contains(info, "getElement", "trend");
        }
        if (mode == WHO_TO_FOLLOW) {
            if (call(info, "getSuggestionDetails") != null) return true;
            return contains(info, "getComponent", "who_to_follow")
                    || contains(info, "getElement", "who_to_follow")
                    || contains(info, "getComponent", "suggestion")
                    || contains(info, "getElement", "suggestion");
        }
        return false;
    }

    private static boolean contains(Object target, String methodName, String needle) {
        String value = string(call(target, methodName));
        return value != null && value.toLowerCase(Locale.US).contains(needle);
    }

    private static Object call(Object target, String methodName) {
        try {
            return target.getClass().getMethod(methodName).invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String string(Object value) {
        return value instanceof String ? (String) value : null;
    }
}
