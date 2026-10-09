package com.example.medicare;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicalProfileFragment extends Fragment {

    private EditText etHeight, etWeight;
    private TextView tvBmiValue, tvBmiClassification;
    private Spinner spnBloodType;
    private EditText etSystolic, etDiastolic, etHeartRate;
    private RecyclerView rvDrugAllergies;
    private TextView tvEmptyAllergies;
    private MaterialButton btnAddAllergy, btnSaveProfile;

    private DrugAllergyAdapter allergyAdapter;
    private final List<DrugAllergy> allergyList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Trả về View layout của Hồ sơ y tế
        return inflater.inflate(R.layout.fragment_medical_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupBloodTypeSpinner();
        setupBmiAutoCalculation();
        setupAllergyRecyclerView();
        setupListeners();
    }

    private void initViews(View view) {
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        tvBmiValue = view.findViewById(R.id.tvBmiValue);
        tvBmiClassification = view.findViewById(R.id.tvBmiClassification);

        spnBloodType = view.findViewById(R.id.spnBloodType);
        etSystolic = view.findViewById(R.id.etSystolic);
        etDiastolic = view.findViewById(R.id.etDiastolic);
        etHeartRate = view.findViewById(R.id.etHeartRate);

        rvDrugAllergies = view.findViewById(R.id.rvDrugAllergies);
        tvEmptyAllergies = view.findViewById(R.id.tvEmptyAllergies);
        btnAddAllergy = view.findViewById(R.id.btnAddAllergy);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
    }

    private void setupBloodTypeSpinner() {
        String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Chưa xác định"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, bloodTypes);
        spnBloodType.setAdapter(adapter);
    }

    private void setupBmiAutoCalculation() {
        TextWatcher bmiWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateAndDisplayBmi();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etHeight.addTextChangedListener(bmiWatcher);
        etWeight.addTextChangedListener(bmiWatcher);
    }

    private void calculateAndDisplayBmi() {
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            tvBmiValue.setText(getString(R.string.label_bmi_result, "--"));
            tvBmiClassification.setText(R.string.bmi_not_available);
            tvBmiClassification.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }

        try {
            double heightCm = Double.parseDouble(heightStr);
            double weightKg = Double.parseDouble(weightStr);

            if (heightCm <= 0 || weightKg <= 0) return;

            double heightM = heightCm / 100.0;
            double bmi = weightKg / (heightM * heightM);

            tvBmiValue.setText(getString(R.string.label_bmi_result, String.format(Locale.US, "%.1f", bmi)));

            if (bmi < 18.5) {
                tvBmiClassification.setText(R.string.bmi_underweight);
                tvBmiClassification.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else if (bmi < 23.0) {
                tvBmiClassification.setText(R.string.bmi_normal);
                tvBmiClassification.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if (bmi < 25.0) {
                tvBmiClassification.setText(R.string.bmi_overweight);
                tvBmiClassification.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else {
                tvBmiClassification.setText(R.string.bmi_obese);
                tvBmiClassification.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException ignored) {}
    }

    private void setupAllergyRecyclerView() {
        allergyAdapter = new DrugAllergyAdapter(allergyList, position -> {
            allergyList.remove(position);
            allergyAdapter.notifyItemRemoved(position);
            checkEmptyAllergyState();
        });
        rvDrugAllergies.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDrugAllergies.setAdapter(allergyAdapter);
        checkEmptyAllergyState();
    }

    private void checkEmptyAllergyState() {
        tvEmptyAllergies.setVisibility(allergyList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        btnAddAllergy.setOnClickListener(v -> showAddAllergyDialog());
        btnSaveProfile.setOnClickListener(v -> saveMedicalProfile());
    }

    private void showAddAllergyDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_allergy, null);
        EditText etDrugName = dialogView.findViewById(R.id.dialogEtDrugName);
        EditText etReaction = dialogView.findViewById(R.id.dialogEtReaction);
        Spinner spnSeverity = dialogView.findViewById(R.id.dialogSpnSeverity);

        String[] severities = {"Nhẹ (Nổi mẩn, ngứa)", "Trung bình (Mề đay, sốt nhẹ)", "Nguy hiểm (Khó thở, Sốc phản vệ)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, severities);
        spnSeverity.setAdapter(adapter);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_title_add_allergy)
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = etDrugName.getText().toString().trim();
                    String reaction = etReaction.getText().toString().trim();
                    String severity = spnSeverity.getSelectedItem().toString();

                    if (!name.isEmpty()) {
                        allergyList.add(new DrugAllergy(name, severity, reaction.isEmpty() ? "Không xác định" : reaction));
                        allergyAdapter.notifyItemInserted(allergyList.size() - 1);
                        checkEmptyAllergyState();
                    } else {
                        Toast.makeText(requireContext(), "Vui lòng nhập tên thuốc!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void saveMedicalProfile() {
        SharedPreferences prefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("height", etHeight.getText().toString());
        editor.putString("weight", etWeight.getText().toString());
        editor.putString("blood_type", spnBloodType.getSelectedItem().toString());
        editor.putString("systolic", etSystolic.getText().toString());
        editor.putString("diastolic", etDiastolic.getText().toString());
        editor.putString("heart_rate", etHeartRate.getText().toString());

        StringBuilder allergiesBuilder = new StringBuilder();
        for (DrugAllergy item : allergyList) {
            allergiesBuilder.append(item.getDrugName().toLowerCase()).append(";");
        }
        editor.putString("allergy_keywords", allergiesBuilder.toString());
        editor.apply();

        Toast.makeText(requireContext(), R.string.msg_profile_saved, Toast.LENGTH_SHORT).show();
    }

    public static boolean checkDrugAllergyConflict(SharedPreferences prefs, String inputDrugName) {
        String savedAllergies = prefs.getString("allergy_keywords", "");
        if (savedAllergies.isEmpty() || inputDrugName == null) return false;

        String lowerInput = inputDrugName.toLowerCase().trim();
        String[] allergyArray = savedAllergies.split(";");
        for (String allergy : allergyArray) {
            if (!allergy.isEmpty() && lowerInput.contains(allergy)) {
                return true;
            }
        }
        return false;
    }
}