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

        String email = edtForgotIdentifier.getText() != null ? edtForgotIdentifier.getText().toString().trim().toLowerCase() : "";

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutForgotIdentifier.setError("Vui lòng nhập Email hợp lệ đã đăng ký");
            edtForgotIdentifier.requestFocus();
            return;
        }

        // --- TÍCH HỢP FIREBASE ---
        com.google.firebase.auth.FirebaseAuth mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Đã gửi hướng dẫn đặt lại mật khẩu về email " + email + ". Vui lòng kiểm tra hộp thư!",
                                Toast.LENGTH_LONG).show();
                        finish(); // Đóng màn hình
                    } else {
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Lỗi: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
