package com.example.medicare;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
import java.util.Calendar;
import java.util.Locale;

public class DoctorDetailBookingFragment extends Fragment {

    private static final String ARG_NAME = "doc_name";
    private static final String ARG_SPECIALTY = "doc_specialty";
    private static final String ARG_HOSPITAL = "doc_hospital";
    private static final String ARG_FEE = "doc_fee";

    private static final String ARG_TITLE = "toolbar_title";

    private String doctorName, specialty, hospital, fee, title;
    private String selectedDateStr = "";

    public static DoctorDetailBookingFragment newInstance(String name, String specialty, String hospital, String fee) {
        return newInstanceWithTitle(name, specialty, hospital, fee, "Đặt Lịch Bác Sĩ Chuyên Khoa");
    }

    public static DoctorDetailBookingFragment newInstanceWithTitle(String name, String specialty, String hospital, String fee, String toolbarTitle) {
        DoctorDetailBookingFragment fragment = new DoctorDetailBookingFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putString(ARG_SPECIALTY, specialty);
        args.putString(ARG_HOSPITAL, hospital);
        args.putString(ARG_FEE, fee);
        args.putString(ARG_TITLE, toolbarTitle);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_doctor_detail_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            title = getArguments().getString(ARG_TITLE, "Đặt Lịch Bác Sĩ Chuyên Khoa");
            doctorName = getArguments().getString(ARG_NAME, "BS. Chuyên Khoa");
            specialty = getArguments().getString(ARG_SPECIALTY, "Đa khoa");
            hospital = getArguments().getString(ARG_HOSPITAL, "Bệnh viện Đa khoa MediCare");
            fee = getArguments().getString(ARG_FEE, "250.000 đ");
        }

        ImageView btnBack = view.findViewById(R.id.btnBackDoctorDetail);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        TextView tvName = view.findViewById(R.id.tvDetailDoctorName);
        TextView tvAge = view.findViewById(R.id.tvDetailDoctorAge);
        TextView tvSpec = view.findViewById(R.id.tvDetailDoctorSpecialty);
        TextView tvHosp = view.findViewById(R.id.tvDetailDoctorHospital);
        TextView tvDept = view.findViewById(R.id.tvDetailDoctorDepartment);
        TextView tvSkills = view.findViewById(R.id.tvDetailDoctorSkills);
        TextView tvFee = view.findViewById(R.id.tvDetailDoctorFee);
        TextView tvToolbarTitle = view.findViewById(R.id.tvDoctorDetailToolbarTitle);

        tvToolbarTitle.setText(title);
        tvName.setText(doctorName);
        tvSpec.setText("Chuyên ngành: " + specialty);
        tvHosp.setText("🏥 Nơi làm việc: " + hospital);
        tvFee.setText(fee);

        // Tự động điền thông tin Tuổi, Khoa làm việc và Kỹ năng chuyên môn sát với từng chuyên ngành
        populateDoctorExpertise(specialty, tvAge, tvDept, tvSkills);

        // Mặc định ngày khám là ngày mai
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        selectedDateStr = sdf.format(cal.getTime());

        TextView tvSelectedDate = view.findViewById(R.id.tvSelectedBookingDate);
        tvSelectedDate.setText("Ngày khám: " + selectedDateStr);

        View btnPickDate = view.findViewById(R.id.btnPickAppointmentDate);
        btnPickDate.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(requireContext(), (datePicker, year, month, dayOfMonth) -> {
                selectedDateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month + 1, year);
                tvSelectedDate.setText("Ngày khám: " + selectedDateStr);
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dialog.show();
        });

        ChipGroup chipGroupTime = view.findViewById(R.id.chipGroupBookingTime);
        TextInputEditText edtNote = view.findViewById(R.id.edtBookingSymptomNote);

        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmDoctorBooking);
        btnConfirm.setOnClickListener(v -> {
            String selectedTime;
            int checkedChipId = chipGroupTime.getCheckedChipId();
            if (checkedChipId != View.NO_ID) {
                Chip chip = view.findViewById(checkedChipId);
                if (chip != null) selectedTime = chip.getText().toString();
                else {
                    selectedTime = "08:30 - 09:00";
                }
            } else {
                selectedTime = "08:30 - 09:00";
            }

            String note = edtNote.getText() != null ? edtNote.getText().toString().trim() : "";
            String bookingCode = "KB-" + (System.currentTimeMillis() % 100000);

            String summary = "Mã phiếu khám: #" + bookingCode
                    + "\n👨‍⚕️ Bác sĩ: " + doctorName
                    + "\n🩺 Chuyên khoa: " + specialty
                    + "\n🏥 Nơi khám: " + hospital
                    + "\n📅 Thời gian: " + selectedTime + " ngày " + selectedDateStr
                    + "\n💰 Chi phí dự kiến: " + fee
                    + (note.isEmpty() ? "" : "\n📝 Ghi chú: " + note);

            ActivityNotificationManager.logActivity(
                    requireContext(),
                    "Đặt lịch Bác sĩ chuyên khoa (#" + bookingCode + ")",
                    doctorName + " (" + specialty + ") • " + selectedTime + " ngày " + selectedDateStr,
                    "DOCTOR"
            );

            new AlertDialog.Builder(requireContext())
                    .setTitle("✅ Đặt Lịch Khám Thành Công!")
                    .setMessage(summary)
                    .setCancelable(false)
                    .setNeutralButton("📱 Xem Mã QR Lịch Hẹn", (d, which) -> {
                        QrCodeHelper.showQrDialog(
                                requireContext(),
                                "👨‍⚕️ Mã QR Lịch Hẹn Bác Sĩ",
                                doctorName + " • " + hospital + "\n" + selectedTime + " ngày " + selectedDateStr,
                                "DOC-" + bookingCode,
                                "Dùng mã QR này để đối chiếu khi bác sĩ đến khám"
                        );
                    })
                    .setPositiveButton("Hoàn Tất", (d, which) -> getParentFragmentManager().popBackStack())
                    .show();

            new AlertDialog.Builder(requireContext())
                    .setTitle("✅ Đặt Lịch Khám Thành Công!")
                    .setMessage(summary)
                    .setCancelable(false)
                    .setNeutralButton("📱 Xem Mã QR Lịch Hẹn", (d, which) -> {
                        QrCodeHelper.showQrDialog(
                                requireContext(),
                                "👨‍⚕️ Mã QR Lịch Hẹn Bác Sĩ",
                                doctorName + " • " + hospital + "\n" + selectedTime + " ngày " + selectedDateStr,
                                "DOC-" + bookingCode,
                                "Dùng mã QR này để đối chiếu khi bác sĩ đến khám"
                        );
                    })
                    .setPositiveButton("Hoàn Tất", (d, which) -> getParentFragmentManager().popBackStack())
                    .show();
        });
    }

    private void populateDoctorExpertise(String spec, TextView tvAge, TextView tvDept, TextView tvSkills) {
        String s = spec != null ? spec.toLowerCase() : "";
        if (s.contains("tim")) {
            tvAge.setText("🎂 Tuổi: 48 tuổi (22 năm kinh nghiệm)");
            tvDept.setText("🏢 Khoa công tác: Khoa Nội Tim Mạch & Can Thiệp - Tầng 3");
            tvSkills.setText("• Tầm soát, chẩn đoán và điều trị tăng huyết áp, suy tim, rối loạn nhịp tim.\n• Siêu âm Doppler tim và mạch máu chuyên sâu.\n• Tư vấn phục hồi chức năng tim mạch và phòng ngừa đột quỵ.");
        } else if (s.contains("tiêu hóa") || s.contains("dạ dày")) {
            tvAge.setText("🎂 Tuổi: 44 tuổi (18 năm kinh nghiệm)");
            tvDept.setText("🏢 Khoa công tác: Khoa Nội Tiêu Hóa - Gan Mật - Tầng 2");
            tvSkills.setText("• Nội soi dạ dày - đại tràng không đau chẩn đoán sớm bệnh lý tiêu hóa.\n• Điều trị trào ngược dạ dày thực quản (GERD), viêm loét dạ dày HP.\n• Tư vấn dinh dưỡng và điều trị bệnh lý gan nhiễm mỡ, viêm gan.");
        } else if (s.contains("nhi")) {
            tvAge.setText("🎂 Tuổi: 41 tuổi (15 năm kinh nghiệm)");
            tvDept.setText("🏢 Khoa công tác: Khoa Nhi Tổng Hợp & Hô Hấp Nhi - Khu B");
            tvSkills.setText("• Khám và điều trị các bệnh lý hô hấp, tiêu hóa, sốt virus ở trẻ nhỏ.\n• Tư vấn phác đồ tiêm chủng, dinh dưỡng tăng đề kháng và phát triển chiều cao.\n• Theo dõi sức khỏe định kỳ cho trẻ sơ sinh và trẻ nhỏ.");
        } else if (s.contains("da liễu")) {
            tvAge.setText("🎂 Tuổi: 39 tuổi (13 năm kinh nghiệm)");
            tvDept.setText("🏢 Khoa công tác: Khoa Da Liễu & Thẩm Mỹ Nội Khoa - Tầng 4");
            tvSkills.setText("• Điều trị chuyên sâu viêm da cơ địa, dị ứng, nấm da và mụn trứng cá.\n• Ứng dụng công nghệ Laser điều trị sẹo rỗ, sắc tố da an toàn.\n• Tư vấn chăm sóc và phục hồi hàng rào bảo vệ da nhạy cảm.");
        } else {
            tvAge.setText("🎂 Tuổi: 45 tuổi (19 năm kinh nghiệm)");
            tvDept.setText("🏢 Khoa công tác: Khoa Khám Bệnh Chuyên Khoa Tổng Hợp - Khu A");
            tvSkills.setText("• Khám lâm sàng tổng quát, tầm soát sức khỏe định kỳ chuyên sâu.\n• Đọc kết quả xét nghiệm sinh hóa, chẩn đoán hình ảnh và kê đơn điều trị.\n• Tư vấn phác đồ dự phòng các bệnh lý mãn tính.");
        }
    }
}