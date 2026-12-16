package nai64.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TwitterSettingsActivity extends Activity {
    private final List<SettingsAdapter.Row> categories = new ArrayList<>();
    private TextView titleView;
    private ListView list;
    private SettingsAdapter.Row current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int dp = Math.round(getResources().getDisplayMetrics().density);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setBackgroundColor(Color.BLACK);
        header.setPadding(16 * dp, 12 * dp, 16 * dp, 12 * dp);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 56 * dp));

        ImageView back = new ImageView(this);
        int backRes = getResources().getIdentifier("ic_vector_arrow_left", "drawable", getPackageName());
        if (backRes != 0) {
            back.setImageResource(backRes);
            back.setColorFilter(Color.parseColor("#EFF3F4"), PorterDuff.Mode.SRC_IN);
        }
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(28 * dp, 28 * dp));

        titleView = new TextView(this);
        titleView.setText("Nai's Patches");
        titleView.setTextColor(Color.parseColor("#EFF3F4"));
        titleView.setTextSize(20);
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.leftMargin = 20 * dp;
        titleParams.gravity = android.view.Gravity.CENTER_VERTICAL;
        header.addView(titleView, titleParams);

        list = new ListView(this);
        list.setBackgroundColor(Color.BLACK);
        list.setDivider(new android.graphics.drawable.ColorDrawable(Color.parseColor("#2F2F2F")));
        list.setDividerHeight(1);
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        buildCategories();
        showCategories();
    }

    private void buildCategories() {
        SettingsAdapter.Row sharing = new SettingsAdapter.Row("Sharing", "Link behavior", "ic_vector_share_stroke");
        sharing.children.add(new SettingsAdapter.Row("Clear tracking params", null, null));

        SettingsAdapter.Row launch = new SettingsAdapter.Row("Launch", "Startup and navigation", "ic_vector_rocket_stroke");
        launch.children.add(new SettingsAdapter.Row("Block redirecting to X Lite", null, null));
        launch.children.add(new SettingsAdapter.Row("Disable Play Store updates", null, null));

        SettingsAdapter.Row ui = new SettingsAdapter.Row("Interface", "Text and labels", "ic_vector_settings_stroke");
        ui.children.add(new SettingsAdapter.Row("Bring back twitter", null, null));
        ui.children.add(new SettingsAdapter.Row("Selectable Text", null, null));

        categories.addAll(Arrays.asList(sharing, launch, ui));
    }

    private void showCategories() {
        current = null;
        titleView.setText("Nai's Patches");
        list.setAdapter(new SettingsAdapter(this, categories, new SettingsAdapter.OnRowClickListener() {
            @Override
            public void onRowClick(SettingsAdapter.Row row) {
                showCategory(row);
            }
        }));
    }

    private void showCategory(SettingsAdapter.Row row) {
        current = row;
        titleView.setText(row.title);
        list.setAdapter(new SettingsAdapter(this, row.children, null));
    }

    @Override
    public void onBackPressed() {
        if (current != null) {
            showCategories();
        } else {
            super.onBackPressed();
        }
    }
}
