package com.example.medicare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText edtEmail, edtPassword;
    private MaterialButton btnLogin;
    private TextView tvForgotPassword, tvRegister;
    private SharedPreferences userPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Kiểm tra tự động đăng nhập (Auto-Login)
        userPrefs = getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        boolean isLoggedIn = userPrefs.getBoolean("is_logged_in", false);
        if (isLoggedIn) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        initViews();
        setListeners();
    }

    private void initViews() {
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void setListeners() {
        btnLogin.setOnClickListener(v -> handleLogin());

        // CHUYỂN SANG MÀN HÌNH ĐĂNG KÝ
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng quên mật khẩu đang phát triển!", Toast.LENGTH_SHORT).show();
        });
    }

    private void handleLogin() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Vui lòng nhập Email");
            edtEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            edtPassword.requestFocus();
            return;
        }

        // Đọc danh sách tài khoản đã đăng ký từ SharedPreferences
        SharedPreferences userAccounts = getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);
        String savedPassword = userAccounts.getString(email, null);

        // Đăng nhập hợp lệ nếu: là admin mặc định HOẶC khớp thông tin đã đăng ký
        boolean isAdmin = email.equals("admin@health.com") && password.equals("123456");
        boolean isRegisteredUser = savedPassword != null && savedPassword.equals(password);

        if (isAdmin || isRegisteredUser) {
            // Lưu trạng thái đã đăng nhập
            userPrefs.edit().putBoolean("is_logged_in", true).apply();

            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
        }
    }
}