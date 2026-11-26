package com.example.medicare;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.MedicationD.Medication;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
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

        ImageView btnBack = view.findViewById(R.id.btnBackDetail);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvRxCode = view.findViewById(R.id.tvDetailRxCode);
        TextView tvRxStatus = view.findViewById(R.id.tvDetailRxStatus);
        TextView tvDiagnosis = view.findViewById(R.id.tvDetailDiagnosis);
        TextView tvDate = view.findViewById(R.id.tvDetailDate);
        TextView tvDoctorHospital = view.findViewById(R.id.tvDetailDoctorAndHospital);
        TextView tvDoctorSpecTag = view.findViewById(R.id.tvDetailDoctorSpecialtyTag);
        TextView tvMedCount = view.findViewById(R.id.tvDetailMedCount);
        TextView tvDoctorNotes = view.findViewById(R.id.tvDoctorNotes);
        RecyclerView rvMeds = view.findViewById(R.id.rvPrescriptionMeds);
        View layoutViewDoctor = view.findViewById(R.id.layoutViewDoctorProfile);
        MaterialButton btnSyncToSchedule = view.findViewById(R.id.btnSyncToSchedule);
        MaterialButton btnOrderMeds = view.findViewById(R.id.btnOrderPrescriptionMeds);

        if (prescription == null) return;

        String docName = prescription.getDoctorName() != null ? prescription.getDoctorName() : "BS. CKII Lê Hoàng Nam";
        String hospital = prescription.getHospital() != null ? prescription.getHospital() : "Bệnh viện Đại học Y Dược";
        String specialty = prescription.getSpecialty() != null ? prescription.getSpecialty() : "Nội Tổng Quát";

        if (tvRxCode != null) tvRxCode.setText("MÃ ĐƠN: #" + prescription.getId());
        if (tvRxStatus != null) tvRxStatus.setText(prescription.getStatus());
        if (tvDiagnosis != null) tvDiagnosis.setText("Chẩn đoán: " + prescription.getTitle());
        if (tvDate != null) tvDate.setText("Ngày khám: " + prescription.getDate() + " • Liệu trình: 14 ngày");
        if (tvDoctorHospital != null) tvDoctorHospital.setText(docName + " • " + hospital);
        if (tvDoctorSpecTag != null) tvDoctorSpecTag.setText("Chuyên khoa: " + specialty);

        // Chuyển đổi chuỗi medsDetail thành danh sách các mục thuốc chi tiết
        List<ParsedMedItem> parsedMeds = parseMedications(prescription.getMedsDetail());
        if (tvMedCount != null) tvMedCount.setText(parsedMeds.size() + " loại thuốc");

        if (rvMeds != null) {
            rvMeds.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvMeds.setAdapter(new PrescriptionMedDetailAdapter(parsedMeds));
        }

        // Lời dặn + cảnh báo tương tác thuốc (nếu có)
        if (tvDoctorNotes != null) {
            String notes = prescription.getLifestyleAdvice() != null ? prescription.getLifestyleAdvice() : "";
            if (prescription.isAllergyWarning() && prescription.getAllergyNote() != null && !prescription.getAllergyNote().isEmpty()) {
                notes += "\n\n⚠️ " + prescription.getAllergyNote();
            }
            tvDoctorNotes.setText(notes);
        }

        // 1. SỰ KIỆN XEM THÔNG TIN BÁC SĨ -> Mở DoctorDetailBookingFragment với tiêu đề "Thông Tin Bác Sĩ"
        if (layoutViewDoctor != null) {
            layoutViewDoctor.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, DoctorDetailBookingFragment.newInstanceWithTitle(
                                docName,
                                specialty,
                                hospital,
                                "350.000đ",
                                "Thông Tin Bác Sĩ"
                        ))
                        .addToBackStack(null)
                        .commit();
            });
        }

        // 2. SỰ KIỆN NẠP TOÀN BỘ THUỐC TRONG ĐƠN VÀO LỊCH UỐNG THUỐC
        if (btnSyncToSchedule != null) {
            btnSyncToSchedule.setOnClickListener(v -> {
                ActivityNotificationManager.logActivity(
                        requireContext(),
                        "Nạp đơn thuốc vào Lịch uống thuốc",
                        prescription.getTitle() + " (" + parsedMeds.size() + " loại thuốc)",
                        "PRESCRIPTION"
                );
                AppDatabase db = AppDatabase.getInstance(requireContext());
                Executors.newSingleThreadExecutor().execute(() -> {
                    for (ParsedMedItem item : parsedMeds) {
                        db.medicationDao().insert(new Medication(item.name, item.dosage, item.time));
                    }
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> Toast.makeText(
                                getContext(),
                                "⚡ Đã nạp đầy đủ " + parsedMeds.size() + " loại thuốc vào Lịch uống thuốc!",
                                Toast.LENGTH_LONG
                        ).show());
                    }
                });
            });
        }

        // 3. SỰ KIỆN ĐẶT MUA THUỐC TRONG ĐƠN TẠI NHÀ THUỐC TRỰC TUYẾN
        if (btnOrderMeds != null) {
            btnOrderMeds.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new EPharmacyFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private List<ParsedMedItem> parseMedications(String raw) {
        List<ParsedMedItem> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty() || raw.equalsIgnoreCase("None")) {
            result.add(new ParsedMedItem("Vitamin Tổng Hợp Tăng Đề Kháng", "1 viên • Sáng", "08:00", "Uống sau bữa ăn sáng với nhiều nước"));
            return result;
        }

        String[] lines = raw.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            String name = parts.length > 0 ? parts[0].trim() : "Thuốc điều trị";
            String dosage = parts.length > 1 ? parts[1].trim() : "1 viên • Sáng, Tối";
            String time = parts.length > 2 ? parts[2].trim() : "08:00";
            String guide = parts.length > 3 ? parts[3].trim() : "Uống sau ăn theo chỉ dẫn bác sĩ";
            result.add(new ParsedMedItem(name, dosage, time, guide));
        }
        return result;
    }

    private static class ParsedMedItem {
        final String name, dosage, time, guide;

        ParsedMedItem(String name, String dosage, String time, String guide) {
            this.name = name;
            this.dosage = dosage;
            this.time = time;
            this.guide = guide;
        }
    }

    // Adapter hiển thị từng thẻ thuốc chi tiết ngay trong màn hình Chi Tiết Đơn Thuốc
    private static class PrescriptionMedDetailAdapter extends RecyclerView.Adapter<PrescriptionMedDetailAdapter.MedVH> {
        private final List<ParsedMedItem> items;

        PrescriptionMedDetailAdapter(List<ParsedMedItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public MedVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            android.content.Context ctx = parent.getContext();
            float density = ctx.getResources().getDisplayMetrics().density;
            int pad14 = (int) (14 * density);
            int marginBot = (int) (10 * density);

            MaterialCardView card = new MaterialCardView(ctx);
            RecyclerView.LayoutParams cardParams = new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, marginBot);
            card.setLayoutParams(cardParams);
            card.setCardBackgroundColor(Color.WHITE);
            card.setRadius(14 * density);
            card.setCardElevation(2 * density);

            LinearLayout container = new LinearLayout(ctx);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(pad14, pad14, pad14, pad14);

            LinearLayout topRow = new LinearLayout(ctx);
            topRow.setOrientation(LinearLayout.HORIZONTAL);

            TextView tvName = new TextView(ctx);
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tvName.setLayoutParams(nameParams);
            tvName.setTextColor(Color.parseColor("#212121"));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, Typeface.BOLD);

            TextView tvTimeBadge = new TextView(ctx);
            tvTimeBadge.setBackgroundColor(Color.parseColor("#E0F2F1"));
            tvTimeBadge.setTextColor(Color.parseColor("#00695C"));
            tvTimeBadge.setTextSize(11f);
            tvTimeBadge.setTypeface(null, Typeface.BOLD);
            tvTimeBadge.setPadding((int) (8 * density), (int) (3 * density), (int) (8 * density), (int) (3 * density));

            topRow.addView(tvName);
            topRow.addView(tvTimeBadge);

            TextView tvDosage = new TextView(ctx);
            tvDosage.setTextColor(Color.parseColor("#00796B"));
            tvDosage.setTextSize(13f);
            tvDosage.setTypeface(null, Typeface.BOLD);
            tvDosage.setPadding(0, (int) (4 * density), 0, (int) (2 * density));

            TextView tvGuide = new TextView(ctx);
            tvGuide.setTextColor(Color.parseColor("#616161"));
            tvGuide.setTextSize(12.5f);

            container.addView(topRow);
            container.addView(tvDosage);
            container.addView(tvGuide);
            card.addView(container);

            return new MedVH(card, tvName, tvTimeBadge, tvDosage, tvGuide);
        }

        @Override
        public void onBindViewHolder(@NonNull MedVH holder, int position) {
            ParsedMedItem item = items.get(position);
            holder.tvName.setText((position + 1) + ". " + item.name);
            holder.tvTimeBadge.setText("⏰ " + item.time);
            holder.tvDosage.setText("Liều dùng: " + item.dosage);
            holder.tvGuide.setText("Cách dùng: " + item.guide);
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class MedVH extends RecyclerView.ViewHolder {
            final TextView tvName, tvTimeBadge, tvDosage, tvGuide;

            MedVH(@NonNull View itemView, TextView tvName, TextView tvTimeBadge, TextView tvDosage, TextView tvGuide) {
                super(itemView);
                this.tvName = tvName;
                this.tvTimeBadge = tvTimeBadge;
                this.tvDosage = tvDosage;
                this.tvGuide = tvGuide;
            }
        }
    }
}