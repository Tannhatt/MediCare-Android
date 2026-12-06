package com.example.medicare;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MedicalAiDialogHelper {

    public static void showChatDialog(Context context) {
        LinearLayout rootLayout = new LinearLayout(context);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(48, 28, 48, 20);

        ScrollView scrollView = new ScrollView(context);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 620);
        scrollView.setLayoutParams(scrollParams);

        TextView tvChatHistory = new TextView(context);
        tvChatHistory.setText("Trợ lý MediCare AI:\nXin chào! Tôi đã đồng bộ dữ liệu Hồ sơ Y tế và danh mục thuốc của bạn. Bạn cần tư vấn triệu chứng hay kiểm tra tương tác thuốc nào?\n\n");
        tvChatHistory.setTextSize(14f);
        tvChatHistory.setTextColor(Color.parseColor("#1E293B"));
        tvChatHistory.setLineSpacing(6f, 1.15f);
        scrollView.addView(tvChatHistory);

        EditText edtPrompt = new EditText(context);
        edtPrompt.setHint("Ví dụ: Tôi bị đau dạ dày nên kiêng gì?");
        edtPrompt.setPadding(24, 24, 24, 24);

        MaterialButton btnSend = new MaterialButton(context);
        btnSend.setText("Gửi câu hỏi tới AI");

        rootLayout.addView(scrollView);
        rootLayout.addView(edtPrompt);
        rootLayout.addView(btnSend);

        btnSend.setOnClickListener(v -> {
            String question = edtPrompt.getText().toString().trim();
            if (TextUtils.isEmpty(question)) {
                Toast.makeText(context, "Vui lòng nhập nội dung câu hỏi", Toast.LENGTH_SHORT).show();
                return;
            }

            edtPrompt.setText("");
            btnSend.setEnabled(false);
            btnSend.setText("AI đang phân tích hồ sơ...");

            tvChatHistory.append("Bạn:\n" + question + "\n\n");
            scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));

            MedicalAiHelper.askMedicalAssistant(context, question, new MedicalAiHelper.AiResponseCallback() {
                @Override
                public void onSuccess(String replyText) {
                    btnSend.setEnabled(true);
                    btnSend.setText("Gửi câu hỏi tới AI");
                    tvChatHistory.append("MediCare AI:\n" + replyText + "\n\n────────────────────\n\n");
                    scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
                }

                @Override
                public void onError(String errorMessage) {
                    btnSend.setEnabled(true);
                    btnSend.setText("Gửi câu hỏi tới AI");
                    tvChatHistory.append("Thông báo:\n" + errorMessage + "\n\n");
                    scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
                }
            });
        });

        new MaterialAlertDialogBuilder(context)
                .setTitle("Trợ lý Y tế Thông minh (MediCare AI)")
                .setView(rootLayout)
                .setNegativeButton("Đóng", null)
                .show();
    }
}