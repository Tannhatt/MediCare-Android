package com.example.medicare;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ClinicDetailBookingFragment extends Fragment {

    private static final String ARG_CLINIC = "clinic_obj";
    private Clinic clinic;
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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) {
            clinic = (Clinic) getArguments().getSerializable(ARG_CLINIC);
        }

        Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int primary = ContextCompat.getColor(ctx, R.color.mdc_primary);
        int pad16 = (int) (16 * d);

        LinearLayout root = new LinearLayout(ctx);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F8F9FA"));

        // HEADER 56dp ĐỒNG BỘ
        LinearLayout header = new LinearLayout(ctx);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * d)));
        header.setBackgroundColor(Color.WHITE);
        header.setElevation(4 * d);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(pad16, 0, pad16, 0);

        ImageView btnBack = new ImageView(ctx);
        btnBack.setLayoutParams(new LinearLayout.LayoutParams((int) (32 * d), (int) (32 * d)));
        btnBack.setPadding((int) (4 * d), (int) (4 * d), (int) (4 * d), (int) (4 * d));
        btnBack.setImageResource(android.R.drawable.ic_menu_revert);
        btnBack.setColorFilter(primary);
        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvTitle = new TextView(ctx);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.setMargins((int) (12 * d), 0, 0, 0);
        tvTitle.setLayoutParams(titleLp);
        tvTitle.setText("Chi Tiết & Đặt Lịch Phòng Khám");
        tvTitle.setTextColor(primary);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        header.addView(btnBack);
        header.addView(tvTitle);
        root.addView(header);

        ScrollView scroll = new ScrollView(ctx);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(pad16, pad16, pad16, (int) (28 * d));

        // CARD 1: THÔNG TIN PHÒNG KHÁM / BỆNH VIỆN
        MaterialCardView cardInfo = createCard(ctx, d);
        LinearLayout boxInfo = createBox(ctx, d);

        TextView tvClinicName = new TextView(ctx);
        tvClinicName.setText(clinic != null ? clinic.getName() : "Phòng khám MediCare");
        tvClinicName.setTextColor(Color.parseColor("#212121"));
        tvClinicName.setTextSize(17f);
        tvClinicName.setTypeface(null, Typeface.BOLD);

        TextView tvClinicMeta = new TextView(ctx);
        if (clinic != null) {
            tvClinicMeta.setText("🏥 Loại hình: " + clinic.getType()
                    + "\n📍 Địa chỉ: " + clinic.getAddress()
                    + "\n🕒 Giờ hoạt động: " + clinic.getWorkingHours()
                    + "\n💰 Chi phí dự kiến: " + clinic.getFeeRange());
        }
        tvClinicMeta.setTextColor(Color.parseColor("#424242"));
        tvClinicMeta.setTextSize(13f);
        tvClinicMeta.setPadding(0, (int) (8 * d), 0, 0);

        boxInfo.addView(tvClinicName);
        boxInfo.addView(tvClinicMeta);
        cardInfo.addView(boxInfo);
        body.addView(cardInfo);

        // CARD 2: CHỌN CHUYÊN KHOA & CHỌN BÁC SĨ KHÁM TẠI CƠ SỞ
        MaterialCardView cardDoctor = createCard(ctx, d);
        LinearLayout boxDoctor = createBox(ctx, d);

        boxDoctor.addView(createSectionTitle(ctx, "1. Chọn Chuyên Khoa Khám", primary));

        ChipGroup cgSpec = new ChipGroup(ctx);
        cgSpec.setSingleSelection(true);
        if (clinic != null && clinic.getSpecialties() != null) {
            for (int i = 0; i < clinic.getSpecialties().size(); i++) {
                String sp = clinic.getSpecialties().get(i);
                Chip chip = new Chip(ctx);
                chip.setText(sp);
                chip.setCheckable(true);
                if (i == 0) {
                    chip.setChecked(true);
                    selectedSpecialty = sp;
                }
                chip.setOnClickListener(v -> selectedSpecialty = sp);
                cgSpec.addView(chip);
            }
        }
        boxDoctor.addView(cgSpec);

        TextView tvPickDocLabel = createSectionTitle(ctx, "2. Chọn Bác Sĩ Khám Cho Bạn Tại Cơ Sở", primary);
        tvPickDocLabel.setPadding(0, (int) (12 * d), 0, (int) (4 * d));
        boxDoctor.addView(tvPickDocLabel);

        ChipGroup cgDoc = new ChipGroup(ctx);
        cgDoc.setSingleSelection(true);
        List<String> docOptions = new ArrayList<>();
        docOptions.add("Bác sĩ trực chuyên khoa (Cơ sở sắp xếp)");
        if (clinic != null && clinic.getDoctorsAtClinic() != null) {
            docOptions.addAll(clinic.getDoctorsAtClinic());
        }
        for (int i = 0; i < docOptions.size(); i++) {
            String docName = docOptions.get(i);
            Chip chip = new Chip(ctx);
            chip.setText(docName);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> selectedDoctor = docName);
            cgDoc.addView(chip);
        }
        boxDoctor.addView(cgDoc);
        cardDoctor.addView(boxDoctor);
        body.addView(cardDoctor);

        // CARD 3: THÔNG TIN BỆNH NHÂN (CÓ NÚT IMPORT NHANH TỪ HỒ SƠ)
        MaterialCardView cardPatient = createCard(ctx, d);
        LinearLayout boxPatient = createBox(ctx, d);

        LinearLayout patientHeader = new LinearLayout(ctx);
        patientHeader.setOrientation(LinearLayout.HORIZONTAL);
        patientHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvPatTitle = createSectionTitle(ctx, "3. Thông Tin Người Khám", primary);
        tvPatTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        MaterialButton btnImportProfile = new MaterialButton(ctx);
        btnImportProfile.setText("⚡ Import từ Hồ sơ");
        btnImportProfile.setTextSize(11.5f);
        btnImportProfile.setCornerRadius((int) (16 * d));
        btnImportProfile.setBackgroundColor(Color.parseColor("#E0F2F1"));
        btnImportProfile.setTextColor(primary);

        patientHeader.addView(tvPatTitle);
        patientHeader.addView(btnImportProfile);
        boxPatient.addView(patientHeader);

        EditText edtPatientName = createInput(ctx, d, "Họ và tên bệnh nhân *");
        EditText edtPatientPhone = createInput(ctx, d, "Số điện thoại liên hệ *");
        EditText edtPatientAgeGender = createInput(ctx, d, "Tuổi & Giới tính (VD: 25 tuổi - Nam)");
        EditText edtSymptom = createInput(ctx, d, "Triệu chứng bệnh / Lý do khám *");

        boxPatient.addView(edtPatientName);
        boxPatient.addView(edtPatientPhone);
        boxPatient.addView(edtPatientAgeGender);
        boxPatient.addView(edtSymptom);

        // Logic Import nhanh thông tin người dùng từ Hồ sơ cá nhân
        btnImportProfile.setOnClickListener(v -> {
            SharedPreferences userPrefs = ctx.getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
            SharedPreferences medPrefs = ctx.getSharedPreferences("MedicalProfilePrefs", Context.MODE_PRIVATE);

            String savedName = userPrefs.getString("userName", "Nguyễn Nhật Tân");
            String savedPhone = userPrefs.getString("userPhone", "0909 123 456");
            String height = medPrefs.getString("height", "170");
            String weight = medPrefs.getString("weight", "65");

            edtPatientName.setText(savedName);
            edtPatientPhone.setText(savedPhone);
            edtPatientAgeGender.setText("24 tuổi - Nam (Cao " + height + "cm, Nặng " + weight + "kg)");

            Toast.makeText(ctx, "⚡ Đã điền tự động thông tin từ Hồ sơ cá nhân!", Toast.LENGTH_SHORT).show();
        });

        cardPatient.addView(boxPatient);
        body.addView(cardPatient);

        // CARD 4: NGÀY & KHUNG GIỜ ĐẾN KHÁM
        MaterialCardView cardTime = createCard(ctx, d);
        LinearLayout boxTime = createBox(ctx, d);
        boxTime.addView(createSectionTitle(ctx, "4. Chọn Ngày & Giờ Đến Cơ Sở", primary));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        selectedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime());

        TextView tvDatePick = new TextView(ctx);
        tvDatePick.setText("📅 Ngày khám: " + selectedDate + "   (Bấm để đổi ngày)");
        tvDatePick.setTextColor(Color.parseColor("#212121"));
        tvDatePick.setTextSize(13.5f);
        tvDatePick.setTypeface(null, Typeface.BOLD);
        tvDatePick.setBackgroundColor(Color.parseColor("#F5F5F5"));
        int p12 = (int) (12 * d);
        tvDatePick.setPadding(p12, p12, p12, p12);
        tvDatePick.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(ctx, (view, y, m, day) -> {
                selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", day, m + 1, y);
                tvDatePick.setText("📅 Ngày khám: " + selectedDate + "   (Bấm để đổi ngày)");
            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dp.show();
        });
        boxTime.addView(tvDatePick);

        ChipGroup cgTime = new ChipGroup(ctx);
        cgTime.setSingleSelection(true);
        String[] slots = {"08:00 - 09:00", "09:30 - 10:30", "14:00 - 15:00", "16:00 - 17:00"};
        for (int i = 0; i < slots.length; i++) {
            String slot = slots[i];
            Chip chip = new Chip(ctx);
            chip.setText(slot);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> selectedTime = slot);
            cgTime.addView(chip);
        }
        boxTime.addView(cgTime);
        cardTime.addView(boxTime);
        body.addView(cardTime);

        // NÚT XÁC NHẬN ĐẶT LỊCH KHÁM TẠI PHÒNG KHÁM
        MaterialButton btnSubmit = new MaterialButton(ctx);
        btnSubmit.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (52 * d)));
        btnSubmit.setText("✅ Xác Nhận Đặt Lịch Phòng Khám");
        btnSubmit.setTextSize(15f);
        btnSubmit.setTypeface(null, Typeface.BOLD);
        btnSubmit.setCornerRadius((int) (26 * d));
        btnSubmit.setBackgroundColor(primary);
        btnSubmit.setTextColor(Color.WHITE);

        btnSubmit.setOnClickListener(v -> {
            String pName = edtPatientName.getText().toString().trim();
            String pPhone = edtPatientPhone.getText().toString().trim();
            String symptom = edtSymptom.getText().toString().trim();

            if (pName.isEmpty() || pPhone.isEmpty()) {
                Toast.makeText(ctx, "Vui lòng nhập thông tin người khám hoặc bấm Import từ Hồ sơ!", Toast.LENGTH_SHORT).show();
                return;
            }

            String bookingCode = "PK-" + (1000 + (int) (System.currentTimeMillis() % 8999));
            String clinicName = clinic != null ? clinic.getName() : "Phòng khám MediCare";

            // Ghi nhật ký vào Chuông Thông Báo
            ActivityNotificationManager.logActivity(
                    ctx,
                    "Đặt lịch Phòng khám thành công (#" + bookingCode + ")",
                    clinicName + " • Khoa: " + selectedSpecialty + " • BS: " + selectedDoctor + " (" + selectedTime + " ngày " + selectedDate + ")",
                    "CLINIC"
            );

            String receipt = "Mã phiếu hẹn: #" + bookingCode
                    + "\n🏥 Cơ sở: " + clinicName
                    + "\n🩺 Chuyên khoa: " + selectedSpecialty
                    + "\n👨‍⚕️ Bác sĩ khám: " + selectedDoctor
                    + "\n👤 Bệnh nhân: " + pName + " (" + pPhone + ")"
                    + "\n📅 Thời gian: " + selectedTime + " ngày " + selectedDate
                    + (symptom.isEmpty() ? "" : "\n📝 Triệu chứng: " + symptom);

            new AlertDialog.Builder(ctx)
                    .setTitle("🎉 Đặt Lịch Phòng Khám Thành Công!")
                    .setMessage(receipt)
                    .setCancelable(false)
                    .setNeutralButton("📱 Xem Mã QR Phiếu Khám", (dialog, which) -> {
                        QrCodeHelper.showQrDialog(
                                ctx,
                                "🏥 Mã QR Check-in Phòng Khám",
                                clinicName + "\n" + selectedSpecialty + " • " + selectedTime + " (" + selectedDate + ")",
                                "CLINIC-" + bookingCode,
                                "Xuất trình mã QR này tại quầy lễ tân để nhận số thứ tự ưu tiên"
                        );
                    })
                    .setPositiveButton("Hoàn Tất", (dialog, which) -> getParentFragmentManager().popBackStack())
                    .show();
        });

        body.addView(btnSubmit);
        scroll.addView(body);
        root.addView(scroll);
        return root;
    }

    private MaterialCardView createCard(Context ctx, float d) {
        MaterialCardView card = new MaterialCardView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (14 * d));
        card.setLayoutParams(lp);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(16 * d);
        card.setCardElevation(2 * d);
        return card;
    }

    private LinearLayout createBox(Context ctx, float d) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * d);
        box.setPadding(p, p, p, p);
        return box;
    }

    private TextView createSectionTitle(Context ctx, String text, int color) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(15f);
        tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private EditText createInput(Context ctx, float d, String hint) {
        EditText edt = new EditText(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, (int) (8 * d), 0, 0);
        edt.setLayoutParams(lp);
        edt.setHint(hint);
        edt.setTextColor(Color.parseColor("#212121"));
        edt.setHintTextColor(Color.parseColor("#757575"));
        edt.setTextSize(13.5f);
        edt.setBackgroundColor(Color.parseColor("#F5F5F5"));
        int p = (int) (12 * d);
        edt.setPadding(p, p, p, p);
        return edt;
    }
}