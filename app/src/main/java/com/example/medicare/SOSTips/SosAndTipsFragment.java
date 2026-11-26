package com.example.medicare.SOSTips;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;

import java.util.ArrayList;
import java.util.List;

public class SosAndTipsFragment extends Fragment {

    private RecyclerView rvTips;
    private TipAdapter adapter;
    private List<Tip> tipList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sos_and_tips, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackSOS);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        // Nút Gọi Cấp Cứu 115
        View btnCall115 = view.findViewById(R.id.btnCall115);
        if (btnCall115 != null) {
            btnCall115.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:115"));
                startActivity(intent);
            });
        }

        // Nút Gửi GPS SOS
        View btnSendSOSGPS = view.findViewById(R.id.btnSendSOSGPS);
        if (btnSendSOSGPS != null) {
            btnSendSOSGPS.setOnClickListener(v -> {
                Toast.makeText(getContext(), "📡 Đã phát tín hiệu SOS và tọa độ GPS tới danh bạ người thân!", Toast.LENGTH_LONG).show();
            });
        }

        rvTips = view.findViewById(R.id.rvTipsList);
        if (rvTips != null) {
            rvTips.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        initTipData();

        adapter = new TipAdapter(tipList, tip -> {
            Toast.makeText(getContext(), "📖 " + tip.getTitle(), Toast.LENGTH_SHORT).show();
        });

        if (rvTips != null) {
            rvTips.setAdapter(adapter);
        }
    }

    private void initTipData() {
        tipList.clear();
        tipList.add(new Tip("1", "Kỹ thuật ép tim ngoài lồng ngực (CPR)", "🆘 Sơ cứu ngưng tim", "Đặt hai tay lên giữa ngực nạn nhân, ấn mạnh và nhanh với tần số 100-120 lần/phút cho đến khi cấp cứu tới.", "2 phút đọc", "🫀"));
        tipList.add(new Tip("2", "Sơ cứu bỏng nhiệt đúng cách", "🔥 Bỏng & Chấn thương", "Xả nước mát sạch trực tiếp lên vết bỏng từ 15-20 phút. Không thoa kem đánh răng hay đá lạnh lên vết thương.", "3 phút đọc", "🔥"));
        tipList.add(new Tip("3", "Nhận biết dấu hiệu Đột Quỵ (F.A.S.T)", "🧠 Cảnh báo khẩn cấp", "F (Face - Méo miệng), A (Arm - Tê yếu tay chân), S (Speech - Nói ngọng), T (Time - Gọi 115 ngay lập tức).", "2 phút đọc", "🧠"));
        tipList.add(new Tip("4", "Xử lý hóc dị vật đường thở (Thủ thuật Heimlich)", "🫁 Sơ cứu dị vật", "Đứng sau lưng nạn nhân, ôm quanh eo, đấm nhẹ lên trên vùng bụng để đẩy dị vật ra ngoài.", "4 phút đọc", "🍏"));
    }
}