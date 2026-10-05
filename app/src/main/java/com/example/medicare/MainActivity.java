package com.example.medicare;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvMedications;
    private MedicationAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Khởi tạo RecyclerView và Adapter
        rvMedications = findViewById(R.id.rvMedications);
        rvMedications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedicationAdapter();
        rvMedications.setAdapter(adapter);

        // 2. Khởi tạo Database
        db = AppDatabase.getInstance(this);

        // 3. Xin quyền gửi thông báo (Cần thiết cho Android 13+ / HyperOS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // 4. Tải dữ liệu từ Database & Đặt lịch nhắc thật cho từng đơn thuốc
        loadMedications();
    }

    private void loadMedications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            // Gọi bộ lệnh DAO
            MedicationDao dao = db.medicationDao();
            List<Medication> currentList = dao.getAllMedications();

            // DỮ LIỆU MỒI: Nếu Database trống, tự động thêm 3 loại thuốc mẫu vào
            if (currentList.isEmpty()) {
                dao.insert(new Medication("Amoxicillin 500mg", "1 Viên (Sau ăn)", "08:00"));
                dao.insert(new Medication("Paracetamol", "1 Viên (Khi sốt)", "13:00"));
                dao.insert(new Medication("Vitamin C Zinc", "Sủi 1 viên", "20:00"));

                // Lấy lại danh sách sau khi vừa thêm mới
                currentList = dao.getAllMedications();
            }

            final List<Medication> finalList = currentList;

            // Đặt lịch AlarmManager tự động cho tất cả các thuốc lấy từ Room Database
            for (Medication med : finalList) {
                AlarmScheduler.scheduleNotification(MainActivity.this, med);
            }

            // Đẩy dữ liệu lên giao diện (Main Thread)
            runOnUiThread(() -> {
                adapter.setMedications(finalList);
            });
        });
    }
}