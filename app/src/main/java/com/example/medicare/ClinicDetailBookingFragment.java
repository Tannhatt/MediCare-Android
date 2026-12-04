package com.example.medicare;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ClinicDetailBookingFragment extends Fragment {

    private static final String ARG_CLINIC = "clinic_obj";
    private static final String ARG_EDIT_RECORD = "edit_record_obj";

    private Clinic clinic;
    private ClinicBookingStorage.BookingRecord editingRecord;

    private String selectedSpecialty = "";
    private String selectedDoctor = "Bác sĩ trực chuyên khoa (Cơ sở sắp xếp)";
    private String selectedTime = "08:00 - 09:00";
    private String selectedDate = "";

    public static ClinicDetailBookingFragment newInstance(Clinic clinic) {
        ClinicDetailBookingFragment f = new ClinicDetailBookingFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_CLINIC, clinic);
        f.setArguments(args);
        return f;
    }

    public static ClinicDetailBookingFragment newInstanceForEdit(ClinicBookingStorage.BookingRecord record) {
        ClinicDetailBookingFragment f = new ClinicDetailBookingFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_CLINIC, ClinicBookingFragment.findClinicById(record.clinicId));
        args.putSerializable(ARG_EDIT_RECORD, record);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_clinic_detail_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            clinic = (Clinic) getArguments().getSerializable(ARG_CLINIC);
            editingRecord = (ClinicBookingStorage.BookingRecord) getArguments().getSerializable(ARG_EDIT_RECORD);
        }

        ImageView btnBack = view.findViewById(R.id.btnBackClinicDetail);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvHeaderTitle = view.findViewById(R.id.tvClinicDetailHeaderTitle);
        TextView tvClinicName = view.findViewById(R.id.tvDetailClinicName);
        TextView tvClinicMeta = view.findViewById(R.id.tvDetailClinicMeta);

        if (clinic != null) {
            tvClinicName.setText(clinic.getName());
            tvClinicMeta.setText("Loại hình: " + clinic.getType()
                    + "\nĐịa chỉ: " + clinic.getAddress()
                    + "\nGiờ hoạt động: " + clinic.getWorkingHours()
                    + "\nChi phí dự kiến: " + clinic.getFeeRange());
        }

        // 1. Nạp danh sách chuyên khoa
        ChipGroup cgSpec = view.findViewById(R.id.cgClinicSpecialties);
        if (clinic != null && clinic.getSpecialties() != null) {
            for (int i = 0; i < clinic.getSpecialties().size(); i++) {
                String sp = clinic.getSpecialties().get(i);
                Chip chip = new Chip(requireContext());
                chip.setText(sp);
                chip.setCheckable(true);
                boolean shouldCheck = (editingRecord != null)
                        ? sp.equals(editingRecord.specialty)
                        : (i == 0);
                if (shouldCheck) {
                    chip.setChecked(true);
                    selectedSpecialty = sp;
                }
                chip.setOnClickListener(v -> selectedSpecialty = sp);
                cgSpec.addView(chip);
            }
        }

        // 2. Nạp danh sách bác sĩ tại cơ sở
        ChipGroup cgDoc = view.findViewById(R.id.cgClinicDoctors);
        List<String> docOptions = new ArrayList<>();
        docOptions.add("Bác sĩ trực chuyên khoa (Cơ sở sắp xếp)");
        if (clinic != null && clinic.getDoctorsAtClinic() != null) {
            docOptions.addAll(clinic.getDoctorsAtClinic());
        }
        for (int i = 0; i < docOptions.size(); i++) {
            String docName = docOptions.get(i);
            Chip chip = new Chip(requireContext());
            chip.setText(docName);
            chip.setCheckable(true);
            boolean shouldCheck = (editingRecord != null)
                    ? docName.equals(editingRecord.doctorName)
                    : (i == 0);
            if (shouldCheck) {
                chip.setChecked(true);
                selectedDoctor = docName;
            }
            chip.setOnClickListener(v -> selectedDoctor = docName);
            cgDoc.addView(chip);
        }

        // 3. Thông tin người khám & Import nhanh
        TextInputEditText edtName = view.findViewById(R.id.edtClinicPatientName);
        TextInputEditText edtPhone = view.findViewById(R.id.edtClinicPatientPhone);
        TextInputEditText edtAgeGender = view.findViewById(R.id.edtClinicPatientAgeGender);
        TextInputEditText edtSymptom = view.findViewById(R.id.edtClinicPatientSymptom);

        MaterialButton btnImport = view.findViewById(R.id.btnImportPatientProfile);
        btnImport.setOnClickListener(v -> {
            SharedPreferences userPrefs = requireContext().getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
            SharedPreferences medPrefs = requireContext().getSharedPreferences("MedicalProfilePrefs", Context.MODE_PRIVATE);

            String savedName = userPrefs.getString("userName", "Nguyễn Nhật Tân");
            String savedPhone = userPrefs.getString("userPhone", "0909 123 456");
            String height = medPrefs.getString("height", "170");
            String weight = medPrefs.getString("weight", "65");

            edtName.setText(savedName);
            edtPhone.setText(savedPhone);
            edtAgeGender.setText("24 tuổi - Nam (Cao " + height + "cm, Nặng " + weight + "kg)");
            Toast.makeText(getContext(), "⚡ Đã điền tự động thông tin từ Hồ sơ cá nhân!", Toast.LENGTH_SHORT).show();
        });

        // 4. Ngày & Khung giờ khám
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        selectedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime());

        TextView tvPickDate = view.findViewById(R.id.tvClinicPickDate);
        ChipGroup cgTime = view.findViewById(R.id.cgClinicTimeSlots);
        MaterialButton btnSubmit = view.findViewById(R.id.btnSubmitClinicBooking);

        // Nếu đang ở chế độ Chỉnh sửa lịch đã đặt -> Điền lại toàn bộ dữ liệu cũ
        if (editingRecord != null) {
            tvHeaderTitle.setText("Chỉnh Sửa Phiếu Khám #" + editingRecord.bookingCode);
            btnSubmit.setText("Lưu Cập Nhật Phiếu Khám");
            edtName.setText(editingRecord.patientName);
            edtPhone.setText(editingRecord.patientPhone);
            edtAgeGender.setText(editingRecord.patientAgeGender);
            edtSymptom.setText(editingRecord.symptom);
            selectedDate = editingRecord.date;
            selectedTime = editingRecord.timeSlot;

            for (int i = 0; i < cgTime.getChildCount(); i++) {
                View child = cgTime.getChildAt(i);
                if (child instanceof Chip && ((Chip) child).getText().toString().equals(editingRecord.timeSlot)) {
                    ((Chip) child).setChecked(true);
                }
            }
        }

        tvPickDate.setText("Ngày khám: " + selectedDate + "   (Bấm để đổi ngày)");
        tvPickDate.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(requireContext(), (datePicker, y, m, day) -> {
                selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", day, m + 1, y);
                tvPickDate.setText("Ngày khám: " + selectedDate + "   (Bấm để đổi ngày)");
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dp.show();
        });

        cgTime.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip c = view.findViewById(checkedIds.get(0));
                if (c != null) selectedTime = c.getText().toString();
            }
        });

        btnSubmit.setOnClickListener(v -> {
            String pName = edtName.getText() != null ? edtName.getText().toString().trim() : "";
            String pPhone = edtPhone.getText() != null ? edtPhone.getText().toString().trim() : "";
            String pAge = edtAgeGender.getText() != null ? edtAgeGender.getText().toString().trim() : "";
            String symptom = edtSymptom.getText() != null ? edtSymptom.getText().toString().trim() : "";

            if (pName.isEmpty() || pPhone.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập thông tin người khám hoặc bấm Import từ Hồ sơ!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isEdit = (editingRecord != null);
            String bookingCode = isEdit ? editingRecord.bookingCode : "PK-" + (1000 + (int) (System.currentTimeMillis() % 8999));
            String clinicName = clinic != null ? clinic.getName() : "Phòng khám MediCare";

            ClinicBookingStorage.BookingRecord record = new ClinicBookingStorage.BookingRecord();
            record.bookingCode = bookingCode;
            record.clinicId = clinic != null ? clinic.getId() : "CL-01";
            record.clinicName = clinicName;
            record.specialty = selectedSpecialty;
            record.doctorName = selectedDoctor;
            record.patientName = pName;
            record.patientPhone = pPhone;
            record.patientAgeGender = pAge;
            record.symptom = symptom;
            record.date = selectedDate;
            record.timeSlot = selectedTime;
            record.createdAtMillis = isEdit ? editingRecord.createdAtMillis : System.currentTimeMillis();

            ClinicBookingStorage.saveOrUpdateBooking(requireContext(), record);

            ActivityNotificationManager.logActivity(
                    requireContext(),
                    (isEdit ? "Cập nhật lịch Phòng khám (#" : "Đặt lịch Phòng khám thành công (#") + bookingCode + ")",
                    clinicName + " • Khoa: " + selectedSpecialty + " • BS: " + selectedDoctor + " (" + selectedTime + " ngày " + selectedDate + ")",
                    "CLINIC"
            );

            String receipt = "Mã phiếu hẹn: #" + bookingCode
                    + "\nCơ sở: " + clinicName
                    + "\nChuyên khoa: " + selectedSpecialty
                    + "\nBác sĩ khám: " + selectedDoctor
                    + "\nBệnh nhân: " + pName + " (" + pPhone + ")"
                    + "\nThời gian: " + selectedTime + " ngày " + selectedDate
                    + (symptom.isEmpty() ? "" : "\nTriệu chứng: " + symptom);

            new AlertDialog.Builder(requireContext())
                    .setTitle(isEdit ? "Cập Nhật Lịch Khám Thành Công!" : "Đặt Lịch Phòng Khám Thành Công!")
                    .setMessage(receipt)
                    .setCancelable(false)
                    .setNeutralButton("Xem Mã QR Phiếu Khám", (dialog, which) -> QrCodeHelper.showQrDialog(
                            requireContext(),
                            "Mã QR Check-in Phòng Khám",
                            clinicName + "\n" + selectedSpecialty + " • " + selectedTime + " (" + selectedDate + ")",
                            "CLINIC-" + bookingCode,
                            "Xuất trình mã QR này tại quầy lễ tân để nhận số thứ tự ưu tiên"
                    ))
                    .setPositiveButton("Xem Lịch Sử Đặt", (dialog, which) -> getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new ClinicBookingHistoryFragment())
                            .addToBackStack(null)
                            .commit())
                    .show();
        });
    }
}