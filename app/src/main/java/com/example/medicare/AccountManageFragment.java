package com.example.medicare;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AccountManageFragment extends Fragment {
    private TextInputEditText edtProfileEmail, edtProfileUsername, edtOldPassword, edtNewPassword;
    private MaterialButton btnUpdatePassword, btnLogout;

    private SharedPreferences userPrefs, userAccounts;
    private String currentEmail;
    private TextInputLayout layoutOldPassword, layoutNewPassword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account_manage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ View
        edtProfileEmail = view.findViewById(R.id.edtProfileEmail_manger);
        edtProfileUsername = view.findViewById(R.id.edtProfileUsername_manager);
        edtOldPassword = view.findViewById(R.id.edtOldPassword_manager);
        edtNewPassword = view.findViewById(R.id.edtNewPassword_manager);
        btnUpdatePassword = view.findViewById(R.id.btnUpdatePassword_manager);
        btnLogout = view.findViewById(R.id.btnLogout_manager);
        layoutOldPassword = view.findViewById(R.id.layoutOldPassword);
        layoutNewPassword = view.findViewById(R.id.layoutNewPassword);

        // Khởi tạo SharedPreferences
        userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        userAccounts = requireActivity().getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        // Lấy thông tin phiên đăng nhập
        currentEmail = userPrefs.getString("logged_in_email", "");
        String currentUsername = userPrefs.getString("logged_in_username", "");

        // Hiển thị lên giao diện
        edtProfileEmail.setText(currentEmail);
        edtProfileUsername.setText(currentUsername);

        // Xử lý sự kiện Đổi mật khẩu
        btnUpdatePassword.setOnClickListener(v -> handleChangePassword());

        // Xử lý sự kiện Đăng xuất
        btnLogout.setOnClickListener(v -> handleLogout());
    }

    private void handleChangePassword() {
        String oldPass = edtOldPassword.getText() != null ? edtOldPassword.getText().toString().trim() : "";
        String newPass = edtNewPassword.getText() != null ? edtNewPassword.getText().toString().trim() : "";

        // Xóa thông báo lỗi cũ trước khi kiểm tra
        layoutOldPassword.setError(null);
        layoutNewPassword.setError(null);

        if (TextUtils.isEmpty(oldPass)) {
            layoutOldPassword.setError("Vui lòng nhập mật khẩu cũ");
            return;
        }

        if (TextUtils.isEmpty(newPass) || newPass.length() < 6) {
            layoutNewPassword.setError("Mật khẩu mới phải từ 6 ký tự trở lên");
            return;
        }

        String savedPass = userAccounts.getString(currentEmail, "");

        if (oldPass.equals(savedPass)) {
            userAccounts.edit().putString(currentEmail, newPass).apply();
            Toast.makeText(getContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();

            edtOldPassword.setText("");
            edtNewPassword.setText("");
        } else {
            // Báo lỗi lên Layout thay vì EditText
            layoutOldPassword.setError("Mật khẩu cũ không chính xác");
        }
    }

    private void handleLogout() {
        // Xóa trạng thái đăng nhập
        userPrefs.edit().clear().apply();

        // Chuyển về màn hình đăng nhập
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        // Xóa hết các Activity cũ đi để không ấn nút Back quay lại được
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
