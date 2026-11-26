package com.example.medicare;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class StepCounterFragment extends Fragment implements SensorEventListener {

    private TextView tvStepCount, tvDistance, tvCalories, tvTimer;
    private ProgressBar progressSteps;
    private MaterialButton btnToggleRun;

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private boolean isTracking = false;
    private int stepCount = 0;

    // Timer variables
    private int seconds = 0;
    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTracking) {
                seconds++;
                int mins = seconds / 60;
                int secs = seconds % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_step_counter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackStep);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        tvStepCount = view.findViewById(R.id.tvStepCount);
        tvDistance = view.findViewById(R.id.tvDistance);
        tvCalories = view.findViewById(R.id.tvCalories);
        tvTimer = view.findViewById(R.id.tvTimer);
        progressSteps = view.findViewById(R.id.progressSteps);
        btnToggleRun = view.findViewById(R.id.btnToggleRun);

        // Khởi tạo cảm biến
        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        checkSensorPermission();

        btnToggleRun.setOnClickListener(v -> toggleTracking());
    }

    private void checkSensorPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, 1002);
            }
        }
    }

    private void toggleTracking() {
        if (!isTracking) {
            isTracking = true;
            btnToggleRun.setText("⏸ TẠM DỪNG CHẠY");
            btnToggleRun.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
            timerHandler.postDelayed(timerRunnable, 1000);

            if (stepSensor != null) {
                sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
            } else {
                Toast.makeText(getContext(), "Thiết bị không hỗ trợ Cảm biến bước chân. Đang bật chế độ giả lập!", Toast.LENGTH_SHORT).show();
            }
        } else {
            isTracking = false;
            btnToggleRun.setText("▶ TIẾP TỤC CHẠY");
            btnToggleRun.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.mdc_primary));
            timerHandler.removeCallbacks(timerRunnable);
            if (sensorManager != null) {
                sensorManager.unregisterListener(this);
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (isTracking && event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            stepCount++;
            updateUI();
        }
    }

    private void updateUI() {
        tvStepCount.setText(String.valueOf(stepCount));
        progressSteps.setProgress(stepCount);

        // Tính quãng đường (mỗi bước trung bình 0.75m)
        double km = stepCount * 0.00075;
        tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", km));

        // Tính calo (mỗi bước tiêu hao ~0.04 kcal)
        double kcal = stepCount * 0.04;
        tvCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", kcal));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        timerHandler.removeCallbacks(timerRunnable);
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }
}