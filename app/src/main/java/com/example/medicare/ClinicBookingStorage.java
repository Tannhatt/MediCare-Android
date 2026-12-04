package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ClinicBookingStorage {

    private static final String PREF_NAME = "medicare_clinic_bookings";
    private static final String KEY_LIST = "bookings_json";
    public static final long EDIT_WINDOW_MS = 3L * 60 * 60 * 1000; // Giới hạn sửa trong 3 tiếng (3 giờ)

    public static class BookingRecord implements Serializable {
        public String bookingCode;
        public String clinicId;
        public String clinicName;
        public String specialty;
        public String doctorName;
        public String patientName;
        public String patientPhone;
        public String patientAgeGender;
        public String symptom;
        public String date;
        public String timeSlot;
        public long createdAtMillis;

        public boolean canEdit() {
            return (System.currentTimeMillis() - createdAtMillis) <= EDIT_WINDOW_MS;
        }

        public long getRemainingMinutes() {
            long diff = EDIT_WINDOW_MS - (System.currentTimeMillis() - createdAtMillis);
            return Math.max(0, diff / (60 * 1000));
        }
    }

    public static void saveOrUpdateBooking(Context ctx, BookingRecord record) {
        if (ctx == null || record == null) return;
        List<BookingRecord> all = getAllBookings(ctx);
        boolean updated = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).bookingCode.equals(record.bookingCode)) {
                all.set(i, record);
                updated = true;
                break;
            }
        }
        if (!updated) {
            all.add(0, record);
        }
        persistList(ctx, all);
    }

    public static List<BookingRecord> getAllBookings(Context ctx) {
        List<BookingRecord> result = new ArrayList<>();
        if (ctx == null) return result;
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(prefs.getString(KEY_LIST, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                BookingRecord r = new BookingRecord();
                r.bookingCode = o.optString("bookingCode");
                r.clinicId = o.optString("clinicId");
                r.clinicName = o.optString("clinicName");
                r.specialty = o.optString("specialty");
                r.doctorName = o.optString("doctorName");
                r.patientName = o.optString("patientName");
                r.patientPhone = o.optString("patientPhone");
                r.patientAgeGender = o.optString("patientAgeGender");
                r.symptom = o.optString("symptom");
                r.date = o.optString("date");
                r.timeSlot = o.optString("timeSlot");
                r.createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis());
                result.add(r);
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private static void persistList(Context ctx, List<BookingRecord> list) {
        try {
            JSONArray arr = new JSONArray();
            for (BookingRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("bookingCode", r.bookingCode);
                o.put("clinicId", r.clinicId);
                o.put("clinicName", r.clinicName);
                o.put("specialty", r.specialty);
                o.put("doctorName", r.doctorName);
                o.put("patientName", r.patientName);
                o.put("patientPhone", r.patientPhone);
                o.put("patientAgeGender", r.patientAgeGender);
                o.put("symptom", r.symptom);
                o.put("date", r.date);
                o.put("timeSlot", r.timeSlot);
                o.put("createdAtMillis", r.createdAtMillis);
                arr.put(o);
            }
            ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .edit().putString(KEY_LIST, arr.toString()).apply();
        } catch (Exception ignored) {
        }
    }
}