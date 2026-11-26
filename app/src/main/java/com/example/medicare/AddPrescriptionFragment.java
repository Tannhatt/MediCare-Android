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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddPrescriptionFragment extends Fragment {

    private final List<String> addedMedLines = new ArrayList<>();
    private final List<String> displayMedPreview = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_prescription, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackAddPrescription);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextInputEditText edtDiagnosis = view.findViewById(R.id.edtNewRxDiagnosis);
        TextInputEditText edtDoctor = view.findViewById(R.id.edtNewRxDoctor);
        TextInputEditText edtHospital = view.findViewById(R.id.edtNewRxHospital);
        TextInputEditText edtDuration = view.findViewById(R.id.edtNewRxDuration);

        TextInputEditText edtMedName = view.findViewById(R.id.edtNewMedName);
        TextInputEditText edtMedDosage = view.findViewById(R.id.edtNewMedDosage);
        TextInputEditText edtMedTiming = view.findViewById(R.id.edtNewMedTiming);
        TextView tvPreview = view.findViewById(R.id.tvAddedMedsPreview);

        TextInputEditText edtNotes = view.findViewById(R.id.edtNewRxNotes);

        MaterialButton btnAppendMed = view.findViewById(R.id.btnAppendMedToList);
        MaterialButton btnSaveRx = view.findViewById(R.id.btnSaveNewPrescription);

        // Nút thêm từng loại thuốc vào danh sách tạm của đơn
        btnAppendMed.setOnClickListener(v -> {
            String medName = edtMedName.getText() != null ? edtMedName.getText().toString().trim() : "";
            String dosage = edtMedDosage.getText() != null ? edtMedDosage.getText().toString().trim() : "1 viên/lần";
            String timing = edtMedTiming.getText() != null ? edtMedTiming.getText().toString().trim() : "Sáng, Tối sau ăn";

            if (medName.isEmpty()) {
                edtMedName.setError("Vui lòng nhập tên thuốc");
                return;
            }

            String timeClock = timing.toLowerCase().contains("tối") && !timing.toLowerCase().contains("sáng") ? "19:30" : "08:00";
            addedMedLines.add(medName + "|" + dosage + " • " + timing + "|" + timeClock + "|Uống theo chỉ dẫn: " + timing);
            displayMedPreview.add("• " + medName + " — " + dosage + " (" + timing + ")");

            StringBuilder sb = new StringBuilder("Danh sách thuốc đã thêm (" + displayMedPreview.size() + "):\n");
            for (String line : displayMedPreview) {
                sb.append(line).append("\n");
            }
            tvPreview.setText(sb.toString().trim());

            edtMedName.setText("");
            Toast.makeText(getContext(), "✅ Đã thêm " + medName + " vào đơn", Toast.LENGTH_SHORT).show();
        });

        // Nút lưu toàn bộ đơn thuốc mới
        btnSaveRx.setOnClickListener(v -> {
            String diagnosis = edtDiagnosis.getText() != null ? edtDiagnosis.getText().toString().trim() : "";
            if (diagnosis.isEmpty()) {
                edtDiagnosis.setError("Vui lòng nhập chẩn đoán bệnh");
                return;
            }

            String doctor = edtDoctor.getText() != null && !edtDoctor.getText().toString().trim().isEmpty()
                    ? edtDoctor.getText().toString().trim()
                    : "BS. Chuyên Khoa MediCare";
            String hospital = edtHospital.getText() != null && !edtHospital.getText().toString().trim().isEmpty()
                    ? edtHospital.getText().toString().trim()
                    : "Bệnh viện Đa khoa MediCare";
            String duration = edtDuration.getText() != null ? edtDuration.getText().toString().trim() : "14 ngày";
            String notes = edtNotes.getText() != null && !edtNotes.getText().toString().trim().isEmpty()
                    ? edtNotes.getText().toString().trim()
                    : "Uống thuốc đúng giờ theo chỉ dẫn của bác sĩ. Tái khám sau " + duration + ".";

            // Nếu người dùng nhập sẵn tên thuốc ở ô trên nhưng quên bấm nút "+ Thêm", tự động gộp luôn
            String pendingMed = edtMedName.getText() != null ? edtMedName.getText().toString().trim() : "";
            if (!pendingMed.isEmpty()) {
                String d = edtMedDosage.getText() != null ? edtMedDosage.getText().toString().trim() : "1 viên/lần";
                String t = edtMedTiming.getText() != null ? edtMedTiming.getText().toString().trim() : "Sáng, Tối";
                addedMedLines.add(pendingMed + "|" + d + " • " + t + "|08:00|Uống theo chỉ dẫn: " + t);
            }

            if (addedMedLines.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng thêm ít nhất 1 loại thuốc vào đơn!", Toast.LENGTH_SHORT).show();
                return;
            }

            String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            String rxCode = "RX-" + (1000 + (int) (System.currentTimeMillis() % 8999));
            String joinedMeds = android.text.TextUtils.join("\n", addedMedLines);

            Prescription newPrescription = new Prescription(
                    rxCode,
                    diagnosis,
                    today,
                    doctor,
                    joinedMeds,
                    notes,
                    false,
                    ""
            );
            newPrescription.setHospital(hospital);
            newPrescription.setSpecialty("Đa Khoa & Điều Trị");
            newPrescription.setStatus("Đang điều trị");

            PrescriptionFragment.SHARED_PRESCRIPTIONS.add(0, newPrescription);
            Toast.makeText(getContext(), "🎉 Đã lưu đơn thuốc mới #" + rxCode + "!", Toast.LENGTH_LONG).show();
            getParentFragmentManager().popBackStack();

            ActivityNotificationManager.logActivity(
                    requireContext(),
                    "Thêm đơn thuốc mới (#" + rxCode + ")",
                    diagnosis + " • Bác sĩ: " + doctor + " (" + addedMedLines.size() + " loại thuốc)",
                    "PRESCRIPTION"
            );
        });
    }
}