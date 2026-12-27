package app.vdash;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int CYAN = 0xFF14C4F4, GLASS = 0xB8253C4B, DARK = 0xFF041520;
    LinearLayout grid;
    String query = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (getPreferences(0).getBoolean("started", false)) home(); else welcome();
    }

    @Override protected void onResume() {
        super.onResume();
        if (grid != null) fill();
    }

    @Override public void onBackPressed() { }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    GradientDrawable box(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(4), 0, dp(4));
        return t;
    }

    LinearLayout page() {
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(20), dp(20), dp(20), dp(20));
        p.setFitsSystemWindows(true);
        p.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF0A6D8F, 0xFF06394E, 0xFF031826}));
        return p;
    }

    void welcome() {
        LinearLayout p = page();
        p.setGravity(Gravity.CENTER);
        TextView title = text("Welcome to\nVDashboard", 28, Color.WHITE);
        title.setGravity(Gravity.CENTER);
        p.addView(title);
        TextView start = text("Start", 16, DARK);
        start.setGravity(Gravity.CENTER);
        start.setBackground(box(CYAN, 30));
        start.setPadding(0, dp(14), 0, dp(14));
        start.setOnClickListener(v -> {
            getPreferences(0).edit().putBoolean("started", true).apply();
            home();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(200), -2);
        lp.topMargin = dp(32);
        p.addView(start, lp);
        setContentView(p);
    }

    void home() {
        LinearLayout p = page();
        p.addView(text("Hello Creator", 22, Color.WHITE));
        p.addView(text("Your virtual machine dashboard", 13, 0xFFCBD5E1));

        EditText search = new EditText(this);
        search.setHint("Search apps...");
        search.setSingleLine();
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xFF9CA3AF);
        search.setBackground(box(GLASS, 30));
        search.setPadding(dp(18), dp(12), dp(18), dp(12));
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
            public void onTextChanged(CharSequence s, int a, int c, int d) { }
            public void afterTextChanged(Editable s) {
                query = s.toString().toLowerCase();
                fill();
            }
        });
        p.addView(search, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout quick = new LinearLayout(this);
        quick.setPadding(0, dp(12), 0, dp(12));
        card(quick, "Settings", Settings.ACTION_SETTINGS);
        card(quick, "Manage Apps", Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
        card(quick, "Storage", Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
        p.addView(quick);

        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(grid);
        p.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(p);
        fill();
    }

    void card(LinearLayout row, String label, String action) {
        TextView t = text(label, 12, Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(GLASS, 16));
        t.setPadding(dp(4), dp(20), dp(4), dp(20));
        t.setOnClickListener(v -> open(new Intent(action)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMargins(dp(4), 0, dp(4), 0);
        row.addView(t, lp);
    }

    void open(Intent i) {
        try {
            startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Not available", Toast.LENGTH_SHORT).show();
        }
    }

    void fill() {
        grid.removeAllViews();
        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));
        LinearLayout row = null;
        int n = 0;
        for (ResolveInfo r : apps) {
            String label = r.loadLabel(pm).toString();
            if (!label.toLowerCase().contains(query)) continue;
            if (n % 4 == 0) {
                row = new LinearLayout(this);
                grid.addView(row);
            }
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setPadding(0, dp(10), 0, dp(10));
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(r.loadIcon(pm));
            item.addView(icon, dp(48), dp(48));
            TextView name = text(label, 11, Color.WHITE);
            name.setSingleLine();
            name.setEllipsize(TextUtils.TruncateAt.END);
            name.setGravity(Gravity.CENTER);
            item.addView(name);
            item.setOnClickListener(v -> open(new Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setClassName(r.activityInfo.packageName, r.activityInfo.name)));
            row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            n++;
        }
        while (row != null && n++ % 4 != 0) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    }
}
