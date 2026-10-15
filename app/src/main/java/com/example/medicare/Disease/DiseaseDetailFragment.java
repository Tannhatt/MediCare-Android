package com.example.medicare.Disease;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.medicare.PrescriptionFragment;
import com.example.medicare.R;
import com.google.android.material.button.MaterialButton;

public class DiseaseDetailFragment extends Fragment {

    private Disease disease;

    public static DiseaseDetailFragment newInstance(Disease disease) {
        DiseaseDetailFragment fragment = new DiseaseDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable("disease_data", disease);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_disease_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            disease = (Disease) getArguments().getSerializable("disease_data");
        }

        if (disease == null) return;

        // Ánh xạ View bài viết Y khoa
        TextView tvTitle = view.findViewById(R.id.tvDiseaseTitle);
        TextView tvOverview = view.findViewById(R.id.tvCauses);
        TextView tvSymptoms = view.findViewById(R.id.tvSymptomsDetail);
        TextView tvAdvice = view.findViewById(R.id.tvAdviceDetail);
        TextView tvPrescription = view.findViewById(R.id.tvPrescriptionDetail);
        MaterialButton btnAdd = view.findViewById(R.id.btnAddPrescription);

        // Đổ dữ liệu Bệnh chi tiết
        if (tvTitle != null) tvTitle.setText(disease.getName());
        if (tvOverview != null) tvOverview.setText(disease.getOverview());
        if (tvSymptoms != null) tvSymptoms.setText(disease.getSymptomsDetail());
        if (tvAdvice != null) tvAdvice.setText(disease.getAdviceDetail());
        if (tvPrescription != null) tvPrescription.setText(disease.getPrescriptionDetail());

        // BẤM NÚT (+): LƯU VÀO TỦ ĐƠN THUỐC VÀ CHUYỂN SANG TRANG ĐƠN THUỐC
        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> {
                SharedPreferences prefs = requireContext().getSharedPreferences("PrescriptionData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString("saved_title", "Đơn thuốc: " + disease.getName());
                editor.putString("saved_meds", disease.getPrescriptionDetail());
                editor.putBoolean("has_prescription", true);
                editor.apply();

                Toast.makeText(requireContext(), "Đã thêm đơn " + disease.getName() + " vào Đơn thuốc!", Toast.LENGTH_SHORT).show();

                // Chuyển thẳng sang trang Quản lý Đơn thuốc
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PrescriptionFragment())
                        .commit();
            });
        }
    }
}