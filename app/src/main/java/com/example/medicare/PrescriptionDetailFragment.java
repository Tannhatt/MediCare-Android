package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.medicare.MedicationD.Medication;
import com.google.android.material.button.MaterialButton;

import java.util.concurrent.Executors;

public class PrescriptionDetailFragment extends Fragment {

    private static final String ARG_PRESCRIPTION = "prescription_item";
    private Prescription prescription;

    public static PrescriptionDetailFragment newInstance(Prescription prescription) {
        PrescriptionDetailFragment fragment = new PrescriptionDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRESCRIPTION, prescription);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_prescription_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            prescription = (Prescription) getArguments().getSerializable(ARG_PRESCRIPTION);
        }

        // Ánh xạ ID chuẩn với fragment_prescription_detail.xml
        ImageView btnBack = view.findViewById(R.id.btnBackDetail);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvDiagnosis = view.findViewById(R.id.tvDetailDiagnosis);
        TextView tvDoctorHospital = view.findViewById(R.id.tvDetailDoctorAndHospital);
        TextView tvDate = view.findViewById(R.id.tvDetailDate);
        TextView tvDoctorNotes = view.findViewById(R.id.tvDoctorNotes);
        MaterialButton btnSyncToSchedule = view.findViewById(R.id.btnSyncToSchedule);

        if (prescription != null) {
            if (tvDiagnosis != null) {
                tvDiagnosis.setText("Chẩn đoán: " + (prescription.getTitle() != null ? prescription.getTitle() : "Viêm dạ dày cấp"));
            }
            if (tvDoctorHospital != null) {
                tvDoctorHospital.setText("Kê bởi: " + (prescription.getDoctorName() != null ? prescription.getDoctorName() : "BS. CKII Lê Hoàng Nam") + " • BV Chợ Rẫy");
            }
            if (tvDate != null) {
                tvDate.setText("Ngày khám: " + (prescription.getDate() != null ? prescription.getDate() : "28/10/2026") + " • Điều trị: 14 ngày");
            }
        }

        if (tvDoctorNotes != null) {
            tvDoctorNotes.setText("Uống Nexium trước khi ăn sáng 30 phút. Kiêng đồ cay nóng, bia rượu và chất kích thích trong thời gian sử dụng thuốc.");
        }

        // Nút nạp toàn bộ đơn này vào Lịch uống thuốc Room DB
        if (btnSyncToSchedule != null) {
            btnSyncToSchedule.setOnClickListener(v -> {
                AppDatabase db = AppDatabase.getInstance(requireContext());
                Executors.newSingleThreadExecutor().execute(() -> {
                    db.medicationDao().insert(new Medication("Nexium 40mg", "1 viên • Sáng", "07:30"));
                    db.medicationDao().insert(new Medication("Phosphalugel", "1 gói • Trưa", "11:30"));
                });

                Toast.makeText(getContext(), "⚡ Đã nạp đơn thuốc vào Lịch uống thuốc hôm nay!", Toast.LENGTH_LONG).show();
            });
        }
    }
}