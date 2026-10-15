package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText edtRegisterEmail, edtRegisterPassword, edtRegisterConfirmPassword;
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

    private void handleRegister() {
        String email = edtRegisterEmail.getText().toString().trim();
        String password = edtRegisterPassword.getText().toString().trim();
        String confirmPassword = edtRegisterConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            edtRegisterEmail.setError("Vui lòng nhập Email");
            edtRegisterEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            edtRegisterPassword.setError("Vui lòng nhập mật khẩu");
            edtRegisterPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            edtRegisterPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            edtRegisterPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtRegisterConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            edtRegisterConfirmPassword.requestFocus();
            return;
        }

        // Lưu thông tin đăng ký vào SharedPreferences ("MediCare_Users")
        SharedPreferences userAccounts = getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        // Kiểm tra xem Email đã tồn tại chưa
        if (userAccounts.contains(email)) {
            edtRegisterEmail.setError("Email này đã được đăng ký!");
            edtRegisterEmail.requestFocus();
            return;
        }

        // Lưu tài khoản mới: Key là Email, Value là Mật khẩu
        userAccounts.edit().putString(email, password).apply();

        Toast.makeText(this, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_SHORT).show();
        finish(); // Đóng màn hình đăng ký để quay lại màn hình Login
    }
}
