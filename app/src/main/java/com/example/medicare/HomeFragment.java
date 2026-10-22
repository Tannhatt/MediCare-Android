package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import com.example.medicare.Alarm.AlarmScheduler;
import com.example.medicare.Disease.Disease;
import com.example.medicare.Disease.DiseaseDetailFragment;
import com.example.medicare.Disease.DiseaseRepository;
import com.example.medicare.Disease.DiseaseSearchAdapter;
import com.example.medicare.MedicationD.MedicalProfileOverviewFragment;
import com.example.medicare.MedicationD.Medication;
import com.example.medicare.MedicationD.MedicationAdapter;
import com.example.medicare.SOSTips.SosAndTipsFragment;

public class HomeFragment extends Fragment {

    private RecyclerView rvMedications;
    private MedicationAdapter adapter;
    private List<Medication> originalList = new ArrayList<>();
    private AppDatabase db;

    private RecyclerView rvSearchResults;
    private DiseaseSearchAdapter adapterSearch;
    private TextView tvUserName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        EditText edtSearch = view.findViewById(R.id.edtSearch);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
                @Override public void afterTextChanged(Editable s) { }
            });
        }
        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Ánh xạ và hiển thị tên Username
        tvUserName = view.findViewById(R.id.tvUserName);
        if (tvUserName != null) {
            SharedPreferences userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
            String username = userPrefs.getString("logged_in_username", "Bạn");
            tvUserName.setText(username);
        }
        ImageView imgAccountProfile = view.findViewById(R.id.imgAccountProfile);
        if (imgAccountProfile != null) {
            imgAccountProfile.setOnClickListener(v -> {
                // Chuyển hướng đến Fragment Quản lý tài khoản
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new AccountManageFragment())
                        .addToBackStack(null) // Để người dùng có thể bấm nút Back quay lại Home
                        .commit();
            });
        }


        // Khởi tạo Database
        db = AppDatabase.getInstance(requireContext());

        // Khởi tạo RecyclerView Lịch uống thuốc
        rvMedications = view.findViewById(R.id.rvMedications);
        if (rvMedications != null) {
            rvMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new MedicationAdapter();
            rvMedications.setAdapter(adapter);
        }

        // Khởi tạo RecyclerView Tìm kiếm Bệnh
        rvSearchResults = view.findViewById(R.id.rvSearchResults);
        if (rvSearchResults != null) {
            rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapterSearch = new DiseaseSearchAdapter(new ArrayList<>(), this::openDiseaseDetail);
            rvSearchResults.setAdapter(adapterSearch);
        }

        // Tải dữ liệu Lịch uống thuốc
        loadMedications();

        // Xử lý 4 nút Tiện ích nhanh
        View btnDonThuoc = view.findViewById(R.id.btnDonThuoc);
        View btnHoSo = view.findViewById(R.id.btnHoSo);
        View btnKhanCap = view.findViewById(R.id.btnKhanCap);

        if (btnKhanCap != null) {
            btnKhanCap.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new SosAndTipsFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnHoSo != null) {
            btnHoSo.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new MedicalProfileOverviewFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        if (btnDonThuoc != null) {
            btnDonThuoc.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PrescriptionFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        View btnNhaThuoc = view.findViewById(R.id.btnNhaThuoc);
        if (btnNhaThuoc != null) {
            btnNhaThuoc.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new com.example.medicare.PharmacyListFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        EditText edtSearch = view.findViewById(R.id.edtSearch);
        // Ô tìm kiếm nếu muốn mở Danh sách quầy thuốc luôn
        if (edtSearch != null) {
            edtSearch.setFocusable(false);
            edtSearch.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new com.example.medicare.PharmacyListFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private void filter(String text) {
        if (text.trim().isEmpty()) {
            if (rvSearchResults != null) rvSearchResults.setVisibility(View.GONE);
            return;
        }

        List<Disease> searchResults = DiseaseRepository.searchDiseases(text);

        if (!searchResults.isEmpty() && adapterSearch != null) {
            adapterSearch.updateList(searchResults);
            if (rvSearchResults != null) rvSearchResults.setVisibility(View.VISIBLE);
        } else {
            if (rvSearchResults != null) rvSearchResults.setVisibility(View.GONE);
        }
    }

    private void openDiseaseDetail(Disease disease) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, DiseaseDetailFragment.newInstance(disease))
                .addToBackStack(null)
                .commit();
    }

    private void loadMedications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            // Kiểm tra an toàn xem Fragment còn gắn vào Context không
            if (!isAdded() || getContext() == null) return;

            MedicationDao dao = db.medicationDao();
            List<Medication> currentList = dao.getAllMedications();

            if (currentList.isEmpty()) {
                dao.insert(new Medication("Amoxicillin 500mg", "1 Viên (Sau ăn)", "08:00"));
                dao.insert(new Medication("Paracetamol", "1 Viên (Khi sốt)", "13:00"));
                dao.insert(new Medication("Vitamin C Zinc", "Sủi 1 viên", "20:00"));
                currentList = dao.getAllMedications();
            }

            final List<Medication> finalList = currentList;
            Context appContext = requireContext().getApplicationContext();

            // Đặt lịch AlarmManager
            for (Medication med : finalList) {
                AlarmScheduler.scheduleNotification(appContext, med);
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    originalList = new ArrayList<>(finalList);
                    adapter.setMedications(finalList);
                });
            }
        });
    }

    // Cập nhật trạng thái "Đã uống" xuống Room Database
    public void updateMedicationStatus(Medication med) {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (db != null) {
                db.medicationDao().update(med);
            }
        });
    }
}