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
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Ánh xạ & Hiển thị Tên người dùng từ SharedPreferences
        tvUserName = view.findViewById(R.id.tvUserName);
        if (tvUserName != null) {
            SharedPreferences userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
            String username = userPrefs.getString("logged_in_username", "Bạn");
            tvUserName.setText(username);
        }

        // 2. Bấm Avatar góc trên cùng chuyển đến Quản lý tài khoản
        ImageView imgAccountProfile = view.findViewById(R.id.imgAccountProfile);
        if (imgAccountProfile != null) {
            imgAccountProfile.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new AccountManageFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // 3. Khởi tạo Database & RecyclerViews
        db = AppDatabase.getInstance(requireContext());

        rvMedications = view.findViewById(R.id.rvMedications);
        if (rvMedications != null) {
            rvMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new MedicationAdapter();
            rvMedications.setAdapter(adapter);
        }

        rvSearchResults = view.findViewById(R.id.rvSearchResults);
        if (rvSearchResults != null) {
            rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapterSearch = new DiseaseSearchAdapter(new ArrayList<>(), this::openDiseaseDetail);
            rvSearchResults.setAdapter(adapterSearch);
        }

        loadMedications();

        // 4. Xử lý các nút tiện ích nhanh
        View btnDonThuoc = view.findViewById(R.id.btnDonThuoc);
        View btnHoSo = view.findViewById(R.id.btnHoSo);
        View btnKhanCap = view.findViewById(R.id.btnKhanCap);
        View btnNhaThuoc = view.findViewById(R.id.btnNhaThuoc);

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

        // 1. Nút "Đơn thuốc / Mua thuốc" -> Chuyển sang Nhà thuốc Trực tuyến (E-Pharmacy)
        if (btnDonThuoc != null) {
            btnDonThuoc.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new EPharmacyFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // 2. Nút "Hồ sơ / Đặt lịch bác sĩ" -> Mở màn hình Đặt lịch Bác sĩ
        if (btnHoSo != null) {
            btnHoSo.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new DoctorBookingFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // 5. Ô Tìm kiếm Bệnh/Thuốc trực tiếp ngay tại Trang chủ
        EditText edtSearch = view.findViewById(R.id.edtSearch);
        if (edtSearch != null) {
            edtSearch.setFocusable(true);
            edtSearch.setFocusableInTouchMode(true);
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        // event run
        View cardStepCounter = view.findViewById(R.id.cardStepCounter);
        if (cardStepCounter != null) {
            cardStepCounter.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new StepCounterFragment())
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

    public void updateMedicationStatus(Medication med) {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (db != null) {
                db.medicationDao().update(med);
            }
        });
    }
}