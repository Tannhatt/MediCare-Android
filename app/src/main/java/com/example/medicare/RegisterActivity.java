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
        String username = rawUsername.toLowerCase();

        String rawEmail = edtRegisterEmail.getText() != null ? edtRegisterEmail.getText().toString().trim() : "";
        String email = rawEmail.toLowerCase();

        String password = edtRegisterPassword.getText() != null ? edtRegisterPassword.getText().toString().trim() : "";
        String confirmPassword = edtRegisterConfirmPassword.getText() != null ? edtRegisterConfirmPassword.getText().toString().trim() : "";

        // Kiểm tra Username
        if (TextUtils.isEmpty(username)) {
            layoutRegisterUsername.setError("Vui lòng nhập Tên đăng nhập");
            edtRegisterUsername.requestFocus();
            return;
        }

        // Kiểm tra Email
        if (TextUtils.isEmpty(email)) {
            layoutRegisterEmail.setError("Vui lòng nhập Email");
            edtRegisterEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutRegisterEmail.setError("Email không đúng định dạng (Ví dụ: user@gmail.com)");
            edtRegisterEmail.requestFocus();
            return;
        }

        // Kiểm tra Mật khẩu
        if (TextUtils.isEmpty(password)) {
            layoutRegisterPassword.setError("Vui lòng nhập mật khẩu");
            edtRegisterPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            layoutRegisterPassword.setError("Mật khẩu phải từ 6 ký tự trở lên");
            edtRegisterPassword.requestFocus();
            return;
        }

        // Kiểm tra Xác nhận mật khẩu
        if (TextUtils.isEmpty(confirmPassword)) {
            layoutRegisterConfirmPassword.setError("Vui lòng xác nhận lại mật khẩu");
            edtRegisterConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            layoutRegisterConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            edtRegisterConfirmPassword.requestFocus();
            return;
        }

        // Đọc dữ liệu SharedPreferences
        SharedPreferences userAccounts = getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        // Kiểm tra Username hoặc Email đã tồn tại chưa
        if (userAccounts.contains(email) || userAccounts.contains("user_" + username)) {
            Toast.makeText(this, "Email hoặc Tên đăng nhập đã được sử dụng!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu tài khoản mới
        userAccounts.edit()
                .putString(email, password)
                .putString(email + "_username", rawUsername)
                .putString("user_" + username, email)
                .apply();

        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();

        // Gửi thông tin vừa đăng ký về LoginActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("registered_email", rawEmail);
        setResult(RESULT_OK, resultIntent);

        finish();
    }
}