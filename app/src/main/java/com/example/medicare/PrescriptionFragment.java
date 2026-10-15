package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.example.medicare.MedicationD.MedicalProfileFragment;

public class PrescriptionFragment extends Fragment {

    private RecyclerView rvPrescriptionList;
    private MedicationPrescriptionAdapter adapter;
    private LinearLayout layoutEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_prescription, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ View giao diện mới
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        rvPrescriptionList = view.findViewById(R.id.rvPrescriptionList);

        if (rvPrescriptionList != null) {
            rvPrescriptionList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        // Tải danh sách đơn thuốc
        loadPrescriptions();
    }

    private void loadPrescriptions() {
        SharedPreferences prefs = requireContext().getSharedPreferences("PrescriptionData", Context.MODE_PRIVATE);
        boolean hasPrescription = prefs.getBoolean("has_prescription", false);

        List<Prescription> list = new ArrayList<>();

        if (hasPrescription) {
            String savedTitle = prefs.getString("saved_title", "Đơn thuốc: Sốt cảm cúm mùa");
            String savedMeds = prefs.getString("saved_meds", "");
            String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            // Tự động đối chiếu với Hồ sơ y tế xem có trùng dị ứng thuốc không
            SharedPreferences healthPrefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);
            boolean isAllergic = MedicalProfileFragment.checkDrugAllergyConflict(healthPrefs, savedMeds);
            String allergyNote = isAllergic ? "Đơn thuốc chứa thành phần thuộc danh sách dị ứng của bệnh nhân!" : "";

            String lifestyle = "• Dinh dưỡng: Ăn cháo ấm, uống bù Oresol, kiêng đồ chua/cay.\n• Giấc ngủ: Ngủ đủ 8 tiếng, tránh làm việc căng thẳng.\n• Vận động: Tránh tập luyện cường độ cao trong thời gian sốt.";

            Prescription rx = new Prescription(
                    "1",
                    savedTitle,
                    "Ngày kê: " + currentDate,
                    "Bác sĩ Chuyên khoa MediCare",
                    savedMeds,
                    lifestyle,
                    isAllergic,
                    allergyNote
            );
            list.add(rx);
        }

        // Cập nhật trạng thái hiển thị
        if (list.isEmpty()) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.GONE);
        } else {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.VISIBLE);

            // Khởi tạo Adapter
            adapter = new MedicationPrescriptionAdapter(list, new MedicationPrescriptionAdapter.OnPrescriptionClickListener() {
                @Override
                public void onItemClick(Prescription prescription) {
                    // Xem chi tiết bệnh án
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, PrescriptionDetailFragment.newInstance(prescription))
                            .addToBackStack(null)
                            .commit();
                }

                @Override
                public void onDeleteClick(Prescription prescription, int position) {
                    // Xóa đơn thuốc khỏi bộ nhớ
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.remove("has_prescription");
                    editor.remove("saved_title");
                    editor.remove("saved_meds");
                    editor.apply();

                    Toast.makeText(requireContext(), "Đã xóa đơn thuốc khỏi tủ!", Toast.LENGTH_SHORT).show();
                    loadPrescriptions(); // Tải lại giao diện
                }
            });

            if (rvPrescriptionList != null) {
                rvPrescriptionList.setAdapter(adapter);
            }
        }
    }
}