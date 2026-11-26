package com.example.medicare;

import android.content.Context;
import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout layoutRegisterUsername, layoutRegisterEmail, layoutRegisterPassword, layoutRegisterConfirmPassword;
    private TextInputEditText edtRegisterUsername, edtRegisterEmail, edtRegisterPassword, edtRegisterConfirmPassword;
    private MaterialButton btnRegisterSubmit;
    private TextView tvBackToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setListeners();
    }

    private void initViews() {
        // Ánh xạ TextInputLayout (Khung bao ngoài)
        layoutRegisterUsername = findViewById(R.id.layoutRegisterUsername);
        layoutRegisterEmail = findViewById(R.id.layoutRegisterEmail);
        layoutRegisterPassword = findViewById(R.id.layoutRegisterPassword);
        layoutRegisterConfirmPassword = findViewById(R.id.layoutRegisterConfirmPassword);

        // Ánh xạ TextInputEditText (Ô nhập liệu)
        edtRegisterUsername = findViewById(R.id.edtRegisterUsername);
        edtRegisterEmail = findViewById(R.id.edtRegisterEmail);
        edtRegisterPassword = findViewById(R.id.edtRegisterPassword);
        edtRegisterConfirmPassword = findViewById(R.id.edtRegisterConfirmPassword);

        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
    }

    private void setListeners() {
        btnRegisterSubmit.setOnClickListener(v -> handleRegister());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void clearErrors() {
        layoutRegisterUsername.setError(null);
        layoutRegisterEmail.setError(null);
        layoutRegisterPassword.setError(null);
        layoutRegisterConfirmPassword.setError(null);
    }

    private void handleRegister() {
        clearErrors();

        String rawUsername = edtRegisterUsername.getText() != null ? edtRegisterUsername.getText().toString().trim() : "";
        String email = edtRegisterEmail.getText() != null ? edtRegisterEmail.getText().toString().trim().toLowerCase() : "";
        String password = edtRegisterPassword.getText() != null ? edtRegisterPassword.getText().toString().trim() : "";
        String confirmPassword = edtRegisterConfirmPassword.getText() != null ? edtRegisterConfirmPassword.getText().toString().trim() : "";

        // Validation cơ bản
        if (TextUtils.isEmpty(rawUsername)) {
            layoutRegisterUsername.setError("Vui lòng nhập Tên đăng nhập");
            return;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutRegisterEmail.setError("Email không hợp lệ");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            layoutRegisterPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            return;
        }
        if (!password.equals(confirmPassword)) {
            layoutRegisterConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            return;
        }

        // --- TÍCH HỢP FIREBASE ---
        com.google.firebase.auth.FirebaseAuth mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        com.google.firebase.auth.FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // 1. Cập nhật Username vào Firebase User Profile
                            com.google.firebase.auth.UserProfileChangeRequest profileUpdates =
                                    new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                            .setDisplayName(rawUsername)
                                            .build();

                            user.updateProfile(profileUpdates);

                            // 2. Gửi Email Xác Thực
                            user.sendEmailVerification()
                                    .addOnCompleteListener(emailTask -> {
                                        if (emailTask.isSuccessful()) {
                                            Toast.makeText(RegisterActivity.this,
                                                    "Đăng ký thành công! Vui lòng kiểm tra Email để kích hoạt tài khoản trước khi đăng nhập.",
                                                    Toast.LENGTH_LONG).show();

                                            Intent resultIntent = new Intent();
                                            resultIntent.putExtra("registered_email", email);
                                            setResult(RESULT_OK, resultIntent);
                                            finish();
                                        } else {
                                            Toast.makeText(RegisterActivity.this,
                                                    "Lỗi gửi email xác thực: " + emailTask.getException().getMessage(),
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }
                    } else {
                        Toast.makeText(RegisterActivity.this,
                                "Đăng ký thất bại: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}