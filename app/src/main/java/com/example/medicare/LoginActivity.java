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
        String email = edtEmail.getText() != null ? edtEmail.getText().toString().trim().toLowerCase() : "";
        String password = edtPassword.getText() != null ? edtPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            edtEmail.setError("Vui lòng nhập Email");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }

        // --- TÍCH HỢP FIREBASE ---
        com.google.firebase.auth.FirebaseAuth mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        com.google.firebase.auth.FirebaseUser user = mAuth.getCurrentUser();

                        if (user != null) {
                            // Kiểm tra xem Email đã được kích hoạt chưa
                            if (user.isEmailVerified()) {
                                String username = user.getDisplayName() != null ? user.getDisplayName() : "Người dùng";

                                // Lưu Session vào SharedPreferences để dùng ở HomeFragment
                                userPrefs.edit()
                                        .putBoolean("is_logged_in", true)
                                        .putString("logged_in_email", user.getEmail())
                                        .putString("logged_in_username", username)
                                        .apply();

                                Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                finish();
                            } else {
                                // Chưa xác thực -> Đăng xuất tạm thời và thông báo
                                mAuth.signOut();
                                Toast.makeText(LoginActivity.this,
                                        "Tài khoản chưa được xác thực! Vui lòng kiểm tra hộp thư Email để kích hoạt.",
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Sai tài khoản hoặc mật khẩu!",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}