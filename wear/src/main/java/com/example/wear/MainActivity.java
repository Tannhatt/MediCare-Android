package com.example.wear;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private TextView tvWatchSteps, tvWatchCalories, tvWatchHeartRate;
    private Button btnWatchToggleRun, btnWatchSync;

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private boolean isRunning = false;
    private int watchStepCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWatchSteps = findViewById(R.id.tvWatchSteps);
        tvWatchCalories = findViewById(R.id.tvWatchCalories);
        tvWatchHeartRate = findViewById(R.id.tvWatchHeartRate);
        btnWatchToggleRun = findViewById(R.id.btnWatchToggleRun);
        btnWatchSync = findViewById(R.id.btnWatchSync);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        if (btnWatchToggleRun != null) {
            btnWatchToggleRun.setOnClickListener(v -> toggleRunMode());
        }

        if (btnWatchSync != null) {
            btnWatchSync.setOnClickListener(v -> syncDataToPhone());
        }
    }

    private void toggleRunMode() {
        if (!isRunning) {
            isRunning = true;
            btnWatchToggleRun.setText("⏸ TẠM DỪNG");
            if (stepSensor != null) {
                sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
            } else {
                watchStepCount += 15;
                updateWatchUI();
            }
        } else {
            isRunning = false;
            btnWatchToggleRun.setText("▶ BẮT ĐẦU");
            if (sensorManager != null) {
                sensorManager.unregisterListener(this);
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (isRunning && event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            watchStepCount++;
            updateWatchUI();
        }
    }

    private void updateWatchUI() {
        if (tvWatchSteps != null) tvWatchSteps.setText(String.valueOf(watchStepCount));
        double calories = watchStepCount * 0.04;
        if (tvWatchCalories != null) {
            tvWatchCalories.setText(String.format(Locale.getDefault(), "🔥 %.0f kcal", calories));
        }
    }

    private void syncDataToPhone() {
        PutDataMapRequest putDataMapReq = PutDataMapRequest.create("/medicare_steps");
        putDataMapReq.getDataMap().putInt("step_count", watchStepCount);
        putDataMapReq.getDataMap().putLong("timestamp", System.currentTimeMillis());

        PutDataRequest putDataReq = putDataMapReq.asPutDataRequest();
        Wearable.getDataClient(this).putDataItem(putDataReq);

        Toast.makeText(this, "⚡ Đã gửi dữ liệu về Điện thoại!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}