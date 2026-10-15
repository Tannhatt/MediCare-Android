package com.example.medicare.MedicationD;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.medicare.R;
import com.google.android.material.button.MaterialButton;

public class MedicalProfileDetailFragment extends Fragment {

    private Spinner spnTimeRange, spnGenderUric;
    private EditText edtBloodSugar, edtHba1c, edtSystolic, edtDiastolic, edtLdl, edtAlt, edtEgfr, edtUric;
    private TextView tvEvalBloodSugar, tvEvalBloodPressure, tvEvalLdl, tvEvalAlt, tvEvalEgfr, tvEvalUric;
    private MaterialButton btnSaveDetail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_medical_profile_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupSpinners();
        setupTextWatchers();
        loadSavedData();

        btnSaveDetail.setOnClickListener(v -> saveData());
    }

    private void initViews(View view) {
        spnTimeRange = view.findViewById(R.id.spnTimeRange);
        spnGenderUric = view.findViewById(R.id.spnGenderUric);

        edtBloodSugar = view.findViewById(R.id.edtDetailBloodSugar);
        edtHba1c = view.findViewById(R.id.edtDetailHba1c);
        edtSystolic = view.findViewById(R.id.edtDetailSystolic);
        edtDiastolic = view.findViewById(R.id.edtDetailDiastolic);
        edtLdl = view.findViewById(R.id.edtDetailLdl);
        edtAlt = view.findViewById(R.id.edtDetailAlt);
        edtEgfr = view.findViewById(R.id.edtDetailEgfr);
        edtUric = view.findViewById(R.id.edtDetailUric);

        tvEvalBloodSugar = view.findViewById(R.id.tvEvalBloodSugar);
        tvEvalBloodPressure = view.findViewById(R.id.tvEvalBloodPressure);
        tvEvalLdl = view.findViewById(R.id.tvEvalLdl);
        tvEvalAlt = view.findViewById(R.id.tvEvalAlt);
        tvEvalEgfr = view.findViewById(R.id.tvEvalEgfr);
        tvEvalUric = view.findViewById(R.id.tvEvalUric);

        btnSaveDetail = view.findViewById(R.id.btnSaveDetail);
    }

    private void setupSpinners() {
        String[] ranges = {"Hàng ngày", "Hàng tuần", "Hàng tháng", "1-3 Tháng", "3-6 Tháng"};
        ArrayAdapter<String> rangeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, ranges);
        spnTimeRange.setAdapter(rangeAdapter);

        String[] genders = {"Nam (Giới hạn: 420 µmol/L)", "Nữ (Giới hạn: 360 µmol/L)"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, genders);
        spnGenderUric.setAdapter(genderAdapter);
    }

    private void setupTextWatchers() {
        TextWatcher genericWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { evaluateAll(); }
            @Override public void afterTextChanged(Editable s) {}
        };

        edtBloodSugar.addTextChangedListener(genericWatcher);
        edtHba1c.addTextChangedListener(genericWatcher);
        edtSystolic.addTextChangedListener(genericWatcher);
        edtDiastolic.addTextChangedListener(genericWatcher);
        edtLdl.addTextChangedListener(genericWatcher);
        edtAlt.addTextChangedListener(genericWatcher);
        edtEgfr.addTextChangedListener(genericWatcher);
        edtUric.addTextChangedListener(genericWatcher);
    }

    private void evaluateAll() {
        if (!isAdded()) return;

        // 1. Đường huyết
        try {
            double sugar = Double.parseDouble(edtBloodSugar.getText().toString());
            if (sugar < 100) {
                tvEvalBloodSugar.setText("Trạng thái: An toàn (70 - 99 mg/dL)");
                tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if (sugar <= 125) {
                tvEvalBloodSugar.setText("Trạng thái: Nguy cơ - Tiền tiểu đường (100 - 125 mg/dL)");
                tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else {
                tvEvalBloodSugar.setText("Trạng thái: Nguy hiểm - Tiểu đường (≥ 126 mg/dL)");
                tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException e) {
            tvEvalBloodSugar.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }

        // 2. Huyết áp
        try {
            int sys = Integer.parseInt(edtSystolic.getText().toString());
            int dia = Integer.parseInt(edtDiastolic.getText().toString());
            if (sys < 120 && dia < 80) {
                tvEvalBloodPressure.setText("Trạng thái: Tối ưu (< 120/80 mmHg)");
                tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if ((sys >= 130 && sys <= 139) || (dia >= 80 && dia <= 89)) {
                tvEvalBloodPressure.setText("Trạng thái: Cao độ 1 (130-139 / 80-89 mmHg)");
                tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else if (sys >= 140 || dia >= 90) {
                tvEvalBloodPressure.setText("Trạng thái: Cao nguy hiểm (≥ 140/90 mmHg)");
                tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            } else {
                tvEvalBloodPressure.setText("Trạng thái: Bình thường");
                tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            }
        } catch (NumberFormatException e) {
            tvEvalBloodPressure.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }

        // 3. Mỡ máu (LDL)
        try {
            double ldl = Double.parseDouble(edtLdl.getText().toString());
            if (ldl < 100) {
                tvEvalLdl.setText("Trạng thái: Lý tưởng (< 100 mg/dL)");
                tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if (ldl <= 129) {
                tvEvalLdl.setText("Trạng thái: Giới hạn nguy cơ (100 - 129 mg/dL)");
                tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else {
                tvEvalLdl.setText("Trạng thái: Cao - Cần điều chỉnh (≥ 130 mg/dL)");
                tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException e) {
            tvEvalLdl.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }

        // 4. Men gan (ALT)
        try {
            double alt = Double.parseDouble(edtAlt.getText().toString());
            if (alt <= 40) {
                tvEvalAlt.setText("Trạng thái: Bình thường (≤ 40 U/L)");
                tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else {
                tvEvalAlt.setText("Trạng thái: Nguy hiểm - Men gan cao (> 40 U/L)");
                tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException e) {
            tvEvalAlt.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }

        // 5. Thận (eGFR)
        try {
            double egfr = Double.parseDouble(edtEgfr.getText().toString());
            if (egfr >= 90) {
                tvEvalEgfr.setText("Trạng thái: Thận lọc tốt (≥ 90 mL/min/1.73m²)");
                tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if (egfr >= 60) {
                tvEvalEgfr.setText("Trạng thái: Suy giảm nhẹ (60 - 89 mL/min/1.73m²)");
                tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else {
                tvEvalEgfr.setText("Trạng thái: Báo động - Suy thận (< 60 mL/min/1.73m²)");
                tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException e) {
            tvEvalEgfr.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }

        // 6. Gút (Acid Uric)
        try {
            double uric = Double.parseDouble(edtUric.getText().toString());
            boolean isMale = spnGenderUric.getSelectedItemPosition() == 0;
            double limit = isMale ? 420.0 : 360.0;

            if (uric < limit) {
                tvEvalUric.setText("Trạng thái: An toàn (" + uric + " < " + limit + " µmol/L)");
                tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else {
                tvEvalUric.setText("Trạng thái: Nguy cơ cao - Cảnh báo cơn Gút (≥ " + limit + " µmol/L)");
                tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException e) {
            tvEvalUric.setText("Trạng thái: Chưa đủ dữ liệu");
            tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
        }
    }

    private void loadSavedData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);

        edtBloodSugar.setText(prefs.getString("blood_sugar", "90"));
        edtHba1c.setText(prefs.getString("hba1c", "5.4"));
        edtSystolic.setText(prefs.getString("systolic", "120"));
        edtDiastolic.setText(prefs.getString("diastolic", "80"));
        edtLdl.setText(prefs.getString("ldl", "95"));
        edtAlt.setText(prefs.getString("alt", "28"));
        edtEgfr.setText(prefs.getString("egfr", "95"));
        edtUric.setText(prefs.getString("uric_acid", "350"));

        evaluateAll();
    }

    private void saveData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("blood_sugar", edtBloodSugar.getText().toString());
        editor.putString("hba1c", edtHba1c.getText().toString());
        editor.putString("systolic", edtSystolic.getText().toString());
        editor.putString("diastolic", edtDiastolic.getText().toString());
        editor.putString("ldl", edtLdl.getText().toString());
        editor.putString("alt", edtAlt.getText().toString());
        editor.putString("egfr", edtEgfr.getText().toString());
        editor.putString("uric_acid", edtUric.getText().toString());
        editor.apply();

        Toast.makeText(requireContext(), R.string.msg_profile_saved, Toast.LENGTH_SHORT).show();
    }
}