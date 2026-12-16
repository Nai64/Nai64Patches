package nai64.twitter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public final class SettingsAdapter extends BaseAdapter {
    public static final class Row {
        public final String title;
        public final String summary;
        public final String iconName;
        public final List<Row> children = new ArrayList<>();

        public Row(String title, String summary, String iconName) {
            this.title = title;
            this.summary = summary;
            this.iconName = iconName;
        }
    }

    public interface OnRowClickListener {
        void onRowClick(Row row);
    }

    private final Context context;
    private final List<Row> rows;
    private final OnRowClickListener listener;
    private final int dp;

    public SettingsAdapter(Context context, List<Row> rows, OnRowClickListener listener) {
        this.context = context;
        this.rows = rows;
        this.listener = listener;
        this.dp = Math.round(context.getResources().getDisplayMetrics().density);
    }

    @Override
    public int getCount() {
        return rows.size();
    }

    @Override
    public Object getItem(int position) {
        return rows.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final Row row = rows.get(position);
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setBackgroundColor(Color.BLACK);
        view.setPadding(16 * dp, 14 * dp, 16 * dp, 14 * dp);
        view.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 76 * dp));

        if (row.iconName != null) {
            ImageView icon = new ImageView(context);
            int res = context.getResources().getIdentifier(row.iconName, "drawable", context.getPackageName());
            if (res != 0) {
                icon.setImageResource(res);
                icon.setColorFilter(Color.parseColor("#EFF3F4"), PorterDuff.Mode.SRC_IN);
            }
            icon.setLayoutParams(new LinearLayout.LayoutParams(26 * dp, 26 * dp));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            view.addView(icon);
        }

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (row.iconName != null) {
            textParams.leftMargin = 20 * dp;
        }
        text.setLayoutParams(textParams);

        TextView title = new TextView(context);
        title.setText(row.title);
        title.setTextColor(Color.parseColor("#EFF3F4"));
        title.setTextSize(16);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        text.addView(title);

        if (row.summary != null) {
            TextView summary = new TextView(context);
            summary.setText(row.summary);
            summary.setTextColor(Color.parseColor("#71767B"));
            summary.setTextSize(13);
            summary.setPadding(0, 2 * dp, 0, 0);
            text.addView(summary);
        }
        view.addView(text);

        if (row.children.isEmpty()) {
            CheckBox check = new CheckBox(context);
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#1D9BF0")));
            check.setClickable(false);
            check.setFocusable(false);
            check.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            view.addView(check);
        } else {
            ImageView chevron = new ImageView(context);
            int res = context.getResources().getIdentifier(
                    "ic_vector_chevron_right", "drawable", context.getPackageName());
            if (res != 0) {
                chevron.setImageResource(res);
                chevron.setColorFilter(Color.parseColor("#71767B"), PorterDuff.Mode.SRC_IN);
            }
            chevron.setLayoutParams(new LinearLayout.LayoutParams(20 * dp, 20 * dp));
            view.addView(chevron);
        }

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onRowClick(row);
                }
            }
        });
        return view;
    }
}
