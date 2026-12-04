package com.example.medicare;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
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

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClinicBookingFragment extends Fragment {

    private static final List<Clinic> CACHED_CLINICS = new ArrayList<>();
    private final List<Clinic> filteredClinics = new ArrayList<>();
    private ClinicAdapter adapter;
    private int selectedChipId = R.id.chipClinicAll;
    private String searchKeyword = "";

    public static Clinic findClinicById(String id) {
        ensureSeedData();
        for (Clinic c : CACHED_CLINICS) {
            if (c.getId().equals(id)) return c;
        }
        return CACHED_CLINICS.get(0);
    }

    private static void ensureSeedData() {
        if (!CACHED_CLINICS.isEmpty()) return;

        CACHED_CLINICS.add(new Clinic(
                "CL-01",
                "Bệnh Viện Đại Học Y Dược TP.HCM (Cơ sở 1)",
                "Bệnh viện",
                "215 Hồng Bàng, P.11, Q.5, TP.HCM",
                "Thứ 2 - Thứ 7 (06:30 - 16:30)",
                "150.000đ - 400.000đ",
                4.9,
                "clinic_dhyd",
                Arrays.asList("Tiêu hóa - Gan mật", "Tim mạch", "Nội tiết", "Thần kinh", "Cơ xương khớp"),
                Arrays.asList("PGS. TS Nguyễn Quốc Bảo (Tiêu hóa)", "TS. BS Trần Minh Quân (Tim mạch)", "ThS. BS Lê Thị Lan (Nội tiết)")
        ));

        CACHED_CLINICS.add(new Clinic(
                "CL-02",
                "Phòng Khám Đa Khoa Quốc Tế MediCare Q.1",
                "Phòng khám tư",
                "68 Nguyễn Huệ, P. Bến Nghé, Q.1, TP.HCM",
                "Tất cả các ngày (07:30 - 20:30)",
                "250.000đ - 500.000đ",
                4.8,
                "clinic_medicare_q1",
                Arrays.asList("Nội tổng quát", "Da liễu", "Tai Mũi Họng", "Xét nghiệm & Siêu âm"),
                Arrays.asList("BS. CKI Phạm Thanh Thảo (Da liễu)", "ThS. BS Lê Ngọc Mai (Nội soi tiêu hóa)", "BS. CKII Hoàng Văn Sơn (Tai Mũi Họng)")
        ));

        CACHED_CLINICS.add(new Clinic(
                "CL-03",
                "Bệnh Viện Chợ Rẫy - Khu Khám Chuyên Gia",
                "Bệnh viện",
                "201B Nguyễn Chí Thanh, P.12, Q.5, TP.HCM",
                "Thứ 2 - Thứ 6 (07:00 - 16:00)",
                "200.000đ - 500.000đ",
                4.9,
                "clinic_choray",
                Arrays.asList("Tim mạch can thiệp", "Hô hấp", "Ngoại thần kinh", "Huyết học"),
                Arrays.asList("BS. CKII Lê Hoàng Nam (Tim mạch)", "PGS. TS Vũ Đình Khang (Hô hấp)")
        ));

        CACHED_CLINICS.add(new Clinic(
                "CL-04",
                "Phòng Khám Chuyên Khoa Nhi & Gia Đình Sunshine",
                "Phòng khám tư",
                "142 Nguyễn Thị Thập, P. Bình Thuận, Q.7, TP.HCM",
                "Tất cả các ngày (08:00 - 21:00)",
                "200.000đ - 350.000đ",
                4.8,
                "clinic_nhidong1",
                Arrays.asList("Nhi tổng hợp", "Hô hấp nhi", "Dinh dưỡng trẻ em", "Tiêm chủng"),
                Arrays.asList("ThS. BS Trần Thị Minh (Nhi khoa)", "BS. CKI Võ Thị Kim Oanh (Dinh dưỡng nhi)")
        ));

        CACHED_CLINICS.add(new Clinic(
                "CL-05",
                "Bệnh Viện Hoàn Mỹ Sài Gòn",
                "Bệnh viện",
                "60-60A Phan Xích Long, P.1, Phú Nhuận, TP.HCM",
                "Thứ 2 - Chủ Nhật (06:30 - 19:00)",
                "180.000đ - 450.000đ",
                4.7,
                "clinic_hoanmy",
                Arrays.asList("Sản phụ khoa", "Tim mạch", "Tiêu hóa", "Tầm soát ung thư"),
                Arrays.asList("ThS. BS Đỗ Thị Thanh Hương (Nội tim mạch)", "BS. CKII Nguyễn Thu Hà (Sản phụ khoa)")
        ));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_clinic_booking, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Nút Quay lại hoạt động cả khi mở từ Tab đáy lẫn từ BackStack
        ImageView btnBack = view.findViewById(R.id.btnBackClinicBooking);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                    getParentFragmentManager().popBackStack();
                } else if (getActivity() != null) {
                    BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                    if (bottomNav != null) bottomNav.setSelectedItemId(R.id.nav_home);
                }
            });
        }

        // Nút mở Lịch sử đặt phòng khám
        View btnHistory = view.findViewById(R.id.btnOpenClinicHistory);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ClinicBookingHistoryFragment())
                    .addToBackStack(null)
                    .commit());
        }

        ensureSeedData();
        filteredClinics.clear();
        filteredClinics.addAll(CACHED_CLINICS);

        RecyclerView rvClinics = view.findViewById(R.id.rvClinics);
        rvClinics.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ClinicAdapter(filteredClinics, clinic -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, ClinicDetailBookingFragment.newInstance(clinic))
                .addToBackStack(null)
                .commit());
        rvClinics.setAdapter(adapter);

        ChipGroup chipGroup = view.findViewById(R.id.chipGroupClinicFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedChipId = checkedIds.isEmpty() ? R.id.chipClinicAll : checkedIds.get(0);
            filterClinics();
        });

        EditText edtSearch = view.findViewById(R.id.edtSearchClinic);
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchKeyword = s != null ? s.toString().trim().toLowerCase() : "";
                filterClinics();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterClinics() {
        filteredClinics.clear();
        for (Clinic c : CACHED_CLINICS) {
            boolean matchChip = true;
            if (selectedChipId == R.id.chipClinicHospital) {
                matchChip = c.getType().equalsIgnoreCase("Bệnh viện");
            } else if (selectedChipId == R.id.chipClinicPrivate) {
                matchChip = c.getType().equalsIgnoreCase("Phòng khám tư");
            } else if (selectedChipId == R.id.chipClinicByDoctor) {
                matchChip = c.getDoctorsAtClinic() != null && !c.getDoctorsAtClinic().isEmpty();
            }

            String allText = (c.getName() + " " + c.getAddress() + " "
                    + TextUtils.join(" ", c.getSpecialties()) + " "
                    + TextUtils.join(" ", c.getDoctorsAtClinic())).toLowerCase();

            boolean matchKeyword = searchKeyword.isEmpty() || allText.contains(searchKeyword);

            if (matchChip && matchKeyword) {
                filteredClinics.add(c);
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private interface OnClinicSelectListener {
        void onSelect(Clinic clinic);
    }

    private static class ClinicAdapter extends RecyclerView.Adapter<ClinicAdapter.VH> {
        private final List<Clinic> list;
        private final OnClinicSelectListener listener;

        ClinicAdapter(List<Clinic> list, OnClinicSelectListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_clinic_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Clinic c = list.get(position);
            Context ctx = h.itemView.getContext();

            int resId = ctx.getResources().getIdentifier(c.getImageName(), "drawable", ctx.getPackageName());
            h.ivImg.setImageResource(resId != 0 ? resId : R.drawable.pharmacitynguyentrai);

            h.tvBadge.setText(c.getType().toUpperCase() + " • " + c.getRating());
            if (c.getType().equalsIgnoreCase("Bệnh viện")) {
                h.tvBadge.setBackgroundColor(Color.parseColor("#E3F2FD"));
                h.tvBadge.setTextColor(Color.parseColor("#1565C0"));
            } else {
                h.tvBadge.setBackgroundColor(Color.parseColor("#E8F5E9"));
                h.tvBadge.setTextColor(Color.parseColor("#2E7D32"));
            }

            h.tvName.setText(c.getName());
            h.tvSpec.setText("Chuyên khoa: " + TextUtils.join(", ", c.getSpecialties()));
            h.tvAddr.setText(c.getAddress() + "\n" + c.getWorkingHours());
            h.tvDoctors.setText("Có " + c.getDoctorsAtClinic().size() + " bác sĩ chuyên khoa tiếp nhận đặt hẹn tại cơ sở");
            h.tvFee.setText("Phí khám: " + c.getFeeRange());

            View.OnClickListener click = v -> listener.onSelect(c);
            h.itemView.setOnClickListener(click);
            h.btnBook.setOnClickListener(click);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ImageView ivImg;
            final TextView tvBadge, tvName, tvSpec, tvAddr, tvDoctors, tvFee;
            final MaterialButton btnBook;

            VH(@NonNull View v) {
                super(v);
                ivImg = v.findViewById(R.id.ivItemClinicImage);
                tvBadge = v.findViewById(R.id.tvItemClinicBadge);
                tvName = v.findViewById(R.id.tvItemClinicName);
                tvSpec = v.findViewById(R.id.tvItemClinicSpecialties);
                tvAddr = v.findViewById(R.id.tvItemClinicAddress);
                tvDoctors = v.findViewById(R.id.tvItemClinicDoctors);
                tvFee = v.findViewById(R.id.tvItemClinicFee);
                btnBook = v.findViewById(R.id.btnItemBookClinic);
            }
        }
    }
}