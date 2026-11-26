package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ActivityNotificationManager {

    private static final String PREF_NAME = "medicare_activity_logs";
    private static final String KEY_LOGS = "logs_json";

    public static class LogItem {
        public final String title;
        public final String detail;
        public final String time;
        public final String type; // "CLINIC", "DOCTOR", "PHARMACY", "PRESCRIPTION", "QR"

        public LogItem(String title, String detail, String time, String type) {
            this.title = title;
            this.detail = detail;
            this.time = time;
            this.type = type;
        }
    }

    public static void logActivity(Context context, String title, String detail, String type) {
        if (context == null) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_LOGS, "[]");
            JSONArray array = new JSONArray(raw);

            String now = new SimpleDateFormat("HH:mm • dd/MM/yyyy", Locale.getDefault()).format(new Date());
            JSONObject obj = new JSONObject();
            obj.put("title", title);
            obj.put("detail", detail);
            obj.put("time", now);
            obj.put("type", type);

            JSONArray updated = new JSONArray();
            updated.put(obj);
            for (int i = 0; i < Math.min(array.length(), 49); i++) {
                updated.put(array.getJSONObject(i));
            }

            prefs.edit().putString(KEY_LOGS, updated.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static List<LogItem> getAllLogs(Context context) {
        List<LogItem> list = new ArrayList<>();
        if (context == null) return list;

        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_LOGS, "[]");
            JSONArray array = new JSONArray(raw);

            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                list.add(new LogItem(
                        o.optString("title"),
                        o.optString("detail"),
                        o.optString("time"),
                        o.optString("type", "SYSTEM")
                ));
            }
        } catch (Exception ignored) {
        }

        if (list.isEmpty()) {
            list.add(new LogItem(
                    "Chào mừng đến với MediCare!",
                    "Hệ thống sẽ tự động ghi lại lịch sử đặt khám, đơn thuốc, thanh toán và quét QR tại đây.",
                    "Hôm nay",
                    "SYSTEM"
            ));
        }
        return list;
    }

    public static void clearAllLogs(Context context) {
        if (context == null) return;
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().remove(KEY_LOGS).apply();
    }
}