package com.example.medicare;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;

public class SosAndTipsFragment extends Fragment {

    private MaterialButton btnSOS;
    private MaterialButton btnCallFamily;
    private RecyclerView rvTips;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Chú ý: Đổi tên layout thành fragment_sos_and_tips
        View view = inflater.inflate(R.layout.fragment_sos_and_tips, container, false);

        // 1. Ánh xạ View từ view thay vì Activity
        btnSOS = view.findViewById(R.id.btnSOS);
        btnCallFamily = view.findViewById(R.id.btnCallFamily);
        rvTips = view.findViewById(R.id.rvTips);

        // 2. Logic Nút GỌI 115
        btnSOS.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:115"));
            startActivity(intent);
        });

        // 3. Logic Nút GỌI NGƯỜI THÂN
        btnCallFamily.setOnClickListener(v -> {
            String familyPhoneNumber = "0912345678";
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + familyPhoneNumber));
            startActivity(intent);
        });

        // 4. Cài đặt cho RecyclerView (Danh sách cẩm nang)
        rvTips.setLayoutManager(new LinearLayoutManager(getContext()));

        // Tạo dữ liệu mồi để lên hình
        java.util.List<Tip> dummyTips = new java.util.ArrayList<>();
        dummyTips.add(new Tip("Sơ cứu người bị ngất xỉu", "Đặt bệnh nhân nằm ngửa, kê cao chân, nới lỏng quần áo và gọi cấp cứu nếu không tỉnh lại sau 1 phút.", R.drawable.socuu));
        dummyTips.add(new Tip("Xử lý vết bỏng nhẹ", "Ngâm ngay vết bỏng vào nước mát (không dùng nước đá) khoảng 15-20 phút để giảm nhiệt.", R.drawable.socuu));
        dummyTips.add(new Tip("Cầm máu vết thương hở", "Dùng miếng gạc hoặc vải sạch ấn chặt lên vết thương liên tục cho đến khi máu ngừng chảy.", R.drawable.socuu));

        // Lắp Adapter vào RecyclerView
        TipAdapter adapter = new TipAdapter(dummyTips);
        rvTips.setAdapter(adapter);

        return view;
    }
}