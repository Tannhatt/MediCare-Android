package com.example.wear;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private TextView tvWatchSteps, tvWatchCalories, tvWatchHeartRate;
    private Button btnWatchToggleRun, btnWatchSync;

    private boolean isRunning = false;
    private int steps = 0;
    private int heartRate = 75;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();

    private final Runnable stepSimulatorRunnable = new Runnable() {
        @Override
        public void run() {
            if (isRunning) {
                steps += random.nextInt(3) + 1;
                heartRate = 85 + random.nextInt(25);
                updateMetricsUI();
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWatchSteps = findViewById(R.id.tvWatchSteps);
        tvWatchCalories = findViewById(R.id.tvWatchCalories);
        tvWatchHeartRate = findViewById(R.id.tvWatchHeartRate);
        btnWatchToggleRun = findViewById(R.id.btnWatchToggleRun);
        btnWatchSync = findViewById(R.id.btnWatchSync);

        btnWatchToggleRun.setOnClickListener(v -> {
            isRunning = !isRunning;
            if (isRunning) {
                btnWatchToggleRun.setText("⏸ TẠM DỪNG");
                handler.post(stepSimulatorRunnable);
            } else {
                btnWatchToggleRun.setText("▶ BẮT ĐẦU");
                handler.removeCallbacks(stepSimulatorRunnable);
            }
        });

        btnWatchSync.setOnClickListener(v -> syncDataToPhone());
    }

    private void updateMetricsUI() {
        double calories = steps * 0.04;
        tvWatchSteps.setText(String.valueOf(steps));
        tvWatchCalories.setText(String.format(Locale.getDefault(), "🔥 %.1f kcal", calories));
        tvWatchHeartRate.setText("❤️ " + heartRate + " bpm");
    }

    private void syncDataToPhone() {
        try {
            PutDataMapRequest putDataMapReq = PutDataMapRequest.create("/medicare/health_sync");
            putDataMapReq.getDataMap().putInt("steps", steps);
            putDataMapReq.getDataMap().putInt("heart_rate", heartRate);
            putDataMapReq.getDataMap().putLong("timestamp", System.currentTimeMillis());

            PutDataRequest putDataReq = putDataMapReq.asPutDataRequest().setUrgent();
            Wearable.getDataClient(this).putDataItem(putDataReq);
        } catch (Exception ignored) {
        }
        Toast.makeText(this, "Đã đồng bộ " + steps + " bước về MediCare Phone!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(stepSimulatorRunnable);
    }
}