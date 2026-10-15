package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class PrescriptionDetailFragment extends Fragment {

    private Prescription prescription;

    public static PrescriptionDetailFragment newInstance(Prescription rx) {
        PrescriptionDetailFragment fragment = new PrescriptionDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable("rx_data", rx);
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
            prescription = (Prescription) getArguments().getSerializable("rx_data");
        }

        ImageView btnBack = view.findViewById(R.id.btnBack);
        TextView tvPatientStats = view.findViewById(R.id.tvPatientStats);
        TextView tvDiagnosis = view.findViewById(R.id.tvDiagnosis);
        TextView tvMedsTable = view.findViewById(R.id.tvMedsTable);
        TextView tvLifestyle = view.findViewById(R.id.tvLifestyleAdvice);
        CardView cardAlert = view.findViewById(R.id.cardAllergyAlert);
        TextView tvAlertText = view.findViewById(R.id.tvAllergyAlertText);
        MaterialButton btnFindPharmacies = view.findViewById(R.id.btnFindPharmacies);

        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        // Đổ thông tin bệnh nhân
        SharedPreferences healthPrefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);
        String weight = healthPrefs.getString("weight", "65");
        String blood = healthPrefs.getString("blood_type", "O+");
        if (tvPatientStats != null) tvPatientStats.setText("Chỉ số: Cân nặng " + weight + " kg | Nhóm máu: " + blood);

        if (prescription != null) {
            if (tvDiagnosis != null) tvDiagnosis.setText("Chẩn đoán: " + prescription.getTitle());
            if (tvMedsTable != null) tvMedsTable.setText(prescription.getMedsDetail());
            if (tvLifestyle != null) tvLifestyle.setText(prescription.getLifestyleAdvice());

            // Hiển thị cảnh báo dị ứng nếu phát hiện trùng thuốc dị ứng
            if (prescription.isAllergyWarning() && cardAlert != null) {
                cardAlert.setVisibility(View.VISIBLE);
                if (tvAlertText != null) tvAlertText.setText(prescription.getAllergyNote());
            }
        }

        // BẤM NÚT TÌM PHÒNG KHÁM & NHÀ THUỐC
        if (btnFindPharmacies != null) {
            btnFindPharmacies.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PharmacyListFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }
}