package com.example.medicare;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class DoctorBookingFragment extends Fragment {

    private RecyclerView rvDoctorList;
    private DoctorAdapter adapter;

    private final List<Doctor> allDoctors = new ArrayList<>();
    private final List<Doctor> filteredDoctors = new ArrayList<>();
    private String selectedSpecialty = "Tất cả";
    private String currentKeyword = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_doctor_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackDoctorBooking);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rvDoctorList = view.findViewById(R.id.rvDoctorList);
        if (rvDoctorList != null) {
            rvDoctorList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        // Nạp dữ liệu vào danh sách gốc và sao chép sang danh sách hiển thị
        initDoctorData();
        filteredDoctors.clear();
        filteredDoctors.addAll(allDoctors);

        // Truyền filteredDoctors vào Adapter để cập nhật khi lọc
        adapter = new DoctorAdapter(filteredDoctors, this::showBookingConfirmDialog);
        if (rvDoctorList != null) {
            rvDoctorList.setAdapter(adapter);
        }

        // 1. Lắng nghe sự kiện chọn Chip chuyên khoa
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupSpecialty);
        if (chipGroup != null) {
            chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
                if (checkedIds.isEmpty()) {
                    selectedSpecialty = "Tất cả";
                } else {
                    int id = checkedIds.get(0);
                    if (id == R.id.chipSpecCardio) {
                        selectedSpecialty = "Tim mạch";
                    } else if (id == R.id.chipSpecGastro) {
                        selectedSpecialty = "Tiêu hóa";
                    } else if (id == R.id.chipSpecPediatrics) {
                        selectedSpecialty = "Nhi khoa";
                    } else if (id == R.id.chipSpecDermatology) {
                        selectedSpecialty = "Da liễu";
                    } else {
                        selectedSpecialty = "Tất cả";
                    }
                }
                filterDoctors();
            });
        }

        // 2. Lắng nghe ô tìm kiếm theo thời gian thực
        EditText edtSearch = view.findViewById(R.id.edtSearchDoctor);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentKeyword = s != null ? s.toString().trim().toLowerCase() : "";
                    filterDoctors();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void initDoctorData() {
        allDoctors.clear();

        // 1. CHUYÊN KHOA TIM MẠCH (3 bác sĩ)
        allDoctors.add(new Doctor("BS. CKII Lê Hoàng Nam", "Tim Mạch", "Bệnh viện Chợ Rẫy", 4.9, "350.000đ", "08:00 - 11:30"));
        allDoctors.add(new Doctor("PGS. TS. BS Nguyễn Minh Tuấn", "Tim Mạch Can Thiệp", "Viện Tim TP.HCM", 5.0, "450.000đ", "08:30 - 16:00"));
        allDoctors.add(new Doctor("ThS. BS Đỗ Thị Thanh Hương", "Nội Tim Mạch", "Bệnh viện Nhân Dân 115", 4.8, "300.000đ", "13:30 - 17:00"));

        // 2. CHUYÊN KHOA TIÊU HÓA (3 bác sĩ)
        allDoctors.add(new Doctor("PGS. TS Nguyễn Quốc Bảo", "Nội Khoa & Tiêu Hóa", "Bệnh viện Đại học Y Dược", 5.0, "500.000đ", "08:00 - 16:00"));
        allDoctors.add(new Doctor("BS. CKI Trần Văn Hùng", "Tiêu Hóa - Gan Mật", "Bệnh viện Bình Dân", 4.7, "280.000đ", "07:30 - 11:30"));
        allDoctors.add(new Doctor("ThS. BS Lê Ngọc Mai", "Nội Soi Tiêu Hóa", "Phòng khám Đa khoa MediCare Q.1", 4.8, "320.000đ", "13:00 - 17:30"));

        // 3. CHUYÊN KHOA NHI KHOA (3 bác sĩ)
        allDoctors.add(new Doctor("ThS. BS Trần Thị Minh", "Nhi Khoa", "Bệnh viện Nhi Đồng 1", 4.8, "250.000đ", "13:30 - 17:00"));
        allDoctors.add(new Doctor("BS. CKII Phạm Hữu Đức", "Hô Hấp & Nhi Khoa", "Bệnh viện Nhi Đồng 2", 4.9, "300.000đ", "08:00 - 12:00"));
        allDoctors.add(new Doctor("BS. CKI Võ Thị Kim Oanh", "Dinh Dưỡng & Nhi Khoa", "Bệnh viện Nhi Đồng Thành Phố", 4.7, "220.000đ", "16:30 - 20:00"));

        // 4. CHUYÊN KHOA DA LIỄU (3 bác sĩ)
        allDoctors.add(new Doctor("BS. CKI Phạm Thanh Thảo", "Da Liễu", "Phòng khám MediCare Trung Sơn", 4.7, "200.000đ", "08:00 - 17:30"));
        allDoctors.add(new Doctor("ThS. BS Hoàng Gia Bảo", "Da Liễu & Thẩm Mỹ Nội Khoa", "Bệnh viện Da Liễu TP.HCM", 4.9, "350.000đ", "08:00 - 16:30"));
        allDoctors.add(new Doctor("BS. CKI Nguyễn Thị Lan Anh", "Da Liễu Dị Ứng", "Bệnh viện FV Quận 7", 4.8, "400.000đ", "09:00 - 17:00"));
    }

    private void showBookingConfirmDialog(Doctor doctor) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, DoctorDetailBookingFragment.newInstance(
                        doctor.getName(),
                        doctor.getSpecialty(),
                        doctor.getHospital(),
                        doctor.getPrice()
                ))
                .addToBackStack(null)
                .commit();
    }

    private void filterDoctors() {
        filteredDoctors.clear();
        String specLower = selectedSpecialty.toLowerCase();

        for (Doctor doc : allDoctors) {
            String name = doc.getName() != null ? doc.getName().toLowerCase() : "";
            String spec = doc.getSpecialty() != null ? doc.getSpecialty().toLowerCase() : "";

            boolean matchSpec = selectedSpecialty.equals("Tất cả") || spec.contains(specLower);
            boolean matchSearch = currentKeyword.isEmpty()
                    || name.contains(currentKeyword)
                    || spec.contains(currentKeyword);

            if (matchSpec && matchSearch) {
                filteredDoctors.add(doc);
            }
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}