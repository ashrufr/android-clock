package com.clock.alsaa;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class WidgetSettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "widget_settings";
    private static final String KEY_BG_COLOR = "widget_bg_color";
    private static final String KEY_TEXT_COLOR = "widget_text_color";

    private String selectedBgColor = "";
    private String selectedTextColor = "#ffd700";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_widget_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        selectedBgColor = prefs.getString(KEY_BG_COLOR, "");
        selectedTextColor = prefs.getString(KEY_TEXT_COLOR, "#ffd700");

        setupColorOptions(R.id.bg_color_options, selectedBgColor, true);
        setupColorOptions(R.id.text_color_options, selectedTextColor, false);

        Button saveButton = findViewById(R.id.save_button);
        saveButton.setOnClickListener(v -> {
            prefs.edit()
                    .putString(KEY_BG_COLOR, selectedBgColor)
                    .putString(KEY_TEXT_COLOR, selectedTextColor)
                    .apply();

            Intent update = new Intent(this, TimeWidgetProvider.class);
            update.setAction("com.clock.alsaa.UPDATE_WIDGET");
            sendBroadcast(update);

            finish();
        });
    }

    private void setupColorOptions(int containerId, String current, boolean isBg) {
        LinearLayout container = findViewById(containerId);
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (!(child instanceof ImageView)) continue;
            ImageView iv = (ImageView) child;
            String tag = (String) iv.getTag();
            int color = parseColor(tag);
            iv.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            iv.setSelected(tag.equals(current));
            iv.setOnClickListener(v -> {
                if (isBg) {
                    selectedBgColor = tag;
                } else {
                    selectedTextColor = tag;
                }
                updateSelection(container, tag);
            });
        }
    }

    private void updateSelection(LinearLayout container, String selected) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof ImageView) {
                child.setSelected(((String) child.getTag()).equals(selected));
            }
        }
    }

    private int parseColor(String colorStr) {
        if (colorStr == null || colorStr.isEmpty() || colorStr.equals("0")) {
            return Color.TRANSPARENT;
        }
        try {
            return Color.parseColor(colorStr);
        } catch (Exception e) {
            return Color.TRANSPARENT;
        }
    }
}
