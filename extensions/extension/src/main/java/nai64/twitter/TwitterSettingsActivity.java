package nai64.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import nai64.twitter.settings.SettingsPrefs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TwitterSettingsActivity extends Activity {
    private static final int C_TEXT = 0xFFE7E9EA;
    private static final int C_MUTED = 0xFF71767B;
    private static final int C_ACCENT = 0xFF1D9BF0;

    private int dp;
    private TextView titleView;
    private LinearLayout content;
    private final List<Row> categories = new ArrayList<>();
    private Row current;

    private static final class Row {
        final String title;
        final String summary;
        final String iconName;
        final String key;
        final boolean defaultValue;
        final List<Row> children = new ArrayList<>();
        boolean checked;

        Row(String title, String summary, String iconName, String key) {
            this(title, summary, iconName, key, true);
        }

        Row(String title, String summary, String iconName, String key, boolean defaultValue) {
            this.title = title;
            this.summary = summary;
            this.iconName = iconName;
            this.key = key;
            this.defaultValue = defaultValue;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dp = Math.round(getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(0, statusBarHeight(), 0, 0);

        getWindow().setStatusBarColor(Color.BLACK);

        RelativeLayout header = new RelativeLayout(this);
        header.setBackgroundColor(Color.BLACK);
        header.setPadding(16 * dp, 0, 16 * dp, 0);

        ImageView back = new ImageView(this);
        int backRes = drawable("ic_vector_arrow_left");
        if (backRes != 0) {
            back.setImageResource(backRes);
            back.setColorFilter(C_TEXT, PorterDuff.Mode.SRC_IN);
        }
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        RelativeLayout.LayoutParams backParams = new RelativeLayout.LayoutParams(24 * dp, 24 * dp);
        backParams.addRule(RelativeLayout.ALIGN_PARENT_START);
        backParams.addRule(RelativeLayout.CENTER_VERTICAL);
        header.addView(back, backParams);

        titleView = new TextView(this);
        titleView.setTextColor(C_TEXT);
        titleView.setTextSize(20);
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        titleView.setSingleLine(true);
        RelativeLayout.LayoutParams titleParams = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        titleParams.addRule(RelativeLayout.CENTER_VERTICAL);
        header.addView(titleView, titleParams);

        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 53 * dp));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(Color.BLACK);
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        buildCategories();
        showCategories(false);
    }

    private int drawable(String name) {
        return getResources().getIdentifier(name, "drawable", getPackageName());
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id != 0) {
            return getResources().getDimensionPixelSize(id);
        }
        return 24 * dp;
    }

    private void applyTrack(Switch toggle, boolean checked) {
        android.graphics.drawable.GradientDrawable track =
                new android.graphics.drawable.GradientDrawable();
        track.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        track.setCornerRadius(100 * dp);
        track.setColor(checked ? C_ACCENT : 0xFF3E4144);
        toggle.setTrackDrawable(track);
    }

    private void buildCategories() {
        Row sharing = new Row("Sharing", null, "ic_vector_share_stroke", null);
        sharing.children.add(leaf("Clear tracking params", SettingsPrefs.CLEAR_TRACKING_PARAMS));

        Row launch = new Row("Launch", null, "ic_vector_rocket_stroke", null);
        launch.children.add(leaf("Block redirecting to X Lite"));
        launch.children.add(leaf("Disable Play Store updates"));

        Row ui = new Row("Appearance", null, "ic_vector_settings_stroke", null);
        ui.children.add(leaf("Disable chirp font", SettingsPrefs.DISABLE_CHIRP_FONT));
        ui.children.add(leaf("Full timestamps", SettingsPrefs.FULL_TIMESTAMPS));
        ui.children.add(leaf("Hide post counters", SettingsPrefs.HIDE_POST_COUNTERS));
        ui.children.add(leaf("Hide Community Notes", SettingsPrefs.HIDE_COMMUNITY_NOTES));
        ui.children.add(leaf("Hide trends module", SettingsPrefs.HIDE_TRENDS_MODULE));
        ui.children.add(leaf("Hide who to follow", SettingsPrefs.HIDE_WHO_TO_FOLLOW));
        ui.children.add(leaf("Bring back twitter"));
        ui.children.add(leaf("Selectable Text"));

        Row tabs = new Row("Navigation tabs", null, "ic_vector_settings_stroke", null);
        tabs.children.add(hideable("Home", "HOME"));
        tabs.children.add(hideable("Explore", "GUIDE"));
        tabs.children.add(hideable("Grok", "GROK"));
        tabs.children.add(hideable("Spaces", "SPACES"));
        tabs.children.add(hideable("Communities", "COMMUNITIES"));
        tabs.children.add(hideable("Conferences", "CONFERENCES"));
        tabs.children.add(hideable("Notifications", "NOTIFICATIONS"));
        tabs.children.add(hideable("Connect", "CONNECT"));
        tabs.children.add(hideable("Community Notes", "COMMUNITY_NOTES"));
        tabs.children.add(hideable("Bookmarks", "BOOKMARKS"));
        tabs.children.add(hideable("Chat", "X_CHAT"));
        tabs.children.add(hideable("Messages", "DMS"));

        categories.addAll(Arrays.asList(sharing, launch, ui, tabs));
    }

    private Row hideable(String title, String name) {
        return new Row(title, null, null, "tab_" + name.toLowerCase(), false);
    }

    private Row leaf(String title) {
        return new Row(title, null, null, null);
    }

    private Row leaf(String title, String key) {
        return new Row(title, null, null, key);
    }

    private void showCategories(boolean restore) {
        current = null;
        titleView.setText("Nai's Patches");
        render(categories);
    }

    private void showCategory(Row row) {
        current = row;
        titleView.setText(row.title);
        render(row.children);
    }

    private void render(List<Row> rows) {
        content.removeAllViews();
        for (Row row : rows) {
            content.addView(buildRow(row));
        }
    }

    private View buildRow(final Row row) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setBackgroundColor(Color.BLACK);
        line.setPadding(16 * dp, 12 * dp, 16 * dp, 12 * dp);

        if (row.iconName != null) {
            ImageView icon = new ImageView(this);
            int res = drawable(row.iconName);
            if (res != 0) {
                icon.setImageResource(res);
            }
            icon.setColorFilter(C_TEXT, PorterDuff.Mode.SRC_IN);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(24 * dp, 24 * dp);
            iconParams.rightMargin = 20 * dp;
            line.addView(icon, iconParams);
        }

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        line.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText(row.title);
        title.setTextColor(C_TEXT);
        title.setTextSize(16);
        text.addView(title);

        if (row.summary != null) {
            TextView summary = new TextView(this);
            summary.setText(row.summary);
            summary.setTextColor(C_MUTED);
            summary.setTextSize(13);
            summary.setPadding(0, 2 * dp, 0, 0);
            text.addView(summary);
        }

        if (row.children.isEmpty()) {
            if (row.key != null) {
                row.checked = SettingsPrefs.isEnabled(row.key, true);
                final Switch toggle = new Switch(this);
                toggle.setChecked(row.checked);
                toggle.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
                applyTrack(toggle, row.checked);
                toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        row.checked = isChecked;
                        SettingsPrefs.setEnabled(row.key, isChecked);
                        applyTrack(toggle, isChecked);
                    }
                });
                line.addView(toggle, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        } else {
            ImageView chevron = new ImageView(this);
            int res = drawable("ic_vector_chevron_right");
            if (res != 0) {
                chevron.setImageResource(res);
            }
            chevron.setColorFilter(C_MUTED, PorterDuff.Mode.SRC_IN);
            chevron.setScaleType(ImageView.ScaleType.FIT_CENTER);
            line.addView(chevron, new LinearLayout.LayoutParams(20 * dp, 20 * dp));
        }

        if (!row.children.isEmpty()) {
            line.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showCategory(row);
                }
            });
        }

        return line;
    }

    @Override
    public void onBackPressed() {
        if (current != null) {
            showCategories(true);
        } else {
            super.onBackPressed();
        }
    }
}
