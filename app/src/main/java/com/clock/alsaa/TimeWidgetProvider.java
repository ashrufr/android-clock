package com.clock.alsaa;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.widget.RemoteViews;

import java.util.Calendar;

public class TimeWidgetProvider extends AppWidgetProvider {

    private static final String ACTION_UPDATE = "com.clock.alsaa.UPDATE_WIDGET";

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            Bundle opts = mgr.getAppWidgetOptions(id);
            updateWidget(context, id, opts);
        }
        scheduleAlarm(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int id, Bundle opts) {
        updateWidget(context, id, opts);
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        scheduleAlarm(context);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        cancelAlarm(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_UPDATE.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            int[] ids = mgr.getAppWidgetIds(
                    new ComponentName(context, TimeWidgetProvider.class));
            for (int id : ids) {
                Bundle opts = mgr.getAppWidgetOptions(id);
                updateWidget(context, id, opts);
            }
            scheduleAlarm(context);
            return;
        }
        super.onReceive(context, intent);
    }

    private void updateWidget(Context context, int id, Bundle opts) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
        Calendar now = Calendar.getInstance();

        SharedPreferences prefs = context.getSharedPreferences("widget_settings", Context.MODE_PRIVATE);
        String bgColorStr = prefs.getString("widget_bg_color", "");
        String textColorStr = prefs.getString("widget_text_color", "#ffd700");
        int textColor = parseColor(textColorStr, Color.parseColor("#ffd700"));

        if (!bgColorStr.isEmpty() && !bgColorStr.equals("0")) {
            int bgColor = parseColor(bgColorStr, Color.TRANSPARENT);
            views.setInt(R.id.widget_hour_text, "setBackgroundColor", bgColor);
            views.setInt(R.id.widget_minute_text, "setBackgroundColor", bgColor);
            views.setInt(R.id.widget_date_text, "setBackgroundColor", bgColor);
        }

        views.setTextViewText(R.id.widget_hour_text,
                ArabicTimeHelper.getWidgetHourPart(now));
        views.setTextViewText(R.id.widget_minute_text,
                ArabicTimeHelper.getWidgetMinutePart(now));
        views.setTextViewText(R.id.widget_date_text,
                ArabicTimeHelper.getDayName(now));

        views.setTextColor(R.id.widget_hour_text, textColor);
        views.setTextColor(R.id.widget_minute_text, textColor);
        views.setTextColor(R.id.widget_date_text, textColor);

        float hourSize = textSizeForWidget(opts);
        views.setTextViewTextSize(R.id.widget_hour_text,
                TypedValue.COMPLEX_UNIT_SP, hourSize);
        views.setTextViewTextSize(R.id.widget_minute_text,
                TypedValue.COMPLEX_UNIT_SP, Math.max(9f, hourSize * 0.72f));
        views.setTextViewTextSize(R.id.widget_date_text,
                TypedValue.COMPLEX_UNIT_SP, Math.max(8f, hourSize * 0.45f));

        Intent updateIntent = new Intent(context, TimeWidgetProvider.class);
        updateIntent.setAction(ACTION_UPDATE);
        PendingIntent updatePi = PendingIntent.getBroadcast(context, 0, updateIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_hour_text, updatePi);

        Intent settingsIntent = new Intent(context, WidgetSettingsActivity.class);
        PendingIntent settingsPi = PendingIntent.getActivity(context, 1, settingsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_date_text, settingsPi);

        AppWidgetManager.getInstance(context).updateAppWidget(id, views);
    }

    private static int parseColor(String colorStr, int defaultColor) {
        if (colorStr == null || colorStr.isEmpty()) return defaultColor;
        try {
            return Color.parseColor(colorStr);
        } catch (Exception e) {
            return defaultColor;
        }
    }

    private static float textSizeForWidget(Bundle opts) {
        if (opts == null) return 15f;
        int w = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 120);
        int h = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 40);

        float size = h / 3.2f;
        float widthLimit = w / 2.8f;
        size = Math.min(size, widthLimit);
        size = Math.max(14f, Math.min(60f, size));
        return Math.round(size);
    }

    private void scheduleAlarm(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, TimeWidgetProvider.class);
        intent.setAction(ACTION_UPDATE);
        PendingIntent pi = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long interval = 60000L;
        long triggerAt = SystemClock.elapsedRealtime() + interval;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
            } else {
                am.set(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            am.setExact(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
        } else {
            am.set(AlarmManager.ELAPSED_REALTIME, triggerAt, pi);
        }
    }

    private void cancelAlarm(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, TimeWidgetProvider.class);
        intent.setAction(ACTION_UPDATE);
        PendingIntent pi = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
