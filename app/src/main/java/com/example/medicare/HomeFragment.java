package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private RecyclerView rvMedications;
    private MedicationAdapter adapter;
    private AppDatabase db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Khởi tạo RecyclerView
        rvMedications = view.findViewById(R.id.rvMedications);
        rvMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new MedicationAdapter();
        rvMedications.setAdapter(adapter);

        // 2. Khởi tạo Database
        db = AppDatabase.getInstance(requireContext());

        // 3. Tải dữ liệu
        loadMedications();
    }

    private void loadMedications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            MedicationDao dao = db.medicationDao();
            List<Medication> currentList = dao.getAllMedications();

            // Dữ liệu mồi
            if (currentList.isEmpty()) {
                dao.insert(new Medication("Amoxicillin 500mg", "1 Viên (Sau ăn)", "08:00"));
                dao.insert(new Medication("Paracetamol", "1 Viên (Khi sốt)", "13:00"));
                dao.insert(new Medication("Vitamin C Zinc", "Sủi 1 viên", "20:00"));
                currentList = dao.getAllMedications();
            }

            final List<Medication> finalList = currentList;

            // Đặt lịch AlarmManager
            for (Medication med : finalList) {
                AlarmScheduler.scheduleNotification(requireContext(), med);
            }

            // Cập nhật UI
            requireActivity().runOnUiThread(() -> {
                adapter.setMedications(finalList);
            });
        });
    }
}