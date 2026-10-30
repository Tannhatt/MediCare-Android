package com.example.medicare;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
    private TextInputEditText edtOldPassword, edtNewPassword;
    private TextInputLayout layoutOldPassword, layoutNewPassword;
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
        loadUserData();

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
            btnHistoryOrders.setOnClickListener(v ->
                    Toast.makeText(getContext(), "Tính năng Lịch sử đặt hàng đang phát triển", Toast.LENGTH_SHORT).show()
            );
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
        edtNewPassword = view.findViewById(R.id.edtNewPassword_manager);
        layoutOldPassword = view.findViewById(R.id.layoutOldPassword);
        layoutNewPassword = view.findViewById(R.id.layoutNewPassword);

        btnUpdatePassword = view.findViewById(R.id.btnUpdatePassword_manager);
        btnLogout = view.findViewById(R.id.btnLogout_manager);
    }

    private void loadUserData() {
        userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        userAccounts = requireActivity().getSharedPreferences("MediCare_Users", Context.MODE_PRIVATE);

        currentEmail = userPrefs.getString("logged_in_email", "user@gmail.com");
        String currentUsername = userPrefs.getString("logged_in_username", "Người dùng");

        if (tvProfileDisplayName != null) tvProfileDisplayName.setText(currentUsername);
        if (tvProfileUsername != null) tvProfileUsername.setText("@" + currentUsername.toLowerCase().replaceAll("\\s+", ""));
        if (tvProfileEmail != null) tvProfileEmail.setText("📧 " + currentEmail);
        if (tvProfilePhone != null) tvProfilePhone.setText("📞 0988 123 456");

        if (tvHeightValue != null) tvHeightValue.setText("170 cm");
        if (tvWeightValue != null) tvWeightValue.setText("65 kg");
        if (tvBloodTypeValue != null) tvBloodTypeValue.setText("O+");
    }

    private void handleChangePassword() {
        String oldPass = edtOldPassword.getText() != null ? edtOldPassword.getText().toString().trim() : "";
        String newPass = edtNewPassword.getText() != null ? edtNewPassword.getText().toString().trim() : "";

        if (layoutOldPassword != null) layoutOldPassword.setError(null);
        if (layoutNewPassword != null) layoutNewPassword.setError(null);

        if (TextUtils.isEmpty(oldPass)) {
            if (layoutOldPassword != null) layoutOldPassword.setError("Vui lòng nhập mật khẩu cũ");
            return;
        }

        if (TextUtils.isEmpty(newPass) || newPass.length() < 6) {
            if (layoutNewPassword != null) layoutNewPassword.setError("Mật khẩu mới phải từ 6 ký tự trở lên");
            return;
        }

        String savedPass = userAccounts.getString(currentEmail, "");

        if (oldPass.equals(savedPass)) {
            userAccounts.edit().putString(currentEmail, newPass).apply();
            Toast.makeText(getContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();

            edtOldPassword.setText("");
            edtNewPassword.setText("");
        } else {
            if (layoutOldPassword != null) layoutOldPassword.setError("Mật khẩu cũ không chính xác");
        }
    }

    private void handleLogout() {
        userPrefs.edit().clear().apply();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}