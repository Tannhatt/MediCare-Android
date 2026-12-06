package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.example.medicare.MedicationD.Medication;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MedicalAiHelper {

    // Dán lại key gsk_... của bạn vào đây
    private static final String GROQ_API_KEY = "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";
    private static final String MODELS_ENDPOINT = "https://api.groq.com/openai/v1/models";
    private static final String CHAT_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";

    public interface AiResponseCallback {
        void onSuccess(String replyText);
        void onError(String errorMessage);
    }

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static String cachedActiveModel = null;

    public static void askMedicalAssistant(Context context, String userQuestion, AiResponseCallback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String apiKey = GROQ_API_KEY.trim();

                // Bước 1: Tự động lấy tên model đang hoạt động từ tài khoản Groq (tránh lỗi model_not_found)
                if (cachedActiveModel == null) {
                    cachedActiveModel = fetchAvailableModel(apiKey);
                }

                String patientContext = buildPatientContext(context);

                URL url = new URL(CHAT_ENDPOINT);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);
                conn.setDoOutput(true);

                String systemPrompt = "Bạn là Trợ lý Y tế thông minh của ứng dụng MediCare. "
                        + "Dữ liệu hồ sơ bệnh nhân hiện tại: [" + patientContext + "]. "
                        + "Hãy tư vấn ngắn gọn (dưới 150 từ), rõ ràng bằng tiếng Việt, chia gạch đầu dòng dễ đọc, "
                        + "đối chiếu với tiền sử dị ứng hoặc thuốc bệnh nhân đang dùng nếu có liên quan, "
                        + "và nhắc thăm khám bác sĩ khi có dấu hiệu nặng.";

                JSONObject sysMsg = new JSONObject();
                sysMsg.put("role", "system");
                sysMsg.put("content", systemPrompt);

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userQuestion);

                JSONArray messages = new JSONArray();
                messages.put(sysMsg);
                messages.put(userMsg);

                JSONObject body = new JSONObject();
                body.put("model", cachedActiveModel);
                body.put("messages", messages);
                body.put("temperature", 0.5);
                body.put("max_tokens", 350); // Giới hạn 350 tokens (< 1000 OTPM) để Groq trả lời ngay

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                if (code >= 200 && code < 300) {
                    JSONObject json = new JSONObject(sb.toString());
                    String reply = json.getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");
                    mainHandler.post(() -> callback.onSuccess(reply.trim()));
                } else {
                    cachedActiveModel = null; // Reset để lần sau tự tìm lại model
                    mainHandler.post(() -> callback.onError("Lỗi API (" + code + "): " + sb));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Lỗi kết nối: " + e.getClass().getSimpleName() + " - " + e.getMessage()));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    // Tự động truy vấn danh sách model khả dụng trên Groq và chọn model chat tốt nhất
    private static String fetchAvailableModel(String apiKey) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(MODELS_ENDPOINT).openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        int code = conn.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        conn.disconnect();

        if (code >= 200 && code < 300) {
            JSONArray data = new JSONObject(sb.toString()).getJSONArray("data");
            String fallbackModel = null;
            for (int i = 0; i < data.length(); i++) {
                String id = data.getJSONObject(i).getString("id");
                String lower = id.toLowerCase();
                // Bỏ qua các model nhận diện giọng nói (whisper) hoặc kiểm duyệt (guard)
                if (lower.contains("whisper") || lower.contains("guard") || lower.contains("tts")) {
                    continue;
                }
                if (fallbackModel == null) fallbackModel = id;
                if (lower.contains("llama") || lower.contains("qwen") || lower.contains("gpt") || lower.contains("gemma")) {
                    return id;
                }
            }
            if (fallbackModel != null) return fallbackModel;
        }
        return "llama-3.1-8b-instant";
    }

    private static String buildPatientContext(Context context) {
        if (context == null) return "Chưa có dữ liệu hồ sơ";
        StringBuilder sb = new StringBuilder();

        SharedPreferences session = context.getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        SharedPreferences medPrefs = context.getSharedPreferences("MediCare_MedicalProfile", Context.MODE_PRIVATE);

        String name = session.getString("logged_in_username", "Bệnh nhân");
        String allergies = medPrefs.getString("allergies_json", "Chưa ghi nhận dị ứng");
        sb.append("Tên: ").append(name).append("; Dị ứng lưu trữ: ").append(allergies);

        try {
            List<Medication> meds = AppDatabase.getInstance(context).medicationDao().getAllMedications();
            if (meds != null && !meds.isEmpty()) {
                sb.append("; Thuốc đang trong lịch uống: ");
                for (int i = 0; i < Math.min(meds.size(), 5); i++) {
                    sb.append(meds.get(i).name).append(", ");
                }
            }
        } catch (Exception ignored) {}

        return sb.toString();
    }
}