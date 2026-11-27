package com.example.medicare.MedicationD;

import android.app.DatePickerDialog;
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
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.medicare.AppDatabase;
import com.example.medicare.HealthMetricDao;
import com.example.medicare.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MedicalProfileDetailFragment extends Fragment {

    private static final String PREFS_NAME = "MediCare_HealthProfile";

    private static final String METRIC_BLOOD_SUGAR = "blood_sugar";
    private static final String METRIC_HBA1C = "hba1c";
    private static final String METRIC_BLOOD_PRESSURE = "blood_pressure";
    private static final String METRIC_HEART_RATE = "heart_rate";
    private static final String METRIC_LDL = "ldl";
    private static final String METRIC_ALT = "alt";
    private static final String METRIC_EGFR = "egfr";
    private static final String METRIC_URIC = "uric_acid";

    private static final String RANGE_DAILY = "DAILY";
    private static final String RANGE_HBA1C_PERIODIC = "PERIODIC_3M";
    private static final String DATE_KEY_HBA1C = "PERIODIC";

    private static final String[] DAILY_SLOTS = {"Sáng", "Trưa", "Chiều", "Tối"};
    private static final String[] WEEKLY_LABELS = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
    private static final String[] MONTHLY_LABELS = {"Tuần 1", "Tuần 2", "Tuần 3", "Tuần 4"};
    private static final String[] HBA1C_LABELS = {
            "Quý 1 (T1-T3)", "Quý 2 (T4-T6)", "Quý 3 (T7-T9)", "Quý 4 (T10-T12)"
    };

    private LinearLayout layoutTimeFilterHeader, layoutTimeFilterBody, layoutDailySlotRow, layoutAggregatedBanner;
    private TextView tvFilterCollapsedSummary, tvAggregatedInfo;
    private MaterialButton btnToggleTimeFilter, btnPrevPeriod, btnPickDate, btnNextPeriod, btnSwitchToDaily;

    private Spinner spnTimeRange, spnTimeSlot, spnHba1cPeriod, spnGenderUric;
    private LineChart chartBloodSugar, chartHba1c, chartBloodPressure, chartHeartRate, chartLdl, chartAlt, chartEgfr, chartUric;
    private TextView tvSummaryBloodSugar, tvSummaryBloodPressure, tvSummaryHeartRate, tvSummaryLdl, tvSummaryAlt, tvSummaryEgfr, tvSummaryUric;

    private LinearLayout layoutInputBloodSugar, layoutInputBloodPressure, layoutInputHeartRate, layoutInputLdl, layoutInputAlt, layoutInputEgfr, layoutInputUric;
    private EditText edtBloodSugar, edtHba1c, edtSystolic, edtDiastolic, edtHeartRate, edtLdl, edtAlt, edtEgfr, edtUric;
    private Slider sliderBloodSugar, sliderHba1c, sliderSystolic, sliderHeartRate, sliderLdl, sliderAlt, sliderEgfr, sliderUric;
    private TextView tvEvalBloodSugar, tvEvalHba1c, tvEvalBloodPressure, tvEvalHeartRate, tvEvalLdl, tvEvalAlt, tvEvalEgfr, tvEvalUric;

    private MaterialButton btnSaveBloodSugar, btnDeleteBloodSugar;
    private MaterialButton btnSaveHba1c, btnDeleteHba1c;
    private MaterialButton btnSaveBloodPressure, btnDeleteBloodPressure;
    private MaterialButton btnSaveHeartRate, btnDeleteHeartRate;
    private MaterialButton btnSaveLdl, btnDeleteLdl;
    private MaterialButton btnSaveAlt, btnDeleteAlt;
    private MaterialButton btnSaveEgfr, btnDeleteEgfr;
    private MaterialButton btnSaveUric, btnDeleteUric;
    private MaterialButton btnSaveDetail;

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private HealthMetricDao healthMetricDao;

    private final Map<String, Map<Integer, HealthMetricRecord>> dailySlotRecords = new HashMap<>();
    private final List<HealthMetricRecord> periodDailyRecords = new ArrayList<>();
    private final Map<Integer, HealthMetricRecord> hba1cRecords = new HashMap<>();

    private final Calendar selectedDate = Calendar.getInstance();
    private final SimpleDateFormat keyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
    private final SimpleDateFormat shortDateFormat = new SimpleDateFormat("dd/MM", Locale.US);

    private int currentRangePos = 0;
    private int currentSlotIndex = 0;
    private int currentHba1cPeriodIndex = 0;
    private boolean isFilterExpanded = true;
    private boolean isProgrammaticChange = false;

    private boolean dirtyBloodSugar = false;
    private boolean dirtyHba1c = false;
    private boolean dirtyBloodPressure = false;
    private boolean dirtyHeartRate = false;
    private boolean dirtyLdl = false;
    private boolean dirtyAlt = false;
    private boolean dirtyEgfr = false;
    private boolean dirtyUric = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_medical_profile_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        healthMetricDao = AppDatabase.getInstance(requireContext()).healthMetricDao();
        normalizeToMidnight(selectedDate);

        initDailyMaps();
        initViews(view);
        configureAllCharts();
        setupPinnedFilterControls();
        setupSlidersAndTextWatchers();
        setupSpinners();
        setupActionButtons();

        updateTimeFilterHeaderAndControls();
        loadAllFromDatabase();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dbExecutor.shutdown();
    }

    private void initDailyMaps() {
        dailySlotRecords.put(METRIC_BLOOD_SUGAR, new HashMap<>());
        dailySlotRecords.put(METRIC_BLOOD_PRESSURE, new HashMap<>());
        dailySlotRecords.put(METRIC_HEART_RATE, new HashMap<>());
        dailySlotRecords.put(METRIC_LDL, new HashMap<>());
        dailySlotRecords.put(METRIC_ALT, new HashMap<>());
        dailySlotRecords.put(METRIC_EGFR, new HashMap<>());
        dailySlotRecords.put(METRIC_URIC, new HashMap<>());
    }

    private void initViews(View view) {
        layoutTimeFilterHeader = view.findViewById(R.id.layoutTimeFilterHeader);
        layoutTimeFilterBody = view.findViewById(R.id.layoutTimeFilterBody);
        layoutDailySlotRow = view.findViewById(R.id.layoutDailySlotRow);
        layoutAggregatedBanner = view.findViewById(R.id.layoutAggregatedBanner);
        tvFilterCollapsedSummary = view.findViewById(R.id.tvFilterCollapsedSummary);
        tvAggregatedInfo = view.findViewById(R.id.tvAggregatedInfo);
        btnToggleTimeFilter = view.findViewById(R.id.btnToggleTimeFilter);
        btnPrevPeriod = view.findViewById(R.id.btnPrevPeriod);
        btnPickDate = view.findViewById(R.id.btnPickDate);
        btnNextPeriod = view.findViewById(R.id.btnNextPeriod);
        btnSwitchToDaily = view.findViewById(R.id.btnSwitchToDaily);

        spnTimeRange = view.findViewById(R.id.spnTimeRange);
        spnTimeSlot = view.findViewById(R.id.spnTimeSlot);
        spnHba1cPeriod = view.findViewById(R.id.spnHba1cPeriod);
        spnGenderUric = view.findViewById(R.id.spnGenderUric);

        chartBloodSugar = view.findViewById(R.id.chartBloodSugar);
        chartHba1c = view.findViewById(R.id.chartHba1c);
        chartBloodPressure = view.findViewById(R.id.chartBloodPressure);
        chartHeartRate = view.findViewById(R.id.chartHeartRate);
        chartLdl = view.findViewById(R.id.chartLdl);
        chartAlt = view.findViewById(R.id.chartAlt);
        chartEgfr = view.findViewById(R.id.chartEgfr);
        chartUric = view.findViewById(R.id.chartUric);

        tvSummaryBloodSugar = view.findViewById(R.id.tvSummaryBloodSugar);
        tvSummaryBloodPressure = view.findViewById(R.id.tvSummaryBloodPressure);
        tvSummaryHeartRate = view.findViewById(R.id.tvSummaryHeartRate);
        tvSummaryLdl = view.findViewById(R.id.tvSummaryLdl);
        tvSummaryAlt = view.findViewById(R.id.tvSummaryAlt);
        tvSummaryEgfr = view.findViewById(R.id.tvSummaryEgfr);
        tvSummaryUric = view.findViewById(R.id.tvSummaryUric);

        layoutInputBloodSugar = view.findViewById(R.id.layoutInputBloodSugar);
        layoutInputBloodPressure = view.findViewById(R.id.layoutInputBloodPressure);
        layoutInputHeartRate = view.findViewById(R.id.layoutInputHeartRate);
        layoutInputLdl = view.findViewById(R.id.layoutInputLdl);
        layoutInputAlt = view.findViewById(R.id.layoutInputAlt);
        layoutInputEgfr = view.findViewById(R.id.layoutInputEgfr);
        layoutInputUric = view.findViewById(R.id.layoutInputUric);

        edtBloodSugar = view.findViewById(R.id.edtDetailBloodSugar);
        edtHba1c = view.findViewById(R.id.edtDetailHba1c);
        edtSystolic = view.findViewById(R.id.edtDetailSystolic);
        edtDiastolic = view.findViewById(R.id.edtDetailDiastolic);
        edtHeartRate = view.findViewById(R.id.edtDetailHeartRate);
        edtLdl = view.findViewById(R.id.edtDetailLdl);
        edtAlt = view.findViewById(R.id.edtDetailAlt);
        edtEgfr = view.findViewById(R.id.edtDetailEgfr);
        edtUric = view.findViewById(R.id.edtDetailUric);

        sliderBloodSugar = view.findViewById(R.id.sliderBloodSugar);
        sliderHba1c = view.findViewById(R.id.sliderHba1c);
        sliderSystolic = view.findViewById(R.id.sliderSystolic);
        sliderHeartRate = view.findViewById(R.id.sliderHeartRate);
        sliderLdl = view.findViewById(R.id.sliderLdl);
        sliderAlt = view.findViewById(R.id.sliderAlt);
        sliderEgfr = view.findViewById(R.id.sliderEgfr);
        sliderUric = view.findViewById(R.id.sliderUric);

        tvEvalBloodSugar = view.findViewById(R.id.tvEvalBloodSugar);
        tvEvalHba1c = view.findViewById(R.id.tvEvalHba1c);
        tvEvalBloodPressure = view.findViewById(R.id.tvEvalBloodPressure);
        tvEvalHeartRate = view.findViewById(R.id.tvEvalHeartRate);
        tvEvalLdl = view.findViewById(R.id.tvEvalLdl);
        tvEvalAlt = view.findViewById(R.id.tvEvalAlt);
        tvEvalEgfr = view.findViewById(R.id.tvEvalEgfr);
        tvEvalUric = view.findViewById(R.id.tvEvalUric);

        btnSaveBloodSugar = view.findViewById(R.id.btnSaveBloodSugar);
        btnDeleteBloodSugar = view.findViewById(R.id.btnDeleteBloodSugar);
        btnSaveHba1c = view.findViewById(R.id.btnSaveHba1c);
        btnDeleteHba1c = view.findViewById(R.id.btnDeleteHba1c);
        btnSaveBloodPressure = view.findViewById(R.id.btnSaveBloodPressure);
        btnDeleteBloodPressure = view.findViewById(R.id.btnDeleteBloodPressure);
        btnSaveHeartRate = view.findViewById(R.id.btnSaveHeartRate);
        btnDeleteHeartRate = view.findViewById(R.id.btnDeleteHeartRate);
        btnSaveLdl = view.findViewById(R.id.btnSaveLdl);
        btnDeleteLdl = view.findViewById(R.id.btnDeleteLdl);
        btnSaveAlt = view.findViewById(R.id.btnSaveAlt);
        btnDeleteAlt = view.findViewById(R.id.btnDeleteAlt);
        btnSaveEgfr = view.findViewById(R.id.btnSaveEgfr);
        btnDeleteEgfr = view.findViewById(R.id.btnDeleteEgfr);
        btnSaveUric = view.findViewById(R.id.btnSaveUric);
        btnDeleteUric = view.findViewById(R.id.btnDeleteUric);

        btnSaveDetail = view.findViewById(R.id.btnSaveDetail);
    }

    private void setupPinnedFilterControls() {
        View.OnClickListener toggleListener = v -> {
            isFilterExpanded = !isFilterExpanded;
            layoutTimeFilterBody.setVisibility(isFilterExpanded ? View.VISIBLE : View.GONE);
            btnToggleTimeFilter.setText(isFilterExpanded ? R.string.btn_collapse : R.string.btn_expand);
        };
        layoutTimeFilterHeader.setOnClickListener(toggleListener);
        btnToggleTimeFilter.setOnClickListener(toggleListener);

        btnPrevPeriod.setOnClickListener(v -> shiftSelectedDate(-1));
        btnNextPeriod.setOnClickListener(v -> shiftSelectedDate(1));
        btnPickDate.setOnClickListener(v -> showDatePickerDialog());

        btnSwitchToDaily.setOnClickListener(v -> {
            normalizeToMidnight(selectedDate);
            selectedDate.setTimeInMillis(System.currentTimeMillis());
            normalizeToMidnight(selectedDate);
            currentSlotIndex = getDefaultDailySlot();
            spnTimeSlot.setSelection(currentSlotIndex, false);
            spnTimeRange.setSelection(0);
        });
    }

    private void shiftSelectedDate(int direction) {
        switch (currentRangePos) {
            case 0:
                selectedDate.add(Calendar.DAY_OF_MONTH, direction);
                break;
            case 1:
                selectedDate.add(Calendar.WEEK_OF_YEAR, direction);
                break;
            case 2:
                selectedDate.add(Calendar.MONTH, direction);
                break;
            case 3:
                selectedDate.add(Calendar.MONTH, direction * 3);
                break;
            case 4:
            default:
                selectedDate.add(Calendar.MONTH, direction * 6);
                break;
        }
        updateTimeFilterHeaderAndControls();
        loadRangeRecordsFromDatabase();
    }

    private void showDatePickerDialog() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (dp, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    normalizeToMidnight(selectedDate);
                    updateTimeFilterHeaderAndControls();
                    loadRangeRecordsFromDatabase();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void setupSpinners() {
        String[] ranges = {"Hàng ngày", "Hàng tuần", "Hàng tháng", "1-3 Tháng", "3-6 Tháng"};
        ArrayAdapter<String> rangeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, ranges);
        spnTimeRange.setAdapter(rangeAdapter);

        currentSlotIndex = getDefaultDailySlot();
        ArrayAdapter<String> slotAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, DAILY_SLOTS);
        spnTimeSlot.setAdapter(slotAdapter);
        spnTimeSlot.setSelection(currentSlotIndex, false);

        spnTimeRange.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentRangePos) {
                    currentRangePos = position;
                    updateTimeFilterHeaderAndControls();
                    loadRangeRecordsFromDatabase();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spnTimeSlot.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentSlotIndex) {
                    currentSlotIndex = position;
                    updateTimeFilterHeaderAndControls();
                    if (currentRangePos == 0) {
                        populateDailyInputsForCurrentSlot();
                        evaluateDailyMetrics();
                        renderAllActiveRangeCharts();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        ArrayAdapter<String> hba1cPeriodAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, HBA1C_LABELS);
        spnHba1cPeriod.setAdapter(hba1cPeriodAdapter);
        currentHba1cPeriodIndex = Math.min(3, Math.max(0, Calendar.getInstance().get(Calendar.MONTH) / 3));
        spnHba1cPeriod.setSelection(currentHba1cPeriodIndex, false);
        spnHba1cPeriod.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentHba1cPeriodIndex) {
                    currentHba1cPeriodIndex = position;
                    populateHba1cInputForCurrentPeriod();
                    evaluateHba1c();
                    renderHba1cChart();
                }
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
                evaluateUric();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateTimeFilterHeaderAndControls() {
        boolean isDaily = (currentRangePos == 0);
        layoutDailySlotRow.setVisibility(isDaily ? View.VISIBLE : View.GONE);
        layoutAggregatedBanner.setVisibility(isDaily ? View.GONE : View.VISIBLE);

        int inputVis = isDaily ? View.VISIBLE : View.GONE;
        layoutInputBloodSugar.setVisibility(inputVis);
        layoutInputBloodPressure.setVisibility(inputVis);
        layoutInputHeartRate.setVisibility(inputVis);
        layoutInputLdl.setVisibility(inputVis);
        layoutInputAlt.setVisibility(inputVis);
        layoutInputEgfr.setVisibility(inputVis);
        layoutInputUric.setVisibility(inputVis);
        btnSaveDetail.setVisibility(inputVis);

        String periodTitle = formatSelectedPeriodLabel();
        btnPickDate.setText(periodTitle);

        switch (currentRangePos) {
            case 0:
                tvFilterCollapsedSummary.setText("Hàng ngày • " + periodTitle + " • " + DAILY_SLOTS[currentSlotIndex]);
                break;
            case 1:
                tvFilterCollapsedSummary.setText("Hàng tuần • " + periodTitle);
                tvAggregatedInfo.setText("Trung bình theo ngày từ nhật ký Hàng ngày");
                break;
            case 2:
                tvFilterCollapsedSummary.setText("Hàng tháng • " + periodTitle);
                tvAggregatedInfo.setText("Trung bình theo tuần từ nhật ký Hàng ngày");
                break;
            case 3:
                tvFilterCollapsedSummary.setText("1-3 Tháng • " + periodTitle);
                tvAggregatedInfo.setText("Trung bình 3 tháng từ nhật ký Hàng ngày");
                break;
            case 4:
            default:
                tvFilterCollapsedSummary.setText("3-6 Tháng • " + periodTitle);
                tvAggregatedInfo.setText("Trung bình 6 tháng từ nhật ký Hàng ngày");
                break;
        }
    }

    private String formatSelectedPeriodLabel() {
        switch (currentRangePos) {
            case 0: {
                String dateStr = displayDateFormat.format(selectedDate.getTime());
                return isToday(selectedDate) ? dateStr + " (Hôm nay)" : dateStr;
            }
            case 1: {
                Calendar start = getWeekStartMonday(selectedDate);
                Calendar end = (Calendar) start.clone();
                end.add(Calendar.DAY_OF_MONTH, 6);
                return shortDateFormat.format(start.getTime()) + " - " + displayDateFormat.format(end.getTime());
            }
            case 2:
                return "Tháng " + (selectedDate.get(Calendar.MONTH) + 1) + "/" + selectedDate.get(Calendar.YEAR);
            case 3: {
                Calendar start = getMonthsBackStart(selectedDate, 2);
                return "Thg " + (start.get(Calendar.MONTH) + 1) + "/" + start.get(Calendar.YEAR)
                        + " - Thg " + (selectedDate.get(Calendar.MONTH) + 1) + "/" + selectedDate.get(Calendar.YEAR);
            }
            case 4:
            default: {
                Calendar start = getMonthsBackStart(selectedDate, 5);
                return "Thg " + (start.get(Calendar.MONTH) + 1) + "/" + start.get(Calendar.YEAR)
                        + " - Thg " + (selectedDate.get(Calendar.MONTH) + 1) + "/" + selectedDate.get(Calendar.YEAR);
            }
        }
    }

    private int getDefaultDailySlot() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour >= 5 && hour < 11) return 0;
        if (hour >= 11 && hour < 14) return 1;
        if (hour >= 14 && hour < 18) return 2;
        return 3;
    }

    private void configureChart(LineChart chart) {
        if (chart == null) return;
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);
        chart.setExtraLeftOffset(18f);
        chart.setExtraRightOffset(18f);
        chart.setNoDataText("Chưa có dữ liệu đo. Nhập chỉ số ở chế độ Hàng ngày.");
        chart.setNoDataTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));

        int axisTextColor = ContextCompat.getColor(requireContext(), R.color.mdc_text_body);
        int gridColor = ContextCompat.getColor(requireContext(), R.color.mdc_divider);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setTextColor(axisTextColor);

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setTextColor(axisTextColor);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(gridColor);
    }

    private void configureAllCharts() {
        configureChart(chartBloodSugar);
        configureChart(chartHba1c);
        configureChart(chartBloodPressure);
        configureChart(chartHeartRate);
        configureChart(chartLdl);
        configureChart(chartAlt);
        configureChart(chartEgfr);
        configureChart(chartUric);
    }

    private void setupSlidersAndTextWatchers() {
        // 1A. Blood Sugar
        sliderBloodSugar.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtBloodSugar.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyBloodSugar = true;
                evaluateBloodSugar();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartBloodSugar, METRIC_BLOOD_SUGAR, "Đường huyết (mg/dL)",
                            "mg/dL", tvSummaryBloodSugar, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtBloodSugar), false);
                }
            }
        });

        edtBloodSugar.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyBloodSugar = true;
                Float val = parsePositiveOrNull(edtBloodSugar);
                if (val != null) setSliderValueSafely(sliderBloodSugar, val);
                evaluateBloodSugar();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartBloodSugar, METRIC_BLOOD_SUGAR, "Đường huyết (mg/dL)",
                            "mg/dL", tvSummaryBloodSugar, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });

        // 1B. HbA1c
        sliderHba1c.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtHba1c.setText(String.format(Locale.US, "%.1f", value));
                isProgrammaticChange = false;
                dirtyHba1c = true;
                evaluateHba1c();
                renderHba1cChart();
            }
        });

        edtHba1c.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyHba1c = true;
                Float val = parsePositiveOrNull(edtHba1c);
                if (val != null) setSliderValueSafely(sliderHba1c, val);
                evaluateHba1c();
                renderHba1cChart();
            }
        });

        // 2. Blood Pressure
        sliderSystolic.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtSystolic.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyBloodPressure = true;
                evaluateBloodPressure();
                if (currentRangePos == 0) renderDailyBloodPressureChart();
            }
        });

        edtSystolic.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyBloodPressure = true;
                Float val = parsePositiveOrNull(edtSystolic);
                if (val != null) setSliderValueSafely(sliderSystolic, val);
                evaluateBloodPressure();
                if (currentRangePos == 0) renderDailyBloodPressureChart();
            }
        });

        edtDiastolic.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyBloodPressure = true;
                evaluateBloodPressure();
                if (currentRangePos == 0) renderDailyBloodPressureChart();
            }
        });

        // 3. Heart Rate
        sliderHeartRate.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtHeartRate.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyHeartRate = true;
                evaluateHeartRate();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartHeartRate, METRIC_HEART_RATE, "Nhịp tim (bpm)",
                            "bpm", tvSummaryHeartRate, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtHeartRate), false);
                }
            }
        });

        edtHeartRate.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyHeartRate = true;
                Float val = parsePositiveOrNull(edtHeartRate);
                if (val != null) setSliderValueSafely(sliderHeartRate, val);
                evaluateHeartRate();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartHeartRate, METRIC_HEART_RATE, "Nhịp tim (bpm)",
                            "bpm", tvSummaryHeartRate, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });

        // 4. LDL
        sliderLdl.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtLdl.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyLdl = true;
                evaluateLdl();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartLdl, METRIC_LDL, "LDL-Cholesterol (mg/dL)",
                            "mg/dL", tvSummaryLdl, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtLdl), false);
                }
            }
        });

        edtLdl.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyLdl = true;
                Float val = parsePositiveOrNull(edtLdl);
                if (val != null) setSliderValueSafely(sliderLdl, val);
                evaluateLdl();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartLdl, METRIC_LDL, "LDL-Cholesterol (mg/dL)",
                            "mg/dL", tvSummaryLdl, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });

        // 5. ALT
        sliderAlt.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtAlt.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyAlt = true;
                evaluateAlt();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartAlt, METRIC_ALT, "ALT (U/L)",
                            "U/L", tvSummaryAlt, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtAlt), false);
                }
            }
        });

        edtAlt.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyAlt = true;
                Float val = parsePositiveOrNull(edtAlt);
                if (val != null) setSliderValueSafely(sliderAlt, val);
                evaluateAlt();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartAlt, METRIC_ALT, "ALT (U/L)",
                            "U/L", tvSummaryAlt, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });

        // 6. eGFR
        sliderEgfr.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtEgfr.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyEgfr = true;
                evaluateEgfr();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartEgfr, METRIC_EGFR, "eGFR (mL/min)",
                            "mL/min", tvSummaryEgfr, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtEgfr), false);
                }
            }
        });

        edtEgfr.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyEgfr = true;
                Float val = parsePositiveOrNull(edtEgfr);
                if (val != null) setSliderValueSafely(sliderEgfr, val);
                evaluateEgfr();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartEgfr, METRIC_EGFR, "eGFR (mL/min)",
                            "mL/min", tvSummaryEgfr, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });

        // 7. Uric Acid
        sliderUric.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                isProgrammaticChange = true;
                edtUric.setText(String.valueOf((int) value));
                isProgrammaticChange = false;
                dirtyUric = true;
                evaluateUric();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartUric, METRIC_URIC, "Acid Uric (µmol/L)",
                            "µmol/L", tvSummaryUric, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            parsePositiveOrNull(edtUric), false);
                }
            }
        });

        edtUric.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (isProgrammaticChange) return;
                dirtyUric = true;
                Float val = parsePositiveOrNull(edtUric);
                if (val != null) setSliderValueSafely(sliderUric, val);
                evaluateUric();
                if (currentRangePos == 0) {
                    renderDailySingleMetricChart(chartUric, METRIC_URIC, "Acid Uric (µmol/L)",
                            "µmol/L", tvSummaryUric, ContextCompat.getColor(requireContext(), R.color.mdc_primary),
                            val, false);
                }
            }
        });
    }

    private void setupActionButtons() {
        btnSaveBloodSugar.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_BLOOD_SUGAR, "Đường huyết", edtBloodSugar, "blood_sugar", true));
        btnDeleteBloodSugar.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_BLOOD_SUGAR, "Đường huyết", edtBloodSugar));

        btnSaveHba1c.setOnClickListener(v -> saveHba1cRecord(true));
        btnDeleteHba1c.setOnClickListener(v -> deleteHba1cPeriod());

        btnSaveBloodPressure.setOnClickListener(v -> saveBloodPressureFromCard(true));
        btnDeleteBloodPressure.setOnClickListener(v -> deleteBloodPressureSlot());

        btnSaveHeartRate.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_HEART_RATE, "Nhịp tim", edtHeartRate, "heart_rate", true));
        btnDeleteHeartRate.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_HEART_RATE, "Nhịp tim", edtHeartRate));

        btnSaveLdl.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_LDL, "LDL-Cholesterol", edtLdl, "ldl", true));
        btnDeleteLdl.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_LDL, "LDL-Cholesterol", edtLdl));

        btnSaveAlt.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_ALT, "Men gan (ALT)", edtAlt, "alt", true));
        btnDeleteAlt.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_ALT, "Men gan (ALT)", edtAlt));

        btnSaveEgfr.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_EGFR, "eGFR", edtEgfr, "egfr", true));
        btnDeleteEgfr.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_EGFR, "eGFR", edtEgfr));

        btnSaveUric.setOnClickListener(v -> saveSingleMetricFromCard(
                METRIC_URIC, "Acid Uric", edtUric, "uric_acid", true));
        btnDeleteUric.setOnClickListener(v -> deleteSingleMetricSlot(
                METRIC_URIC, "Acid Uric", edtUric));

        btnSaveDetail.setOnClickListener(v -> saveAllDirtyMetrics());
    }

    private void loadAllFromDatabase() {
        String[] bounds = getQueryDateBounds();
        int rangeSnapshot = currentRangePos;
        dbExecutor.execute(() -> {
            List<HealthMetricRecord> dailyOrPeriod = rangeSnapshot == 0
                    ? healthMetricDao.getDailyRecordsForDate(bounds[0])
                    : healthMetricDao.getDailyRecordsBetween(bounds[0], bounds[1]);
            List<HealthMetricRecord> hba1cList = healthMetricDao.getRecordsForMetricAndRange(METRIC_HBA1C, RANGE_HBA1C_PERIODIC);

            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                if (rangeSnapshot == 0) {
                    applyDailyRecords(dailyOrPeriod);
                    populateDailyInputsForCurrentSlot();
                    evaluateDailyMetrics();
                } else {
                    periodDailyRecords.clear();
                    periodDailyRecords.addAll(dailyOrPeriod);
                }

                hba1cRecords.clear();
                for (HealthMetricRecord r : hba1cList) {
                    hba1cRecords.put(r.slotIndex, r);
                }
                populateHba1cInputForCurrentPeriod();
                evaluateHba1c();

                renderAllActiveRangeCharts();
                renderHba1cChart();
            });
        });
    }

    private void loadRangeRecordsFromDatabase() {
        String[] bounds = getQueryDateBounds();
        int rangeSnapshot = currentRangePos;
        dbExecutor.execute(() -> {
            List<HealthMetricRecord> records = rangeSnapshot == 0
                    ? healthMetricDao.getDailyRecordsForDate(bounds[0])
                    : healthMetricDao.getDailyRecordsBetween(bounds[0], bounds[1]);

            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                if (rangeSnapshot == 0) {
                    applyDailyRecords(records);
                    populateDailyInputsForCurrentSlot();
                    evaluateDailyMetrics();
                } else {
                    periodDailyRecords.clear();
                    periodDailyRecords.addAll(records);
                }
                renderAllActiveRangeCharts();
            });
        });
    }

    private String[] getQueryDateBounds() {
        switch (currentRangePos) {
            case 0: {
                String key = keyFormat.format(selectedDate.getTime());
                return new String[]{key, key};
            }
            case 1: {
                Calendar start = getWeekStartMonday(selectedDate);
                Calendar end = (Calendar) start.clone();
                end.add(Calendar.DAY_OF_MONTH, 6);
                return new String[]{keyFormat.format(start.getTime()), keyFormat.format(end.getTime())};
            }
            case 2: {
                Calendar start = (Calendar) selectedDate.clone();
                start.set(Calendar.DAY_OF_MONTH, 1);
                Calendar end = (Calendar) selectedDate.clone();
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
                return new String[]{keyFormat.format(start.getTime()), keyFormat.format(end.getTime())};
            }
            case 3: {
                Calendar start = getMonthsBackStart(selectedDate, 2);
                Calendar end = (Calendar) selectedDate.clone();
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
                return new String[]{keyFormat.format(start.getTime()), keyFormat.format(end.getTime())};
            }
            case 4:
            default: {
                Calendar start = getMonthsBackStart(selectedDate, 5);
                Calendar end = (Calendar) selectedDate.clone();
                end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
                return new String[]{keyFormat.format(start.getTime()), keyFormat.format(end.getTime())};
            }
        }
    }

    private void applyDailyRecords(List<HealthMetricRecord> records) {
        for (Map<Integer, HealthMetricRecord> map : dailySlotRecords.values()) {
            map.clear();
        }
        for (HealthMetricRecord record : records) {
            Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(record.metricType);
            if (map != null) {
                map.put(record.slotIndex, record);
            }
        }
    }

    private void populateDailyInputsForCurrentSlot() {
        isProgrammaticChange = true;

        populateSingleInput(METRIC_BLOOD_SUGAR, edtBloodSugar, sliderBloodSugar, btnDeleteBloodSugar);
        populateBloodPressureInput();
        populateSingleInput(METRIC_HEART_RATE, edtHeartRate, sliderHeartRate, btnDeleteHeartRate);
        populateSingleInput(METRIC_LDL, edtLdl, sliderLdl, btnDeleteLdl);
        populateSingleInput(METRIC_ALT, edtAlt, sliderAlt, btnDeleteAlt);
        populateSingleInput(METRIC_EGFR, edtEgfr, sliderEgfr, btnDeleteEgfr);
        populateSingleInput(METRIC_URIC, edtUric, sliderUric, btnDeleteUric);

        dirtyBloodSugar = false;
        dirtyBloodPressure = false;
        dirtyHeartRate = false;
        dirtyLdl = false;
        dirtyAlt = false;
        dirtyEgfr = false;
        dirtyUric = false;

        isProgrammaticChange = false;
    }

    private void populateSingleInput(String metricType, EditText edt, Slider slider, MaterialButton btnDelete) {
        Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(metricType);
        HealthMetricRecord record = map != null ? map.get(currentSlotIndex) : null;
        if (record != null) {
            edt.setText(formatValue(record.value, false));
            setSliderValueSafely(slider, record.value);
            btnDelete.setEnabled(true);
            btnDelete.setAlpha(1f);
        } else {
            edt.setText("");
            btnDelete.setEnabled(false);
            btnDelete.setAlpha(0.4f);
        }
    }

    private void populateBloodPressureInput() {
        Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(METRIC_BLOOD_PRESSURE);
        HealthMetricRecord record = map != null ? map.get(currentSlotIndex) : null;
        if (record != null) {
            edtSystolic.setText(formatValue(record.value, false));
            edtDiastolic.setText(formatValue(record.secondaryValue, false));
            setSliderValueSafely(sliderSystolic, record.value);
            btnDeleteBloodPressure.setEnabled(true);
            btnDeleteBloodPressure.setAlpha(1f);
        } else {
            edtSystolic.setText("");
            edtDiastolic.setText("");
            btnDeleteBloodPressure.setEnabled(false);
            btnDeleteBloodPressure.setAlpha(0.4f);
        }
    }

    private void populateHba1cInputForCurrentPeriod() {
        isProgrammaticChange = true;
        HealthMetricRecord record = hba1cRecords.get(currentHba1cPeriodIndex);
        if (record != null) {
            edtHba1c.setText(formatValue(record.value, true));
            setSliderValueSafely(sliderHba1c, record.value);
            btnDeleteHba1c.setEnabled(true);
            btnDeleteHba1c.setAlpha(1f);
        } else {
            edtHba1c.setText("");
            btnDeleteHba1c.setEnabled(false);
            btnDeleteHba1c.setAlpha(0.4f);
        }
        dirtyHba1c = false;
        isProgrammaticChange = false;
    }

    private void renderAllActiveRangeCharts() {
        if (!isAdded()) return;
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.mdc_primary);

        if (currentRangePos == 0) {
            renderDailySingleMetricChart(chartBloodSugar, METRIC_BLOOD_SUGAR, "Đường huyết (mg/dL)",
                    "mg/dL", tvSummaryBloodSugar, primaryColor, dirtyBloodSugar ? parsePositiveOrNull(edtBloodSugar) : null, false);
            renderDailyBloodPressureChart();
            renderDailySingleMetricChart(chartHeartRate, METRIC_HEART_RATE, "Nhịp tim (bpm)",
                    "bpm", tvSummaryHeartRate, primaryColor, dirtyHeartRate ? parsePositiveOrNull(edtHeartRate) : null, false);
            renderDailySingleMetricChart(chartLdl, METRIC_LDL, "LDL-Cholesterol (mg/dL)",
                    "mg/dL", tvSummaryLdl, primaryColor, dirtyLdl ? parsePositiveOrNull(edtLdl) : null, false);
            renderDailySingleMetricChart(chartAlt, METRIC_ALT, "ALT (U/L)",
                    "U/L", tvSummaryAlt, primaryColor, dirtyAlt ? parsePositiveOrNull(edtAlt) : null, false);
            renderDailySingleMetricChart(chartEgfr, METRIC_EGFR, "eGFR (mL/min)",
                    "mL/min", tvSummaryEgfr, primaryColor, dirtyEgfr ? parsePositiveOrNull(edtEgfr) : null, false);
            renderDailySingleMetricChart(chartUric, METRIC_URIC, "Acid Uric (µmol/L)",
                    "µmol/L", tvSummaryUric, primaryColor, dirtyUric ? parsePositiveOrNull(edtUric) : null, false);
        } else {
            renderAggregatedSingleMetricChart(chartBloodSugar, METRIC_BLOOD_SUGAR, "Đường huyết TB (mg/dL)",
                    "mg/dL", tvSummaryBloodSugar, primaryColor);
            renderAggregatedBloodPressureChart();
            renderAggregatedSingleMetricChart(chartHeartRate, METRIC_HEART_RATE, "Nhịp tim TB (bpm)",
                    "bpm", tvSummaryHeartRate, primaryColor);
            renderAggregatedSingleMetricChart(chartLdl, METRIC_LDL, "LDL TB (mg/dL)",
                    "mg/dL", tvSummaryLdl, primaryColor);
            renderAggregatedSingleMetricChart(chartAlt, METRIC_ALT, "ALT TB (U/L)",
                    "U/L", tvSummaryAlt, primaryColor);
            renderAggregatedSingleMetricChart(chartEgfr, METRIC_EGFR, "eGFR TB (mL/min)",
                    "mL/min", tvSummaryEgfr, primaryColor);
            renderAggregatedSingleMetricChart(chartUric, METRIC_URIC, "Acid Uric TB (µmol/L)",
                    "µmol/L", tvSummaryUric, primaryColor);
        }
    }

    private void renderDailySingleMetricChart(
            LineChart chart,
            String metricType,
            String label,
            String unit,
            TextView tvSummary,
            int color,
            @Nullable Float previewVal,
            boolean decimal
    ) {
        if (chart == null || !isAdded()) return;
        Map<Integer, HealthMetricRecord> savedMap = dailySlotRecords.get(metricType);

        List<Entry> entries = new ArrayList<>();
        float savedSum = 0f;
        int savedCount = 0;

        for (int i = 0; i < DAILY_SLOTS.length; i++) {
            HealthMetricRecord saved = savedMap != null ? savedMap.get(i) : null;
            if (saved != null) {
                savedSum += saved.value;
                savedCount++;
            }
            if (previewVal != null && i == currentSlotIndex) {
                entries.add(new Entry(i, previewVal));
            } else if (saved != null) {
                entries.add(new Entry(i, saved.value));
            }
        }

        String dayTitle = shortDateFormat.format(selectedDate.getTime());
        if (savedCount == 0) {
            tvSummary.setText("Ngày " + dayTitle + ": Chưa lưu mốc nào (0/4 buổi)");
        } else {
            float avg = savedSum / savedCount;
            tvSummary.setText("Ngày " + dayTitle + ": Đã đo " + savedCount + "/4 buổi • TB ngày: "
                    + formatValue(avg, decimal) + " " + unit);
        }

        applyEntriesToChart(chart, DAILY_SLOTS, entries, label, color);
    }

    private void renderDailyBloodPressureChart() {
        if (chartBloodPressure == null || !isAdded()) return;
        Map<Integer, HealthMetricRecord> savedMap = dailySlotRecords.get(METRIC_BLOOD_PRESSURE);

        Float previewSys = dirtyBloodPressure ? parsePositiveOrNull(edtSystolic) : null;
        Float previewDia = dirtyBloodPressure ? parsePositiveOrNull(edtDiastolic) : null;
        boolean hasValidPreview = previewSys != null && previewDia != null;

        List<Entry> sysEntries = new ArrayList<>();
        List<Entry> diaEntries = new ArrayList<>();
        float sysSum = 0f;
        float diaSum = 0f;
        int savedCount = 0;

        for (int i = 0; i < DAILY_SLOTS.length; i++) {
            HealthMetricRecord saved = savedMap != null ? savedMap.get(i) : null;
            if (saved != null) {
                sysSum += saved.value;
                diaSum += saved.secondaryValue;
                savedCount++;
            }
            if (hasValidPreview && i == currentSlotIndex) {
                sysEntries.add(new Entry(i, previewSys));
                diaEntries.add(new Entry(i, previewDia));
            } else if (saved != null) {
                sysEntries.add(new Entry(i, saved.value));
                diaEntries.add(new Entry(i, saved.secondaryValue));
            }
        }

        String dayTitle = shortDateFormat.format(selectedDate.getTime());
        if (savedCount == 0) {
            tvSummaryBloodPressure.setText("Ngày " + dayTitle + ": Chưa lưu mốc nào (0/4 buổi)");
        } else {
            tvSummaryBloodPressure.setText(String.format(Locale.US,
                    "Ngày %s: Đã đo %d/4 buổi • TB ngày: %d/%d mmHg",
                    dayTitle, savedCount, Math.round(sysSum / savedCount), Math.round(diaSum / savedCount)));
        }

        applyBloodPressureEntriesToChart(DAILY_SLOTS, sysEntries, diaEntries);
    }

    private void renderAggregatedSingleMetricChart(
            LineChart chart,
            String metricType,
            String label,
            String unit,
            TextView tvSummary,
            int color
    ) {
        if (chart == null || !isAdded()) return;

        Map<String, float[]> dayStats = computeDailyAveragesByDate(metricType);
        String[] xLabels = getAggregatedLabels();
        int totalWindowDays = getTotalDaysInCurrentWindow();
        int measuredDays = dayStats.size();

        Map<Integer, List<Float>> slotDayAverages = new HashMap<>();
        for (Map.Entry<String, float[]> entry : dayStats.entrySet()) {
            int slotIdx = mapDateKeyToAggregatedSlot(entry.getKey());
            if (slotIdx >= 0 && slotIdx < xLabels.length) {
                List<Float> list = slotDayAverages.get(slotIdx);
                if (list == null) {
                    list = new ArrayList<>();
                    slotDayAverages.put(slotIdx, list);
                }
                list.add(entry.getValue()[0]);
            }
        }

        List<Entry> entries = new ArrayList<>();
        float overallSum = 0f;
        for (int i = 0; i < xLabels.length; i++) {
            List<Float> vals = slotDayAverages.get(i);
            if (vals != null && !vals.isEmpty()) {
                float sum = 0f;
                for (float v : vals) sum += v;
                entries.add(new Entry(i, sum / vals.size()));
            }
        }
        for (float[] avgPair : dayStats.values()) {
            overallSum += avgPair[0];
        }

        String prefix = getAggregatedSummaryPrefix();
        if (measuredDays == 0) {
            tvSummary.setText(prefix + ": Chưa có dữ liệu Hàng ngày (0/" + totalWindowDays + " ngày)");
        } else {
            float overallAvg = overallSum / measuredDays;
            tvSummary.setText(prefix + ": Đã đo " + measuredDays + "/" + totalWindowDays
                    + " ngày • TB: " + formatValue(overallAvg, false) + " " + unit);
        }

        applyEntriesToChart(chart, xLabels, entries, label, color);
    }

    private void renderAggregatedBloodPressureChart() {
        if (chartBloodPressure == null || !isAdded()) return;

        Map<String, float[]> dayStats = computeDailyAveragesByDate(METRIC_BLOOD_PRESSURE);
        String[] xLabels = getAggregatedLabels();
        int totalWindowDays = getTotalDaysInCurrentWindow();
        int measuredDays = dayStats.size();

        Map<Integer, List<float[]>> slotDayAverages = new HashMap<>();
        for (Map.Entry<String, float[]> entry : dayStats.entrySet()) {
            int slotIdx = mapDateKeyToAggregatedSlot(entry.getKey());
            if (slotIdx >= 0 && slotIdx < xLabels.length) {
                List<float[]> list = slotDayAverages.get(slotIdx);
                if (list == null) {
                    list = new ArrayList<>();
                    slotDayAverages.put(slotIdx, list);
                }
                list.add(entry.getValue());
            }
        }

        List<Entry> sysEntries = new ArrayList<>();
        List<Entry> diaEntries = new ArrayList<>();
        for (int i = 0; i < xLabels.length; i++) {
            List<float[]> vals = slotDayAverages.get(i);
            if (vals != null && !vals.isEmpty()) {
                float sSum = 0f;
                float dSum = 0f;
                for (float[] pair : vals) {
                    sSum += pair[0];
                    dSum += pair[1];
                }
                sysEntries.add(new Entry(i, sSum / vals.size()));
                diaEntries.add(new Entry(i, dSum / vals.size()));
            }
        }

        String prefix = getAggregatedSummaryPrefix();
        if (measuredDays == 0) {
            tvSummaryBloodPressure.setText(prefix + ": Chưa có dữ liệu Hàng ngày (0/" + totalWindowDays + " ngày)");
        } else {
            float sSum = 0f;
            float dSum = 0f;
            for (float[] pair : dayStats.values()) {
                sSum += pair[0];
                dSum += pair[1];
            }
            tvSummaryBloodPressure.setText(String.format(Locale.US,
                    "%s: Đã đo %d/%d ngày • TB: %d/%d mmHg",
                    prefix, measuredDays, totalWindowDays,
                    Math.round(sSum / measuredDays), Math.round(dSum / measuredDays)));
        }

        applyBloodPressureEntriesToChart(xLabels, sysEntries, diaEntries);
    }

    private Map<String, float[]> computeDailyAveragesByDate(String metricType) {
        Map<String, float[]> sums = new LinkedHashMap<>();
        Map<String, Integer> counts = new HashMap<>();

        for (HealthMetricRecord record : periodDailyRecords) {
            if (!metricType.equals(record.metricType)) continue;
            float[] acc = sums.get(record.dateKey);
            if (acc == null) {
                sums.put(record.dateKey, new float[]{record.value, record.secondaryValue});
                counts.put(record.dateKey, 1);
            } else {
                acc[0] += record.value;
                acc[1] += record.secondaryValue;
                Integer prev = counts.get(record.dateKey);
                counts.put(record.dateKey, (prev != null ? prev : 0) + 1);
            }
        }

        Map<String, float[]> averages = new LinkedHashMap<>();
        for (Map.Entry<String, float[]> entry : sums.entrySet()) {
            Integer cObj = counts.get(entry.getKey());
            int c = cObj != null && cObj > 0 ? cObj : 1;
            float[] s = entry.getValue();
            averages.put(entry.getKey(), new float[]{s[0] / c, s[1] / c});
        }
        return averages;
    }

    private String[] getAggregatedLabels() {
        switch (currentRangePos) {
            case 1:
                return WEEKLY_LABELS;
            case 2:
                return MONTHLY_LABELS;
            case 3:
                return buildMonthLabels(3);
            case 4:
            default:
                return buildMonthLabels(6);
        }
    }

    private String[] buildMonthLabels(int monthCount) {
        String[] labels = new String[monthCount];
        Calendar c = getMonthsBackStart(selectedDate, monthCount - 1);
        for (int i = 0; i < monthCount; i++) {
            labels[i] = "Thg " + (c.get(Calendar.MONTH) + 1);
            c.add(Calendar.MONTH, 1);
        }
        return labels;
    }

    private int mapDateKeyToAggregatedSlot(String dateKey) {
        try {
            java.util.Date parsed = keyFormat.parse(dateKey);
            if (parsed == null) return -1;
            Calendar c = Calendar.getInstance();
            c.setTime(parsed);
            switch (currentRangePos) {
                case 1: { // T2=0..CN=6
                    int dow = c.get(Calendar.DAY_OF_WEEK);
                    return dow == Calendar.SUNDAY ? 6 : (dow - Calendar.MONDAY);
                }
                case 2: { // Tuần 1..4
                    int dom = c.get(Calendar.DAY_OF_MONTH);
                    return Math.min(3, (dom - 1) / 7);
                }
                case 3:
                    return monthsDiff(getMonthsBackStart(selectedDate, 2), c);
                case 4:
                default:
                    return monthsDiff(getMonthsBackStart(selectedDate, 5), c);
            }
        } catch (Exception e) {
            return -1;
        }
    }

    private int getTotalDaysInCurrentWindow() {
        switch (currentRangePos) {
            case 1:
                return 7;
            case 2:
                return selectedDate.getActualMaximum(Calendar.DAY_OF_MONTH);
            case 3:
                return countDaysInMonthsWindow(3);
            case 4:
            default:
                return countDaysInMonthsWindow(6);
        }
    }

    private int countDaysInMonthsWindow(int monthCount) {
        Calendar c = getMonthsBackStart(selectedDate, monthCount - 1);
        int total = 0;
        for (int i = 0; i < monthCount; i++) {
            total += c.getActualMaximum(Calendar.DAY_OF_MONTH);
            c.add(Calendar.MONTH, 1);
        }
        return total;
    }

    private String getAggregatedSummaryPrefix() {
        switch (currentRangePos) {
            case 1:
                return "Tuần này";
            case 2:
                return "Tháng " + (selectedDate.get(Calendar.MONTH) + 1);
            case 3:
                return "3 tháng qua";
            case 4:
            default:
                return "6 tháng qua";
        }
    }

    private void renderHba1cChart() {
        if (chartHba1c == null || !isAdded()) return;

        Float previewVal = dirtyHba1c ? parsePositiveOrNull(edtHba1c) : null;
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < HBA1C_LABELS.length; i++) {
            if (previewVal != null && i == currentHba1cPeriodIndex) {
                entries.add(new Entry(i, previewVal));
            } else if (hba1cRecords.containsKey(i)) {
                HealthMetricRecord rec = hba1cRecords.get(i);
                if (rec != null) {
                    entries.add(new Entry(i, rec.value));
                }
            }
        }

        int accentColor = ContextCompat.getColor(requireContext(), R.color.mdc_accent);
        applyEntriesToChart(chartHba1c, HBA1C_LABELS, entries, "HbA1c (%)", accentColor);
    }

    private void applyEntriesToChart(LineChart chart, String[] xLabels, List<Entry> entries, String label, int color) {
        XAxis xAxis = chart.getXAxis();
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(Math.max(1, xLabels.length - 1));
        xAxis.setLabelCount(xLabels.length, true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xLabels));

        if (entries.isEmpty()) {
            chart.clear();
            chart.invalidate();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setCircleColor(color);
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleRadius(4.5f);
        dataSet.setCircleHoleRadius(2f);
        dataSet.setMode(LineDataSet.Mode.LINEAR);
        dataSet.setValueTextSize(9f);
        dataSet.setValueTextColor(Color.DKGRAY);

        chart.setData(new LineData(dataSet));
        chart.invalidate();
    }

    private void applyBloodPressureEntriesToChart(String[] xLabels, List<Entry> sysEntries, List<Entry> diaEntries) {
        XAxis xAxis = chartBloodPressure.getXAxis();
        xAxis.setAxisMinimum(0f);
        xAxis.setAxisMaximum(Math.max(1, xLabels.length - 1));
        xAxis.setLabelCount(xLabels.length, true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(xLabels));

        if (sysEntries.isEmpty()) {
            chartBloodPressure.clear();
            chartBloodPressure.invalidate();
            return;
        }

        LineDataSet sysSet = new LineDataSet(sysEntries, "Tâm thu (mmHg)");
        sysSet.setColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        sysSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        sysSet.setLineWidth(2f);
        sysSet.setCircleRadius(4.5f);
        sysSet.setMode(LineDataSet.Mode.LINEAR);

        LineDataSet diaSet = new LineDataSet(diaEntries, "Tâm trương (mmHg)");
        diaSet.setColor(ContextCompat.getColor(requireContext(), R.color.mdc_primary));
        diaSet.setCircleColor(ContextCompat.getColor(requireContext(), R.color.mdc_primary));
        diaSet.setLineWidth(2f);
        diaSet.setCircleRadius(4.5f);
        diaSet.setMode(LineDataSet.Mode.LINEAR);

        chartBloodPressure.setData(new LineData(sysSet, diaSet));
        chartBloodPressure.invalidate();
    }

    private void saveSingleMetricFromCard(String metricType, String displayName, EditText edt, String prefKey, boolean showToast) {
        Float val = parsePositiveOrNull(edt);
        if (val == null) {
            if (showToast) {
                Toast.makeText(requireContext(), "Vui lòng nhập giá trị hợp lệ cho " + displayName, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String dateKey = keyFormat.format(selectedDate.getTime());
        int slotIdx = currentSlotIndex;
        String slotLabel = DAILY_SLOTS[slotIdx];
        long now = System.currentTimeMillis();

        HealthMetricRecord record = new HealthMetricRecord(metricType, RANGE_DAILY, dateKey, slotIdx, slotLabel, val, 0f, now);

        dbExecutor.execute(() -> {
            healthMetricDao.upsert(record);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(metricType);
                if (map != null) {
                    map.put(slotIdx, record);
                }
                clearDirtyFlag(metricType);
                updateDeleteButtonForMetric(metricType, true);
                saveLatestToPrefs(prefKey, formatValue(val, false));
                renderDailyMetricByType(metricType);
                if (showToast) {
                    Toast.makeText(requireContext(), "Đã lưu " + displayName + " (" + slotLabel + " " + shortDateFormat.format(selectedDate.getTime()) + ")", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void saveHba1cRecord(boolean showToast) {
        Float val = parsePositiveOrNull(edtHba1c);
        if (val == null) {
            if (showToast) {
                Toast.makeText(requireContext(), "Vui lòng nhập chỉ số HbA1c hợp lệ", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        int periodIdx = currentHba1cPeriodIndex;
        String periodLabel = HBA1C_LABELS[periodIdx];
        long now = System.currentTimeMillis();

        HealthMetricRecord record = new HealthMetricRecord(METRIC_HBA1C, RANGE_HBA1C_PERIODIC, DATE_KEY_HBA1C, periodIdx, periodLabel, val, 0f, now);

        dbExecutor.execute(() -> {
            healthMetricDao.upsert(record);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                hba1cRecords.put(periodIdx, record);
                dirtyHba1c = false;
                btnDeleteHba1c.setEnabled(true);
                btnDeleteHba1c.setAlpha(1f);
                saveLatestToPrefs("hba1c", formatValue(val, true));
                renderHba1cChart();
                if (showToast) {
                    Toast.makeText(requireContext(), "Đã lưu HbA1c (" + periodLabel + ")", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void saveBloodPressureFromCard(boolean showToast) {
        Float sys = parsePositiveOrNull(edtSystolic);
        Float dia = parsePositiveOrNull(edtDiastolic);
        if (sys == null || dia == null) {
            if (showToast) {
                Toast.makeText(requireContext(), "Vui lòng nhập đủ Tâm thu và Tâm trương", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        String dateKey = keyFormat.format(selectedDate.getTime());
        int slotIdx = currentSlotIndex;
        String slotLabel = DAILY_SLOTS[slotIdx];
        long now = System.currentTimeMillis();

        HealthMetricRecord record = new HealthMetricRecord(METRIC_BLOOD_PRESSURE, RANGE_DAILY, dateKey, slotIdx, slotLabel, sys, dia, now);

        dbExecutor.execute(() -> {
            healthMetricDao.upsert(record);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(METRIC_BLOOD_PRESSURE);
                if (map != null) {
                    map.put(slotIdx, record);
                }
                dirtyBloodPressure = false;
                btnDeleteBloodPressure.setEnabled(true);
                btnDeleteBloodPressure.setAlpha(1f);

                SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit()
                        .putString("systolic", formatValue(sys, false))
                        .putString("diastolic", formatValue(dia, false))
                        .apply();

                renderDailyBloodPressureChart();
                if (showToast) {
                    Toast.makeText(requireContext(), "Đã lưu Huyết áp (" + slotLabel + " " + shortDateFormat.format(selectedDate.getTime()) + ")", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void deleteSingleMetricSlot(String metricType, String displayName, EditText edt) {
        String dateKey = keyFormat.format(selectedDate.getTime());
        int slotIdx = currentSlotIndex;
        String slotLabel = DAILY_SLOTS[slotIdx];

        dbExecutor.execute(() -> {
            healthMetricDao.deleteSlot(metricType, RANGE_DAILY, dateKey, slotIdx);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(metricType);
                if (map != null) {
                    map.remove(slotIdx);
                }
                isProgrammaticChange = true;
                edt.setText("");
                isProgrammaticChange = false;
                clearDirtyFlag(metricType);
                updateDeleteButtonForMetric(metricType, false);
                evaluateMetricByType(metricType);
                renderDailyMetricByType(metricType);
                Toast.makeText(requireContext(), "Đã xóa " + displayName + " (" + slotLabel + ")", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void deleteBloodPressureSlot() {
        String dateKey = keyFormat.format(selectedDate.getTime());
        int slotIdx = currentSlotIndex;
        String slotLabel = DAILY_SLOTS[slotIdx];

        dbExecutor.execute(() -> {
            healthMetricDao.deleteSlot(METRIC_BLOOD_PRESSURE, RANGE_DAILY, dateKey, slotIdx);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                Map<Integer, HealthMetricRecord> map = dailySlotRecords.get(METRIC_BLOOD_PRESSURE);
                if (map != null) {
                    map.remove(slotIdx);
                }
                isProgrammaticChange = true;
                edtSystolic.setText("");
                edtDiastolic.setText("");
                isProgrammaticChange = false;
                dirtyBloodPressure = false;
                btnDeleteBloodPressure.setEnabled(false);
                btnDeleteBloodPressure.setAlpha(0.4f);
                evaluateBloodPressure();
                renderDailyBloodPressureChart();
                Toast.makeText(requireContext(), "Đã xóa Huyết áp (" + slotLabel + ")", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void deleteHba1cPeriod() {
        int periodIdx = currentHba1cPeriodIndex;
        String periodLabel = HBA1C_LABELS[periodIdx];

        dbExecutor.execute(() -> {
            healthMetricDao.deleteSlot(METRIC_HBA1C, RANGE_HBA1C_PERIODIC, DATE_KEY_HBA1C, periodIdx);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) return;
                hba1cRecords.remove(periodIdx);
                isProgrammaticChange = true;
                edtHba1c.setText("");
                isProgrammaticChange = false;
                dirtyHba1c = false;
                btnDeleteHba1c.setEnabled(false);
                btnDeleteHba1c.setAlpha(0.4f);
                evaluateHba1c();
                renderHba1cChart();
                Toast.makeText(requireContext(), "Đã xóa HbA1c " + periodLabel, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void saveAllDirtyMetrics() {
        int savedCount = 0;

        if (dirtyBloodSugar && parsePositiveOrNull(edtBloodSugar) != null) {
            saveSingleMetricFromCard(METRIC_BLOOD_SUGAR, "Đường huyết", edtBloodSugar, "blood_sugar", false);
            savedCount++;
        }
        if (dirtyHba1c && parsePositiveOrNull(edtHba1c) != null) {
            saveHba1cRecord(false);
            savedCount++;
        }
        if (dirtyBloodPressure) {
            if (parsePositiveOrNull(edtSystolic) != null && parsePositiveOrNull(edtDiastolic) != null) {
                saveBloodPressureFromCard(false);
                savedCount++;
            } else {
                Toast.makeText(requireContext(), "Huyết áp cần nhập đủ Tâm thu và Tâm trương", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        if (dirtyHeartRate && parsePositiveOrNull(edtHeartRate) != null) {
            saveSingleMetricFromCard(METRIC_HEART_RATE, "Nhịp tim", edtHeartRate, "heart_rate", false);
            savedCount++;
        }
        if (dirtyLdl && parsePositiveOrNull(edtLdl) != null) {
            saveSingleMetricFromCard(METRIC_LDL, "LDL-Cholesterol", edtLdl, "ldl", false);
            savedCount++;
        }
        if (dirtyAlt && parsePositiveOrNull(edtAlt) != null) {
            saveSingleMetricFromCard(METRIC_ALT, "Men gan (ALT)", edtAlt, "alt", false);
            savedCount++;
        }
        if (dirtyEgfr && parsePositiveOrNull(edtEgfr) != null) {
            saveSingleMetricFromCard(METRIC_EGFR, "eGFR", edtEgfr, "egfr", false);
            savedCount++;
        }
        if (dirtyUric && parsePositiveOrNull(edtUric) != null) {
            saveSingleMetricFromCard(METRIC_URIC, "Acid Uric", edtUric, "uric_acid", false);
            savedCount++;
        }

        if (savedCount > 0) {
            Toast.makeText(requireContext(), R.string.msg_profile_saved, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Chưa có chỉ số mới nào được nhập để lưu.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveLatestToPrefs(String key, String value) {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(key, value).apply();
    }

    private void clearDirtyFlag(String metricType) {
        switch (metricType) {
            case METRIC_BLOOD_SUGAR: dirtyBloodSugar = false; break;
            case METRIC_HEART_RATE: dirtyHeartRate = false; break;
            case METRIC_LDL: dirtyLdl = false; break;
            case METRIC_ALT: dirtyAlt = false; break;
            case METRIC_EGFR: dirtyEgfr = false; break;
            case METRIC_URIC: dirtyUric = false; break;
        }
    }

    private void updateDeleteButtonForMetric(String metricType, boolean enabled) {
        MaterialButton btn = null;
        switch (metricType) {
            case METRIC_BLOOD_SUGAR: btn = btnDeleteBloodSugar; break;
            case METRIC_HEART_RATE: btn = btnDeleteHeartRate; break;
            case METRIC_LDL: btn = btnDeleteLdl; break;
            case METRIC_ALT: btn = btnDeleteAlt; break;
            case METRIC_EGFR: btn = btnDeleteEgfr; break;
            case METRIC_URIC: btn = btnDeleteUric; break;
        }
        if (btn != null) {
            btn.setEnabled(enabled);
            btn.setAlpha(enabled ? 1f : 0.4f);
        }
    }

    private void renderDailyMetricByType(String metricType) {
        int primaryColor = ContextCompat.getColor(requireContext(), R.color.mdc_primary);
        switch (metricType) {
            case METRIC_BLOOD_SUGAR:
                renderDailySingleMetricChart(chartBloodSugar, METRIC_BLOOD_SUGAR, "Đường huyết (mg/dL)",
                        "mg/dL", tvSummaryBloodSugar, primaryColor, null, false);
                break;
            case METRIC_HEART_RATE:
                renderDailySingleMetricChart(chartHeartRate, METRIC_HEART_RATE, "Nhịp tim (bpm)",
                        "bpm", tvSummaryHeartRate, primaryColor, null, false);
                break;
            case METRIC_LDL:
                renderDailySingleMetricChart(chartLdl, METRIC_LDL, "LDL-Cholesterol (mg/dL)",
                        "mg/dL", tvSummaryLdl, primaryColor, null, false);
                break;
            case METRIC_ALT:
                renderDailySingleMetricChart(chartAlt, METRIC_ALT, "ALT (U/L)",
                        "U/L", tvSummaryAlt, primaryColor, null, false);
                break;
            case METRIC_EGFR:
                renderDailySingleMetricChart(chartEgfr, METRIC_EGFR, "eGFR (mL/min)",
                        "mL/min", tvSummaryEgfr, primaryColor, null, false);
                break;
            case METRIC_URIC:
                renderDailySingleMetricChart(chartUric, METRIC_URIC, "Acid Uric (µmol/L)",
                        "µmol/L", tvSummaryUric, primaryColor, null, false);
                break;
        }
    }

    private void evaluateMetricByType(String metricType) {
        switch (metricType) {
            case METRIC_BLOOD_SUGAR: evaluateBloodSugar(); break;
            case METRIC_HEART_RATE: evaluateHeartRate(); break;
            case METRIC_LDL: evaluateLdl(); break;
            case METRIC_ALT: evaluateAlt(); break;
            case METRIC_EGFR: evaluateEgfr(); break;
            case METRIC_URIC: evaluateUric(); break;
        }
    }

    private void evaluateDailyMetrics() {
        evaluateBloodSugar();
        evaluateBloodPressure();
        evaluateHeartRate();
        evaluateLdl();
        evaluateAlt();
        evaluateEgfr();
        evaluateUric();
    }

    private void evaluateBloodSugar() {
        if (!isAdded()) return;
        Float sugar = parsePositiveOrNull(edtBloodSugar);
        if (sugar == null) {
            tvEvalBloodSugar.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (sugar < 100f) {
            tvEvalBloodSugar.setText("Trạng thái: An toàn (70 - 99 mg/dL)");
            tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else if (sugar <= 125f) {
            tvEvalBloodSugar.setText("Trạng thái: Nguy cơ - Tiền tiểu đường (100 - 125 mg/dL)");
            tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else {
            tvEvalBloodSugar.setText("Trạng thái: Nguy hiểm - Tiểu đường (≥ 126 mg/dL)");
            tvEvalBloodSugar.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateHba1c() {
        if (!isAdded()) return;
        Float hba1c = parsePositiveOrNull(edtHba1c);
        if (hba1c == null) {
            tvEvalHba1c.setText("Trạng thái HbA1c: Chưa có dữ liệu (" + HBA1C_LABELS[currentHba1cPeriodIndex] + ")");
            tvEvalHba1c.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (hba1c < 5.7f) {
            tvEvalHba1c.setText("Trạng thái HbA1c: Bình thường (< 5.7%)");
            tvEvalHba1c.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else if (hba1c <= 6.4f) {
            tvEvalHba1c.setText("Trạng thái HbA1c: Tiền tiểu đường (5.7% - 6.4%)");
            tvEvalHba1c.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else {
            tvEvalHba1c.setText("Trạng thái HbA1c: Tiểu đường / Cần kiểm soát (≥ 6.5%)");
            tvEvalHba1c.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateBloodPressure() {
        if (!isAdded()) return;
        Float sysF = parsePositiveOrNull(edtSystolic);
        Float diaF = parsePositiveOrNull(edtDiastolic);
        if (sysF == null || diaF == null) {
            tvEvalBloodPressure.setText("Trạng thái: Chưa đủ dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        int sys = Math.round(sysF);
        int dia = Math.round(diaF);
        if (sys < 120 && dia < 80) {
            tvEvalBloodPressure.setText("Trạng thái: Tối ưu (< 120/80 mmHg)");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else if (sys >= 140 || dia >= 90) {
            tvEvalBloodPressure.setText("Trạng thái: Cao nguy hiểm (≥ 140/90 mmHg)");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        } else if (sys >= 130 || dia >= 80) {
            tvEvalBloodPressure.setText("Trạng thái: Cao độ 1 (130-139 / 80-89 mmHg)");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else {
            tvEvalBloodPressure.setText("Trạng thái: Bình thường");
            tvEvalBloodPressure.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        }
    }

    private void evaluateHeartRate() {
        if (!isAdded()) return;
        Float hr = parsePositiveOrNull(edtHeartRate);
        if (hr == null) {
            tvEvalHeartRate.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalHeartRate.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (hr < 60f) {
            tvEvalHeartRate.setText("Trạng thái: Nhịp tim chậm (< 60 bpm)");
            tvEvalHeartRate.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else if (hr <= 100f) {
            tvEvalHeartRate.setText("Trạng thái: Bình thường (60 - 100 bpm)");
            tvEvalHeartRate.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else {
            tvEvalHeartRate.setText("Trạng thái: Nhịp tim nhanh (> 100 bpm)");
            tvEvalHeartRate.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateLdl() {
        if (!isAdded()) return;
        Float ldl = parsePositiveOrNull(edtLdl);
        if (ldl == null) {
            tvEvalLdl.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (ldl < 100f) {
            tvEvalLdl.setText("Trạng thái: Lý tưởng (< 100 mg/dL)");
            tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else if (ldl <= 129f) {
            tvEvalLdl.setText("Trạng thái: Giới hạn nguy cơ (100 - 129 mg/dL)");
            tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else {
            tvEvalLdl.setText("Trạng thái: Cao - Cần điều chỉnh (≥ 130 mg/dL)");
            tvEvalLdl.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateAlt() {
        if (!isAdded()) return;
        Float alt = parsePositiveOrNull(edtAlt);
        if (alt == null) {
            tvEvalAlt.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (alt <= 40f) {
            tvEvalAlt.setText("Trạng thái: Bình thường (≤ 40 U/L)");
            tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else {
            tvEvalAlt.setText("Trạng thái: Nguy hiểm - Men gan cao (> 40 U/L)");
            tvEvalAlt.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateEgfr() {
        if (!isAdded()) return;
        Float egfr = parsePositiveOrNull(edtEgfr);
        if (egfr == null) {
            tvEvalEgfr.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        if (egfr >= 90f) {
            tvEvalEgfr.setText("Trạng thái: Thận lọc tốt (≥ 90 mL/min/1.73m²)");
            tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else if (egfr >= 60f) {
            tvEvalEgfr.setText("Trạng thái: Suy giảm nhẹ (60 - 89 mL/min/1.73m²)");
            tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_accent));
        } else {
            tvEvalEgfr.setText("Trạng thái: Báo động - Suy thận (< 60 mL/min/1.73m²)");
            tvEvalEgfr.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private void evaluateUric() {
        if (!isAdded()) return;
        Float uric = parsePositiveOrNull(edtUric);
        if (uric == null) {
            tvEvalUric.setText("Trạng thái: Chưa có dữ liệu (" + DAILY_SLOTS[currentSlotIndex] + ")");
            tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_text_body));
            return;
        }
        boolean isMale = spnGenderUric.getSelectedItemPosition() == 0;
        double limit = isMale ? 420.0 : 360.0;
        if (uric < limit) {
            tvEvalUric.setText(String.format(Locale.US, "Trạng thái: An toàn (%.0f < %.0f µmol/L)", uric, limit));
            tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_status_normal));
        } else {
            tvEvalUric.setText(String.format(Locale.US, "Trạng thái: Nguy cơ cao - Cảnh báo Gút (≥ %.0f µmol/L)", limit));
            tvEvalUric.setTextColor(ContextCompat.getColor(requireContext(), R.color.mdc_error));
        }
    }

    private Calendar getWeekStartMonday(Calendar source) {
        Calendar c = (Calendar) source.clone();
        normalizeToMidnight(c);
        int dow = c.get(Calendar.DAY_OF_WEEK);
        int offset = (dow == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dow);
        c.add(Calendar.DAY_OF_MONTH, offset);
        return c;
    }

    private Calendar getMonthsBackStart(Calendar source, int monthsBack) {
        Calendar c = (Calendar) source.clone();
        normalizeToMidnight(c);
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, -monthsBack);
        return c;
    }

    private int monthsDiff(Calendar start, Calendar target) {
        return (target.get(Calendar.YEAR) - start.get(Calendar.YEAR)) * 12
                + (target.get(Calendar.MONTH) - start.get(Calendar.MONTH));
    }

    private boolean isToday(Calendar cal) {
        Calendar today = Calendar.getInstance();
        return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }

    private void normalizeToMidnight(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    @Nullable
    private Float parsePositiveOrNull(EditText edt) {
        String text = edt.getText() != null ? edt.getText().toString().trim() : "";
        if (text.isEmpty()) return null;
        try {
            float val = Float.parseFloat(text.replace(",", "."));
            return val > 0f ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setSliderValueSafely(Slider slider, float rawVal) {
        float min = slider.getValueFrom();
        float max = slider.getValueTo();
        float step = slider.getStepSize();
        if (rawVal < min || rawVal > max) return;

        float snapped = rawVal;
        if (step > 0f) {
            int steps = Math.round((rawVal - min) / step);
            snapped = min + steps * step;
            snapped = Math.round(snapped * 100f) / 100f;
            snapped = Math.max(min, Math.min(max, snapped));
        }
        slider.setValue(snapped);
    }

    private String formatValue(float value, boolean decimal) {
        if (decimal) {
            return String.format(Locale.US, "%.1f", value);
        }
        if (Math.abs(value - Math.round(value)) < 0.05f) {
            return String.valueOf(Math.round(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void afterTextChanged(Editable s) {}
    }
}
