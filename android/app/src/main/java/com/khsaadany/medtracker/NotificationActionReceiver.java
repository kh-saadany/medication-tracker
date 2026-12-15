package com.khsaadany.medtracker;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import com.capacitorjs.plugins.localnotifications.LocalNotificationManager;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Handles background notification actions (e.g. "تم التناول") without launching MainActivity.
 */
public class NotificationActionReceiver extends BroadcastReceiver {

    public static final String PREFS_NAME = "MedTrackerBgActions";
    public static final String KEY_PENDING_ACTIONS = "pending_taken_actions";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String actionId = intent.getStringExtra(LocalNotificationManager.ACTION_INTENT_KEY);
        if (!"taken".equals(actionId)) return;

        int notificationId = intent.getIntExtra(LocalNotificationManager.NOTIFICATION_INTENT_KEY, Integer.MIN_VALUE);
        if (notificationId != Integer.MIN_VALUE) {
            NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(notificationId);
            }
        }

        String notificationJson = intent.getStringExtra(LocalNotificationManager.NOTIFICATION_OBJ_INTENT_KEY);
        if (notificationJson == null || notificationJson.isEmpty()) return;

        try {
            JSONObject notifObj = new JSONObject(notificationJson);
            JSONObject extra = notifObj.optJSONObject("extra");
            if (extra == null) return;

            String medId = extra.optString("medId", "");
            String alarmTime = extra.optString("alarmTime", "");
            if (medId.isEmpty()) return;

            long nowMs = System.currentTimeMillis();
            String dateStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(nowMs));

            JSONObject entry = new JSONObject();
            entry.put("medId", medId);
            entry.put("alarmTime", alarmTime);
            entry.put("date", dateStr);
            entry.put("actionTime", nowMs);

            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String existingRaw = prefs.getString(KEY_PENDING_ACTIONS, "[]");
            JSONArray queue = new JSONArray(existingRaw);
            queue.put(entry);
            prefs.edit().putString(KEY_PENDING_ACTIONS, queue.toString()).apply();

            BgActionSyncPlugin.notifyIfActive();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
