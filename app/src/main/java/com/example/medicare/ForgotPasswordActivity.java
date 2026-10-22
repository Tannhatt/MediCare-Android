package com.example.medicare;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {
    private TextInputLayout layoutForgotIdentifier, layoutForgotNewPassword, layoutForgotConfirmPassword;
    private TextInputEditText edtForgotIdentifier, edtForgotNewPassword, edtForgotConfirmPassword;
    private MaterialButton btnResetPasswordSubmit;
    private TextView tvBackToLoginFromForgot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initViews();
        setListeners();
    }

    private void initViews() {
        layoutForgotIdentifier = findViewById(R.id.layoutForgotIdentifier);
        layoutForgotNewPassword = findViewById(R.id.layoutForgotNewPassword);
        layoutForgotConfirmPassword = findViewById(R.id.layoutForgotConfirmPassword);

        edtForgotIdentifier = findViewById(R.id.edtForgotIdentifier);
        edtForgotNewPassword = findViewById(R.id.edtForgotNewPassword);
        edtForgotConfirmPassword = findViewById(R.id.edtForgotConfirmPassword);

        btnResetPasswordSubmit = findViewById(R.id.btnResetPasswordSubmit);
        tvBackToLoginFromForgot = findViewById(R.id.tvBackToLoginFromForgot);
    }

    private void setListeners() {
        btnResetPasswordSubmit.setOnClickListener(v -> handleResetPassword());
        tvBackToLoginFromForgot.setOnClickListener(v -> finish());
    }

    private void clearErrors() {
        layoutForgotIdentifier.setError(null);
        layoutForgotNewPassword.setError(null);
        layoutForgotConfirmPassword.setError(null);
    }

    private void handleResetPassword() {
        clearErrors();

        String inputId = edtForgotIdentifier.getText() != null ? edtForgotIdentifier.getText().toString().trim().toLowerCase() : "";
        String newPassword = edtForgotNewPassword.getText() != null ? edtForgotNewPassword.getText().toString().trim() : "";
        String confirmPassword = edtForgotConfirmPassword.getText() != null ? edtForgotConfirmPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(inputId)) {
            layoutForgotIdentifier.setError("Vui lòng nhập Email hoặc Username");
            edtForgotIdentifier.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(newPassword)) {
            layoutForgotNewPassword.setError("Vui lòng nhập mật khẩu mới");
            edtForgotNewPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {
            layoutForgotNewPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            edtForgotNewPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            layoutForgotConfirmPassword.setError("Vui lòng xác nhận lại mật khẩu");
            edtForgotConfirmPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            layoutForgotConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            edtForgotConfirmPassword.requestFocus();
            return;
        }

        SharedPreferences userAccounts = getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        // Kiểm tra tài khoản tồn tại (qua Email hoặc Username)
        String targetEmail = inputId;
        if (!Patterns.EMAIL_ADDRESS.matcher(inputId).matches()) {
            targetEmail = userAccounts.getString("user_" + inputId, null);
        }

        if (targetEmail == null || !userAccounts.contains(targetEmail)) {
            layoutForgotIdentifier.setError("Không tìm thấy tài khoản tương ứng!");
            edtForgotIdentifier.requestFocus();
            return;
        }

        // Cập nhật mật khẩu mới vào SharedPreferences
        userAccounts.edit().putString(targetEmail, newPassword).apply();

        Toast.makeText(this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show();
        finish(); // Đóng màn hình khôi phục
    }
}
