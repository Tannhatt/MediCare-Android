package com.example.medicare;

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

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class PrescriptionFragment extends Fragment {

    private RecyclerView rvPrescriptionList;
    private View layoutEmpty;
    private ExtendedFloatingActionButton fabAddPrescription;
    private MedicationPrescriptionAdapter adapter;
    private List<Prescription> prescriptionList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_prescription, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackPrescription);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        rvPrescriptionList = view.findViewById(R.id.rvPrescriptionList);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        fabAddPrescription = view.findViewById(R.id.fabAddPrescription);

        if (rvPrescriptionList != null) {
            rvPrescriptionList.setLayoutManager(new LinearLayoutManager(requireContext()));

            adapter = new MedicationPrescriptionAdapter(prescriptionList, new MedicationPrescriptionAdapter.OnPrescriptionClickListener() {
                @Override
                public void onItemClick(Prescription item) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, PrescriptionDetailFragment.newInstance(item))
                            .addToBackStack(null)
                            .commit();
                }

                @Override
                public void onDeleteClick(Prescription item, int position) {
                    if (position >= 0 && position < prescriptionList.size()) {
                        prescriptionList.remove(position);
                        adapter.notifyItemRemoved(position);
                        checkEmptyState();
                        Toast.makeText(getContext(), "Đã xóa đơn thuốc!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            rvPrescriptionList.setAdapter(adapter);
        }

        if (fabAddPrescription != null) {
            fabAddPrescription.setOnClickListener(v -> {
                Toast.makeText(getContext(), "Tính năng kê đơn nhanh đang được đồng bộ!", Toast.LENGTH_SHORT).show();
            });
        }

        loadPrescriptions();
    }

    // Helper method (Không dùng @Override)
    private void loadPrescriptions() {
        prescriptionList.clear();

        // Dữ liệu mẫu đơn thuốc cá nhân
        prescriptionList.add(new Prescription("1", "Đơn thuốc Viêm Dạ Dày Cấp", "BS. CKII Lê Hoàng Nam", "28/10/2026", "None", "None", true, "not"));
        prescriptionList.add(new Prescription("2", "Đơn thuốc Khám Định Kỳ Huyết Áp", "BS. Nguyễn Văn B", "15/10/2026", "None", "None", true, "not"));

        if (adapter != null) {
            adapter.setPrescriptions(prescriptionList);
        }
        checkEmptyState();
    }

    private void checkEmptyState() {
        if (prescriptionList.isEmpty()) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.GONE);
        } else {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
            if (rvPrescriptionList != null) rvPrescriptionList.setVisibility(View.VISIBLE);
        }
    }
}