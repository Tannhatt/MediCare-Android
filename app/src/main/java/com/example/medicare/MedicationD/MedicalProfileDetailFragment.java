package com.example.medicare.MedicationD;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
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
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MedicalProfileDetailFragment extends Fragment {

    private Spinner spnTimeRange, spnGenderUric;
    private LineChart chartBloodSugar, chartBloodPressure, chartLdl, chartAlt, chartEgfr, chartUric;
    private EditText edtBloodSugar, edtHba1c, edtSystolic, edtDiastolic, edtLdl, edtAlt, edtEgfr, edtUric;
    private Slider sliderBloodSugar, sliderHba1c, sliderSystolic, sliderLdl, sliderAlt, sliderEgfr, sliderUric;
    private TextView tvEvalBloodSugar, tvEvalBloodPressure, tvEvalLdl, tvEvalAlt, tvEvalEgfr, tvEvalUric;
    private MaterialButton btnSaveDetail;

    private boolean isProgrammaticChange = false;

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
        configureAllCharts();
        setupSlidersAndTextWatchers();
        loadSavedData();

        btnSaveDetail.setOnClickListener(v -> saveData());
    }

    private void initViews(View view) {
        spnTimeRange = view.findViewById(R.id.spnTimeRange);
        spnGenderUric = view.findViewById(R.id.spnGenderUric);

        chartBloodSugar = view.findViewById(R.id.chartBloodSugar);
        chartBloodPressure = view.findViewById(R.id.chartBloodPressure);
        chartLdl = view.findViewById(R.id.chartLdl);
        chartAlt = view.findViewById(R.id.chartAlt);
        chartEgfr = view.findViewById(R.id.chartEgfr);
        chartUric = view.findViewById(R.id.chartUric);

        edtBloodSugar = view.findViewById(R.id.edtDetailBloodSugar);
        edtHba1c = view.findViewById(R.id.edtDetailHba1c);
        edtSystolic = view.findViewById(R.id.edtDetailSystolic);
        edtDiastolic = view.findViewById(R.id.edtDetailDiastolic);
        edtLdl = view.findViewById(R.id.edtDetailLdl);
        edtAlt = view.findViewById(R.id.edtDetailAlt);
        edtEgfr = view.findViewById(R.id.edtDetailEgfr);
        edtUric = view.findViewById(R.id.edtDetailUric);

        sliderBloodSugar = view.findViewById(R.id.sliderBloodSugar);
        sliderHba1c = view.findViewById(R.id.sliderHba1c);
        sliderSystolic = view.findViewById(R.id.sliderSystolic);
        sliderLdl = view.findViewById(R.id.sliderLdl);
        sliderAlt = view.findViewById(R.id.sliderAlt);
        sliderEgfr = view.findViewById(R.id.sliderEgfr);
        sliderUric = view.findViewById(R.id.sliderUric);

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

        spnTimeRange.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateAllChartsData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        String[] genders = {"Nam (Giới hạn: 420 µmol/L)", "Nữ (Giới hạn: 360 µmol/L)"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, genders);
        spnGenderUric.setAdapter(genderAdapter);

        spnGenderUric.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                evaluateAll();
                updateAllChartsData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void configureChart(LineChart chart) {
        if (chart == null) return;
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.GRAY);

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setTextColor(Color.GRAY);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(Color.LTGRAY);
    }

    private void configureAllCharts() {
        configureChart(chartBloodSugar);
        configureChart(chartBloodPressure);
        configureChart(chartLdl);
        configureChart(chartAlt);
        configureChart(chartEgfr);
        configureChart(chartUric);
    }

    private void setupSlidersAndTextWatchers() {
        // Slider 1: Blood Sugar
        sliderBloodSugar.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtBloodSugar.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtBloodSugar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderBloodSugar.getValueFrom() && val <= sliderBloodSugar.getValueTo()) {
                            sliderBloodSugar.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 2: HbA1c
        sliderHba1c.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtHba1c.setText(String.format(Locale.US, "%.1f", value));
                isProgrammaticChange = false;
                evaluateAll();
            }
        });

        edtHba1c.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderHba1c.getValueFrom() && val <= sliderHba1c.getValueTo()) {
                            sliderHba1c.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 3: Systolic (Blood Pressure)
        sliderSystolic.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtSystolic.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtSystolic.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderSystolic.getValueFrom() && val <= sliderSystolic.getValueTo()) {
                            sliderSystolic.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        edtDiastolic.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                evaluateAll();
                updateAllChartsData();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 4: LDL
        sliderLdl.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtLdl.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtLdl.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderLdl.getValueFrom() && val <= sliderLdl.getValueTo()) {
                            sliderLdl.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 5: ALT
        sliderAlt.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtAlt.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtAlt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderAlt.getValueFrom() && val <= sliderAlt.getValueTo()) {
                            sliderAlt.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 6: eGFR
        sliderEgfr.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtEgfr.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtEgfr.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderEgfr.getValueFrom() && val <= sliderEgfr.getValueTo()) {
                            sliderEgfr.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Slider 7: Uric Acid
        sliderUric.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtUric.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                evaluateAll();
                updateAllChartsData();
            }
        });

        edtUric.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isProgrammaticChange) {
                    try {
                        float val = Float.parseFloat(s.toString());
                        if (val >= sliderUric.getValueFrom() && val <= sliderUric.getValueTo()) {
                            sliderUric.setValue(val);
                        }
                    } catch (NumberFormatException ignored) {}
                    evaluateAll();
                    updateAllChartsData();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private String[] getXAxisLabels() {
        int pos = spnTimeRange.getSelectedItemPosition();
        switch (pos) {
            case 0: // Hàng ngày
                return new String[]{"Sáng", "Trưa", "Chiều", "Tối", "Hôm nay"};
            case 1: // Hàng tuần
                return new String[]{"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
            case 2: // Hàng tháng
                return new String[]{"Tuần 1", "Tuần 2", "Tuần 3", "Tuần 4"};
            case 3: // 1-3 Tháng
                return new String[]{"Tháng 1", "Tháng 2", "Tháng 3"};
            case 4: // 3-6 Tháng
            default:
                return new String[]{"Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6"};
        }
    }

    private void updateSingleChart(LineChart chart, String label, float currentVal, float baseMultiplier, int primaryColor) {
        if (chart == null) return;

        String[] xLabels = getXAxisLabels();
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xLabels));

        List<Entry> entries = new ArrayList<>();
        int count = xLabels.length;

        for (int i = 0; i < count - 1; i++) {
            float factor = (float) (0.9 + Math.sin(i * 1.2) * 0.15);
            entries.add(new Entry(i, Math.max(10, currentVal * factor)));
        }
        entries.add(new Entry(count - 1, currentVal));

        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(primaryColor);
        dataSet.setCircleColor(primaryColor);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setValueTextSize(9f);
        dataSet.setValueTextColor(Color.DKGRAY);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);
        chart.invalidate();
    }

    private void updateBloodPressureChart(float sysVal, float diaVal) {
        if (chartBloodPressure == null) return;

        String[] xLabels = getXAxisLabels();
        chartBloodPressure.getXAxis().setValueFormatter(new IndexAxisValueFormatter(xLabels));

        List<Entry> sysEntries = new ArrayList<>();
        List<Entry> diaEntries = new ArrayList<>();
        int count = xLabels.length;

        for (int i = 0; i < count - 1; i++) {
            float factor = (float) (0.92 + Math.cos(i) * 0.1);
            sysEntries.add(new Entry(i, Math.max(60, sysVal * factor)));
            diaEntries.add(new Entry(i, Math.max(40, diaVal * factor)));
        }
        sysEntries.add(new Entry(count - 1, sysVal));
        diaEntries.add(new Entry(count - 1, diaVal));

        LineDataSet sysSet = new LineDataSet(sysEntries, "Tâm thu (mmHg)");
        sysSet.setColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        sysSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        sysSet.setLineWidth(2f);
        sysSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet diaSet = new LineDataSet(diaEntries, "Tâm trương (mmHg)");
        diaSet.setColor(ContextCompat.getColor(requireContext(), R.color.mdc_primary));
        diaSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.mdc_primary));
        diaSet.setLineWidth(2f);
        diaSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(sysSet, diaSet);
        chartBloodPressure.setData(lineData);
        chartBloodPressure.invalidate();
    }

    private void updateAllChartsData() {
        if (!isAdded()) return;

        int primaryColor = ContextCompat.getColor(requireContext(), R.color.mdc_primary);

        float sugarVal = parseInput(edtBloodSugar, 90f);
        updateSingleChart(chartBloodSugar, "Đường huyết (mg/dL)", sugarVal, 1.0f, primaryColor);

        float sysVal = parseInput(edtSystolic, 120f);
        float diaVal = parseInput(edtDiastolic, 80f);
        updateBloodPressureChart(sysVal, diaVal);

        float ldlVal = parseInput(edtLdl, 95f);
        updateSingleChart(chartLdl, "LDL-Cholesterol (mg/dL)", ldlVal, 1.0f, primaryColor);

        float altVal = parseInput(edtAlt, 28f);
        updateSingleChart(chartAlt, "ALT (U/L)", altVal, 1.0f, primaryColor);

        float egfrVal = parseInput(edtEgfr, 95f);
        updateSingleChart(chartEgfr, "eGFR (mL/min)", egfrVal, 1.0f, primaryColor);

        float uricVal = parseInput(edtUric, 350f);
        updateSingleChart(chartUric, "Acid Uric (µmol/L)", uricVal, 1.0f, primaryColor);
    }

    private float parseInput(EditText edt, float defaultVal) {
        try {
            return Float.parseFloat(edt.getText().toString());
        } catch (Exception e) {
            return defaultVal;
        }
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
        updateAllChartsData();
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