package nai64.twitter.settings;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.View;

import android.widget.Button;

public final class NaiSettingsButton extends Button implements View.OnClickListener {
    public NaiSettingsButton(Context context) {
        super(context);
        init();
    }

    public NaiSettingsButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public NaiSettingsButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        try {
            Intent intent = new Intent(getContext(), Class.forName("nai64.twitter.TwitterSettingsActivity"));
            getContext().startActivity(intent);
        } catch (Throwable ignored) {
        }
    }
}
