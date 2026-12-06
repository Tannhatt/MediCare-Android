package com.example.medicare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AccountManageFragment extends Fragment {

    private TextView tvProfileDisplayName, tvProfileUsername, tvProfileEmail, tvProfilePhone;
    private TextView tvHeightValue, tvWeightValue, tvBloodTypeValue;
    private TextInputEditText edtOldPassword;
    private TextInputLayout layoutOldPassword;
    private MaterialButton btnUpdatePassword, btnLogout;

    private SharedPreferences userPrefs, userAccounts;
    private String currentEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account_manage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        loadUserData(view);

        btnUpdatePassword.setOnClickListener(v -> handleChangePassword());
        btnLogout.setOnClickListener(v -> handleLogout());

        View btnHistoryPrescription = view.findViewById(R.id.btnHistoryPrescription);
        View btnHistoryOrders = view.findViewById(R.id.btnHistoryOrders);
        View btnSavedArticles = view.findViewById(R.id.btnSavedArticles);

        if (btnHistoryPrescription != null) {
            btnHistoryPrescription.setOnClickListener(v ->
                    Toast.makeText(getContext(), "Tính năng Lịch sử đơn thuốc đang phát triển", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnHistoryOrders != null) {
            btnHistoryOrders.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new OrderHistoryFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnSavedArticles != null) {
            btnSavedArticles.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new NewsFeedFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private void initViews(View view) {
        tvProfileDisplayName = view.findViewById(R.id.tvProfileDisplayName);
        tvProfileUsername = view.findViewById(R.id.tvProfileUsername);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfilePhone = view.findViewById(R.id.tvProfilePhone);

        tvHeightValue = view.findViewById(R.id.tvHeightValue);
        tvWeightValue = view.findViewById(R.id.tvWeightValue);
        tvBloodTypeValue = view.findViewById(R.id.tvBloodTypeValue);

        edtOldPassword = view.findViewById(R.id.edtOldPassword_manager);
        layoutOldPassword = view.findViewById(R.id.layoutOldPassword);

        btnUpdatePassword = view.findViewById(R.id.btnUpdatePassword_manager);
        btnLogout = view.findViewById(R.id.btnLogout_manager);
    }

    private void loadUserData(View view) {
        userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        userAccounts = requireActivity().getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        currentEmail = userPrefs.getString("logged_in_email", "user@gmail.com");
        String currentUsername = userPrefs.getString("logged_in_username", "Người dùng");

        if (tvProfileDisplayName != null) tvProfileDisplayName.setText(currentUsername);
        if (tvProfileUsername != null) tvProfileUsername.setText("@" + currentUsername.toLowerCase().replaceAll("\\s+", ""));
        if (tvProfileEmail != null) tvProfileEmail.setText("" + currentEmail);
        if (tvProfilePhone != null) tvProfilePhone.setText("0988 123 456");

        if (tvHeightValue != null) tvHeightValue.setText("170 cm");
        if (tvWeightValue != null) tvWeightValue.setText("65 kg");
        if (tvBloodTypeValue != null) tvBloodTypeValue.setText("O+");

        ImageView imgProfileAvatar = view.findViewById(R.id.imgAvatarProfile);
        AvatarStorageHelper.loadAvatar(requireContext(), imgProfileAvatar);
    }

    private void handleChangePassword() {
        String oldPass = edtOldPassword.getText() != null ? edtOldPassword.getText().toString().trim() : "";

        if (layoutOldPassword != null) layoutOldPassword.setError(null);

        if (TextUtils.isEmpty(oldPass)) {
            if (layoutOldPassword != null) layoutOldPassword.setError("Vui lòng nhập mật khẩu cũ để xác nhận");
            return;
        }

        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();

        if (user != null && user.getEmail() != null) {
            com.google.firebase.auth.AuthCredential credential =
                    com.google.firebase.auth.EmailAuthProvider.getCredential(user.getEmail(), oldPass);

            // 1. Xác thực lại bằng mật khẩu cũ
            user.reauthenticate(credential).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {

                    // 2. Gửi Email chứa link đổi mật khẩu
                    com.google.firebase.auth.FirebaseAuth.getInstance()
                            .sendPasswordResetEmail(user.getEmail())
                            .addOnCompleteListener(emailTask -> {
                                if (emailTask.isSuccessful()) {
                                    Toast.makeText(getContext(), "Đã gửi link đổi mật khẩu! Vui lòng kiểm tra Email của bạn.", Toast.LENGTH_LONG).show();

                                    // Xóa trống ô nhập
                                    edtOldPassword.setText("");
                                    edtOldPassword.clearFocus();
                                } else {
                                    Toast.makeText(getContext(), "Lỗi gửi email: " + emailTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });

                } else {
                    if (layoutOldPassword != null) layoutOldPassword.setError("Mật khẩu cũ không chính xác");
                }
            });
        }
    }

    private void handleLogout() {
        // 1. Đăng xuất khỏi Firebase
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

        // 2. Xóa trạng thái đăng nhập ở SharedPreferences
        if (userPrefs != null) {
            userPrefs.edit().clear().apply();
        }

        // 3. Chuyển về màn hình Login
        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}