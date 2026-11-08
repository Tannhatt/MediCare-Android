package com.example.medicare;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout layoutForgotEmail;
    private TextInputEditText edtForgotEmail;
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
        layoutForgotEmail = findViewById(R.id.layoutForgotEmail);
        edtForgotEmail = findViewById(R.id.edtForgotEmail);
        btnResetPasswordSubmit = findViewById(R.id.btnResetPasswordSubmit);
        tvBackToLoginFromForgot = findViewById(R.id.tvBackToLoginFromForgot);
    }

    private void setListeners() {
        btnResetPasswordSubmit.setOnClickListener(v -> handleResetPassword());
        tvBackToLoginFromForgot.setOnClickListener(v -> finish());
    }

    private void handleResetPassword() {
        if (layoutForgotEmail != null) {
            layoutForgotEmail.setError(null);
        }

        String email = edtForgotEmail.getText() != null ? edtForgotEmail.getText().toString().trim().toLowerCase() : "";

        // 1. Kiểm tra trống
        if (TextUtils.isEmpty(email)) {
            layoutForgotEmail.setError("Vui lòng nhập Email");
            edtForgotEmail.requestFocus();
            return;
        }

        // 2. Kiểm tra định dạng Email
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutForgotEmail.setError("Email không đúng định dạng (VD: user@gmail.com)");
            edtForgotEmail.requestFocus();
            return;
        }

        // 3. Gửi yêu cầu đến Firebase
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Đã gửi email khôi phục! Vui lòng kiểm tra hộp thư " + email,
                                Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Exception exception = task.getException();

                        // Hiển thị lỗi trực tiếp lên giao diện TextInputLayout
                        if (exception instanceof com.google.firebase.auth.FirebaseAuthInvalidUserException) {
                            layoutForgotEmail.setError("Email này chưa được đăng ký tài khoản!");
                            edtForgotEmail.requestFocus();
                        } else if (exception instanceof com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                            layoutForgotEmail.setError("Địa chỉ Email không hợp lệ!");
                            edtForgotEmail.requestFocus();
                        } else {
                            layoutForgotEmail.setError("Không thể gửi email. Vui lòng kiểm tra kết nối mạng!");
                        }
                    }
                });
    }
}