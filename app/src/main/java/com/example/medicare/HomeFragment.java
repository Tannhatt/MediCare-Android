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

import com.example.medicare.Disease.Disease;
import com.example.medicare.Disease.DiseaseDetailFragment;
import com.example.medicare.Disease.DiseaseRepository;
import com.example.medicare.Disease.DiseaseSearchAdapter;
import com.example.medicare.MedicationD.MedicalProfileOverviewFragment;
import com.example.medicare.MedicationD.Medication;
import com.example.medicare.MedicationD.MedicationAdapter;
import com.example.medicare.SOSTips.SosAndTipsFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private RecyclerView rvMedications;
    private MedicationAdapter adapter;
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

        // 1. Ánh xạ & Hiển thị Tên người dùng từ Session + Bấm mở Trợ lý Y tế AI
        tvUserName = view.findViewById(R.id.tvUserName);
        if (tvUserName != null) {
            SharedPreferences userPrefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
            String username = userPrefs.getString("logged_in_username", "Bạn");
            tvUserName.setText(username + " AI");
            tvUserName.setOnClickListener(v -> MedicalAiDialogHelper.showChatDialog(requireContext()));
        }

        // 2. Bấm Avatar mở Quản lý tài khoản & Tải Avatar từ Firebase Storage
        ImageView imgAccountProfile = view.findViewById(R.id.imgAccountProfile);
        if (imgAccountProfile != null) {
            AvatarStorageHelper.loadAvatar(requireContext(), imgAccountProfile);
            imgAccountProfile.setOnClickListener(v -> navigateToFragment(new AccountManageFragment()));
        }

        // 3. Khởi tạo Database & RecyclerView Lịch uống thuốc
        db = AppDatabase.getInstance(requireContext());

        rvMedications = view.findViewById(R.id.rvMedications);
        if (rvMedications != null) {
            rvMedications.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapter = new MedicationAdapter();

            // SỰ KIỆN TICK CHỌN: Tự xóa thuốc khỏi Trang chủ & dồn thuốc khác lên
            adapter.setOnCheckedChangeListener((medication, isChecked, position) -> {
                Executors.newSingleThreadExecutor().execute(() -> {
                    db.medicationDao().update(medication);
                });

                if (isChecked) {
                    view.postDelayed(() -> adapter.removeItem(position), 300);
                }
            });

            rvMedications.setAdapter(adapter);
        }

        // Khởi tạo Tìm kiếm Bệnh
        rvSearchResults = view.findViewById(R.id.rvSearchResults);
        if (rvSearchResults != null) {
            rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
            adapterSearch = new DiseaseSearchAdapter(new ArrayList<>(), this::openDiseaseDetail);
            rvSearchResults.setAdapter(adapterSearch);
        }

        loadMedications();

        // 4. Xử lý các nút Tiện ích Nhanh (Không trùng lặp)
        View btnDonThuoc = view.findViewById(R.id.btnDonThuoc);
        View btnHoSo = view.findViewById(R.id.btnHoSo);
        View btnDoctorBooking = view.findViewById(R.id.btnDoctorBooking);
        View btnNhaThuoc = view.findViewById(R.id.btnNhaThuoc);
        View btnMuaThuocOnline = view.findViewById(R.id.btnMuaThuocOnline);
        View btnKhanCap = view.findViewById(R.id.btnKhanCap);

        if (btnDonThuoc != null) btnDonThuoc.setOnClickListener(v -> navigateToFragment(new PrescriptionFragment()));
        if (btnHoSo != null) btnHoSo.setOnClickListener(v -> navigateToFragment(new MedicalProfileOverviewFragment()));
        if (btnDoctorBooking != null) btnDoctorBooking.setOnClickListener(v -> navigateToFragment(new DoctorBookingFragment()));
        if (btnNhaThuoc != null) btnNhaThuoc.setOnClickListener(v -> navigateToFragment(new PharmacyListFragment()));
        if (btnMuaThuocOnline != null) btnMuaThuocOnline.setOnClickListener(v -> navigateToFragment(new EPharmacyFragment()));
        if (btnKhanCap != null) btnKhanCap.setOnClickListener(v -> navigateToFragment(new SosAndTipsFragment()));

        // 5. Thẻ Chạy bộ
        View cardStepCounter = view.findViewById(R.id.cardStepCounter);
        if (cardStepCounter != null) {
            cardStepCounter.setOnClickListener(v -> navigateToFragment(new StepCounterFragment()));
        }

        // 6. RecyclerView Tin tức Y tế Nổi bật
        RecyclerView rvHomeNews = view.findViewById(R.id.rvHomeNews);
        if (rvHomeNews != null) {
            rvHomeNews.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
            List<NewsArticle> sampleNews = getSampleNews();

            NewsAdapter newsAdapter = new NewsAdapter(sampleNews, new NewsAdapter.OnNewsClickListener() {
                @Override
                public void onNewsClick(NewsArticle article) {
                    navigateToFragment(NewsDetailFragment.newInstance(article));
                }

                @Override
                public void onBookmarkClick(NewsArticle article, int position) {
                    article.setSaved(!article.isSaved());
                }
            });
            rvHomeNews.setAdapter(newsAdapter);
        }

        // Nút "Xem tất cả" Tin tức
        View btnSeeAllNewsHome = view.findViewById(R.id.btnSeeAllNewsHome);
        if (btnSeeAllNewsHome != null) {
            btnSeeAllNewsHome.setOnClickListener(v -> navigateToFragment(new NewsFeedFragment()));
        }

        // 7. Ô Tìm kiếm Bệnh/Thuốc
        EditText edtSearch = view.findViewById(R.id.edtSearch);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        View btnNotifications = view.findViewById(R.id.btnHomeNotifications);
        if (btnNotifications != null) {
            btnNotifications.setOnClickListener(v -> {
                View dot = view.findViewById(R.id.viewNotificationDot);
                if (dot != null) dot.setVisibility(View.GONE);
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new NotificationsFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }
    }

    private void navigateToFragment(Fragment fragment) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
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
        navigateToFragment(DiseaseDetailFragment.newInstance(disease));
    }

    private void loadMedications() {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (!isAdded() || getContext() == null) return;

            MedicationDao dao = db.medicationDao();
            List<Medication> allList = dao.getAllMedications();

            List<Medication> pendingList = new ArrayList<>();
            for (Medication m : allList) {
                if (!m.isTaken) {
                    pendingList.add(m);
                }
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (!isAdded()) return;
                    adapter.setMedications(pendingList);
                });
            }
        });
    }

    // Dữ liệu Tin Tức Mẫu cho Trang chủ
    private List<NewsArticle> getSampleNews() {
        List<NewsArticle> list = new ArrayList<>();
        list.add(new NewsArticle("1", "10 Thực phẩm vàng ổn định huyết áp", "Dinh dưỡng",
                "Bổ sung rau xanh, cá béo và ngũ cốc giúp bảo vệ tim mạch hiệu quả...",
                "Huyết áp cao là nguyên nhân hàng đầu dẫn đến các bệnh lý tim mạch. Bổ sung các thực phẩm lành mạnh giúp duy trì huyết áp ổn định.\n\n1. Rau lá xanh đậm\n2. Cá hồi & cá béo\n3. Hạt ngũ cốc\n4. Tỏi",
                "31/10/2026", "4 phút", "🥦"));

        list.add(new NewsArticle("2", "Cảnh báo dịch sốt xuất huyết mùa mưa", "Cảnh báo",
                "Số ca mắc sốt xuất huyết có xu hướng gia tăng, cần chủ động phòng tránh...",
                "Mùa mưa tạo điều kiện cho muỗi vằn sinh sản. Khuyến cáo người dân đậy kín lu vại, diệt lăng quăng và ngủ mùng.",
                "30/10/2026", "3 phút", "🦟"));

        list.add(new NewsArticle("3", "Lợi ích của việc đi bộ 30 phút mỗi ngày", "Sống khỏe",
                "Đi bộ đều đặn giúp cải thiện tim mạch, đốt cháy calo và giảm stress...",
                "Đi bộ 30 phút mỗi ngày mang lại nhiều lợi ích tuyệt vời cho sức khỏe tim mạch và tinh thần.",
                "28/10/2026", "5 phút", "🏃"));
        return list;
    }
}