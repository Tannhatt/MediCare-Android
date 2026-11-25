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
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.Drug.DrugAllergy;
import com.example.medicare.Drug.DrugAllergyAdapter;
import com.example.medicare.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicalProfileOverviewFragment extends Fragment {

    private TextView tvHeartRate, tvHeartRateStatus;
    private TextView tvBloodPressure, tvBloodPressureStatus;
    private EditText etHeight, etWeight;
    private TextView tvBmiValue, tvBmiStatus;

    private TextView tvBloodSugarVal, tvLdlVal, tvAltVal, tvEgfrVal, tvUricVal;

    private RecyclerView rvAllergies;
    private TextView tvEmptyAllergies;
    private MaterialButton btnAddAllergy, btnNavToDetail, btnSave;

    private DrugAllergyAdapter allergyAdapter;
    private final List<DrugAllergy> allergyList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_medical_profile_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupBmiAutoCalculation();
        setupAllergyRecyclerView();
        setupListeners();
        loadMedicalProfileData();

        // Trong onViewCreated của MedicalProfileOverviewFragment.java:
        View btnNavToDetail = view.findViewById(R.id.btnNavToDetail);
        if (btnNavToDetail != null) {
            btnNavToDetail.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new MedicalProfileDetailFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        ImageView btnBack = view.findViewById(R.id.btnBackMedicalProfile);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                    // Trường hợp 1: Mở từ Trang chủ -> Lùi về Trang chủ
                    getParentFragmentManager().popBackStack();
                } else if (getActivity() != null) {
                    // Trường hợp 2: Mở từ thanh BottomNavigation -> Chuyển về tab Trang chủ
                    com.google.android.material.bottomnavigation.BottomNavigationView bottomNav =
                            getActivity().findViewById(R.id.bottom_navigation); // Đổi đúng ID BottomNav của bạn nếu khác
                    if (bottomNav != null) {
                        bottomNav.setSelectedItemId(R.id.nav_home); // Đổi đúng ID menu Trang chủ của bạn nếu khác
                    } else {
                        getActivity().getOnBackPressedDispatcher().onBackPressed();
                    }
                }
            });
        }
    }

    private void initViews(View view) {
        tvHeartRate = view.findViewById(R.id.tvOverviewHeartRate);
        tvHeartRateStatus = view.findViewById(R.id.tvOverviewHeartRateStatus);
        tvBloodPressure = view.findViewById(R.id.tvOverviewBloodPressure);
        tvBloodPressureStatus = view.findViewById(R.id.tvOverviewBloodPressureStatus);

        etHeight = view.findViewById(R.id.edtOverviewHeight);
        etWeight = view.findViewById(R.id.edtOverviewWeight);
        tvBmiValue = view.findViewById(R.id.tvOverviewBmiValue);
        tvBmiStatus = view.findViewById(R.id.tvOverviewBmiStatus);

        tvBloodSugarVal = view.findViewById(R.id.tvOverviewBloodSugarVal);
        tvLdlVal = view.findViewById(R.id.tvOverviewLdlVal);
        tvAltVal = view.findViewById(R.id.tvOverviewAltVal);
        tvEgfrVal = view.findViewById(R.id.tvOverviewEgfrVal);
        tvUricVal = view.findViewById(R.id.tvOverviewUricVal);

        rvAllergies = view.findViewById(R.id.rvOverviewAllergies);
        tvEmptyAllergies = view.findViewById(R.id.tvOverviewEmptyAllergies);
        btnAddAllergy = view.findViewById(R.id.btnOverviewAddAllergy);
        btnNavToDetail = view.findViewById(R.id.btnNavToDetail);
        btnSave = view.findViewById(R.id.btnOverviewSave);
    }

    private void setupBmiAutoCalculation() {
        TextWatcher bmiWatcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { calculateAndDisplayBmi(); }
            @Override public void afterTextChanged(Editable s) {}
        };
        etHeight.addTextChangedListener(bmiWatcher);
        etWeight.addTextChangedListener(bmiWatcher);
    }

    private void calculateAndDisplayBmi() {
        String heightStr = etHeight.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            tvBmiValue.setText(getString(R.string.label_bmi_result, "--"));
            tvBmiStatus.setText(R.string.bmi_not_available);
            tvBmiStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }

        try {
            double heightCm = Double.parseDouble(heightStr.replace(",", "."));
            double weightKg = Double.parseDouble(weightStr.replace(",", "."));

            if (heightCm <= 0 || weightKg <= 0) return;

            double heightM = heightCm / 100.0;
            double bmi = weightKg / (heightM * heightM);

            tvBmiValue.setText(getString(R.string.label_bmi_result, String.format(Locale.US, "%.1f", bmi)));

            if (bmi < 18.5) {
                tvBmiStatus.setText(R.string.bmi_underweight);
                tvBmiStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else if (bmi < 23.0) {
                tvBmiStatus.setText(R.string.bmi_normal);
                tvBmiStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
            } else if (bmi < 25.0) {
                tvBmiStatus.setText(R.string.bmi_overweight);
                tvBmiStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
            } else {
                tvBmiStatus.setText(R.string.bmi_obese);
                tvBmiStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
            }
        } catch (NumberFormatException ignored) {}
    }

    private void setupAllergyRecyclerView() {
        allergyAdapter = new DrugAllergyAdapter(allergyList, position -> {
            if (position >= 0 && position < allergyList.size()) {
                allergyList.remove(position);
                allergyAdapter.notifyItemRemoved(position);
                checkEmptyAllergyState();
                saveMedicalProfileData();
            }
        });
        rvAllergies.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvAllergies.setAdapter(allergyAdapter);
        checkEmptyAllergyState();
    }

    private void checkEmptyAllergyState() {
        tvEmptyAllergies.setVisibility(allergyList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupListeners() {
        btnAddAllergy.setOnClickListener(v -> showAddAllergyDialog());
        btnSave.setOnClickListener(v -> saveMedicalProfileData());

        btnNavToDetail.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new MedicalProfileDetailFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });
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
                        saveMedicalProfileData();
                    } else {
                        Toast.makeText(requireContext(), "Vui lòng nhập tên thuốc!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void loadMedicalProfileData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);

        etHeight.setText(prefs.getString("height", "170"));
        etWeight.setText(prefs.getString("weight", "65"));

        String systolic = prefs.getString("systolic", "120");
        String diastolic = prefs.getString("diastolic", "80");
        tvBloodPressure.setText(String.format("%s/%s mmHg", systolic, diastolic));

        String heartRate = prefs.getString("heart_rate", "75");
        tvHeartRate.setText(String.format("%s bpm", heartRate));

        String bloodSugar = prefs.getString("blood_sugar", "90");
        tvBloodSugarVal.setText(String.format("%s mg/dL", bloodSugar));

        String ldl = prefs.getString("ldl", "95");
        tvLdlVal.setText(String.format("%s mg/dL", ldl));

        String alt = prefs.getString("alt", "28");
        tvAltVal.setText(String.format("%s U/L", alt));

        String egfr = prefs.getString("egfr", "95");
        tvEgfrVal.setText(String.format("%s mL/min", egfr));

        String uric = prefs.getString("uric_acid", "350");
        tvUricVal.setText(String.format("%s µmol/L", uric));

        // Tải dị ứng thuốc
        String savedAllergies = prefs.getString("allergy_keywords", "");
        allergyList.clear();
        if (!savedAllergies.isEmpty()) {
            String[] array = savedAllergies.split(";");
            for (String item : array) {
                if (!item.trim().isEmpty()) {
                    allergyList.add(new DrugAllergy(item.toUpperCase(), "Đã lưu", "Cảnh báo phản ứng dị ứng"));
                }
            }
        }
        if (allergyAdapter != null) {
            allergyAdapter.notifyDataSetChanged();
        }
        checkEmptyAllergyState();
        calculateAndDisplayBmi();
    }

    private void saveMedicalProfileData() {
        SharedPreferences prefs = requireContext().getSharedPreferences("MediCare_HealthProfile", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString("height", etHeight.getText().toString());
        editor.putString("weight", etWeight.getText().toString());

        StringBuilder allergiesBuilder = new StringBuilder();
        for (DrugAllergy item : allergyList) {
            allergiesBuilder.append(item.getDrugName().toLowerCase()).append(";");
        }
        editor.putString("allergy_keywords", allergiesBuilder.toString());
        editor.apply();

        Toast.makeText(requireContext(), R.string.msg_profile_saved, Toast.LENGTH_SHORT).show();
    }
}