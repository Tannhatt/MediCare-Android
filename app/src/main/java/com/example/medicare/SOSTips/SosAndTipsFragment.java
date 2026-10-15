package com.example.medicare.SOSTips;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class SosAndTipsFragment extends Fragment {

    private MaterialButton btnSOS;
    private MaterialButton btnCallFamily;
    private RecyclerView rvTips;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sos_and_tips, container, false);

        btnSOS = view.findViewById(R.id.btnSOS);
        btnCallFamily = view.findViewById(R.id.btnCallFamily);
        rvTips = view.findViewById(R.id.rvTips);

        // 1. NÚT GỌI 115
        if (btnSOS != null) {
            btnSOS.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:115"));
                startActivity(intent);
            });
        }

        // 2. NÚT GỌI NGƯỜI THÂN (Lấy từ SharedPreferences hoặc cho cài đặt số)
        if (btnCallFamily != null) {
            btnCallFamily.setOnClickListener(v -> {
                SharedPreferences prefs = requireContext().getSharedPreferences("EmergencyData", Context.MODE_PRIVATE);
                String familyNumber = prefs.getString("family_phone", "");

                if (familyNumber.isEmpty()) {
                    // Mở dialog cho nhập số người thân lần đầu
                    showSetFamilyPhoneDialog();
                } else {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + familyNumber));
                    startActivity(intent);
                }
            });

            // Nhấn giữ để đổi số người thân
            btnCallFamily.setOnLongClickListener(v -> {
                showSetFamilyPhoneDialog();
                return true;
            });
        }

        // 3. RECYCLERVIEW CẨM NANG SƠ CỨU
        if (rvTips != null) {
            rvTips.setLayoutManager(new LinearLayoutManager(getContext()));

            List<Tip> dummyTips = new ArrayList<>();
            dummyTips.add(new Tip("Sơ cứu người bị ngất xỉu", "Đặt bệnh nhân nằm ngửa, kê cao chân, nới lỏng quần áo và gọi cấp cứu nếu không tỉnh lại sau 1 phút.", R.drawable.socuu));
            dummyTips.add(new Tip("Xử lý vết bỏng nhẹ", "Ngâm ngay vết bỏng vào nước mát (không dùng nước đá) khoảng 15-20 phút để giảm nhiệt.", R.drawable.socuu));
            dummyTips.add(new Tip("Cầm máu vết thương hở", "Dùng miếng gạc hoặc vải sạch ấn chặt lên vết thương liên tục cho đến khi máu ngừng chảy.", R.drawable.socuu));

            TipAdapter adapter = new TipAdapter(dummyTips);
            rvTips.setAdapter(adapter);
        }

        return view;
    }

    private void showSetFamilyPhoneDialog() {
        EditText edtPhone = new EditText(requireContext());
        edtPhone.setHint("Nhập số điện thoại người thân...");
        edtPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cài đặt Số Người Thân Khẩn Cấp")
                .setView(edtPhone)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String phone = edtPhone.getText().toString().trim();
                    if (!phone.isEmpty()) {
                        SharedPreferences prefs = requireContext().getSharedPreferences("EmergencyData", Context.MODE_PRIVATE);
                        prefs.edit().putString("family_phone", phone).apply();
                        Toast.makeText(requireContext(), "Đã lưu số người thân khẩn cấp!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}