package com.example.medicare;

import android.app.AlertDialog;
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

import java.util.ArrayList;
import java.util.List;

public class DoctorBookingFragment extends Fragment {

    private RecyclerView rvDoctorList;
    private DoctorAdapter adapter;
    private List<Doctor> doctorList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_doctor_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ ID chuẩn từ fragment_doctor_booking.xml
        ImageView btnBack = view.findViewById(R.id.btnBackDoctorBooking);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rvDoctorList = view.findViewById(R.id.rvDoctorList);
        if (rvDoctorList != null) {
            rvDoctorList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        initDoctorData();

        // Click từng Bác sĩ -> Bật Dialog Xác Nhận Đặt Lịch
        adapter = new DoctorAdapter(doctorList, this::showBookingConfirmDialog);
        if (rvDoctorList != null) {
            rvDoctorList.setAdapter(adapter);
        }
    }

    private void initDoctorData() {
        doctorList.clear();
        doctorList.add(new Doctor("BS. CKII Lê Hoàng Nam", "Tim Mạch", "Bệnh viện Chợ Rẫy", 4.9, "350.000đ", "08:00 - 11:30"));
        doctorList.add(new Doctor("ThS. BS Trần Thị Minh", "Nhi Khoa", "Bệnh viện Nhi Đồng 1", 4.8, "250.000đ", "13:30 - 17:00"));
        doctorList.add(new Doctor("PGS. TS Nguyễn Quốc Bảo", "Nội Khoa & Tiêu Hóa", "Bệnh viện Đại học Y Dược", 5.0, "500.000đ", "08:00 - 16:00"));
        doctorList.add(new Doctor("BS. CKI Phạm Thanh Thảo", "Da Liễu", "Phòng khám MediCare Trung Sơn", 4.7, "200.000đ", "08:00 - 17:30"));
    }

    private void showBookingConfirmDialog(Doctor doctor) {
        new AlertDialog.Builder(requireContext())
                .setTitle("📅 Xác nhận đặt lịch khám")
                .setMessage("Bạn có chắc chắn muốn đặt lịch khám với:\n\n• " + doctor.getName() + "\n• Chuyên khoa: " + doctor.getSpecialty() + "\n• Tại: " + doctor.getHospital() + "\n• Chi phí: " + doctor.getPrice())
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    Toast.makeText(getContext(), "🎉 Đặt lịch thành công! Phiếu khám đã được lưu vào Hồ sơ.", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}