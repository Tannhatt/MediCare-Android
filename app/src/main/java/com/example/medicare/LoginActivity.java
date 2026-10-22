package com.example.medicare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText edtEmail, edtPassword;
    private MaterialButton btnLogin;
    private TextView tvForgotPassword, tvRegister;
    private SharedPreferences userPrefs;

    // Launcher nhận kết quả tự động điền Email/Username vừa Đăng ký
    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String registeredEmail = result.getData().getStringExtra("registered_email");
                    if (registeredEmail != null && edtEmail != null) {
                        edtEmail.setText(registeredEmail);
                        if (edtPassword != null) {
                            edtPassword.requestFocus(); // Nhảy con trỏ xuống ô Mật khẩu luôn
                        }
                    }
                }
            }
    );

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
        // Biến edtEmail giờ sẽ đại diện cho ô nhập cả Email hoặc Username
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
            registerLauncher.launch(intent);
        });

        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void handleLogin() {
        String inputId = edtEmail.getText() != null ? edtEmail.getText().toString().trim().toLowerCase() : "";
        String password = edtPassword.getText() != null ? edtPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(inputId)) {
            edtEmail.setError("Vui lòng nhập Email hoặc Username");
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

        String targetEmail = inputId;

        // Nếu người dùng nhập không phải là định dạng email, coi đó là Username và tìm Email đích tương ứng
        if (!Patterns.EMAIL_ADDRESS.matcher(inputId).matches()) {
            targetEmail = userAccounts.getString("user_" + inputId, null);
        }

        // Lấy password và username đã lưu dựa trên targetEmail
        String savedPassword = targetEmail != null ? userAccounts.getString(targetEmail, null) : null;
        String savedUsername = targetEmail != null ? userAccounts.getString(targetEmail + "_username", "User") : "User";

        // Đăng nhập hợp lệ nếu: là admin mặc định HOẶC khớp thông tin đã đăng ký
        boolean isAdmin = targetEmail != null && targetEmail.equals("admin@health.com") && password.equals("123456");
        boolean isRegisteredUser = savedPassword != null && savedPassword.equals(password);

        if (isAdmin || isRegisteredUser) {
            // Lưu trạng thái đã đăng nhập kèm Email và Username người dùng
            userPrefs.edit()
                    .putBoolean("is_logged_in", true)
                    .putString("logged_in_email", targetEmail)
                    .putString("logged_in_username", isAdmin ? "Admin" : savedUsername)
                    .apply();

            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show();
        }
    }
}