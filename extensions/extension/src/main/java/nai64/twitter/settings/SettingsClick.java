package nai64.twitter.settings;

import android.content.Context;
import android.content.Intent;

import kotlin.jvm.functions.Function0;

public final class SettingsClick implements Function0<Void> {
    @Override
    public Void invoke() {
        try {
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Object current = threadClass.getMethod("currentActivityThread").invoke(null);
            Context app = (Context) threadClass.getMethod("getApplication").invoke(current);
            Intent intent = new Intent(app, Class.forName("nai64.twitter.TwitterSettingsActivity"));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            app.startActivity(intent);
        } catch (Throwable ignored) {
        }
        return null;
    }
}
