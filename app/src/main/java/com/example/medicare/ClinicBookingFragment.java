package com.example.medicare;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClinicBookingFragment extends Fragment {

    private final List<Clinic> allClinics = new ArrayList<>();
    private final List<Clinic> filteredClinics = new ArrayList<>();
    private ClinicAdapter adapter;
    private String selectedFilter = "Tất cả";
    private String searchKeyword = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int primaryColor = ContextCompat.getColor(ctx, R.color.mdc_primary);

        LinearLayout root = new LinearLayout(ctx);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F8F9FA"));

        // 1. HEADER TOOLBAR ĐỒNG BỘ 56dp
        LinearLayout header = new LinearLayout(ctx);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * d)));
        header.setBackgroundColor(Color.WHITE);
        header.setElevation(4 * d);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding((int) (16 * d), 0, (int) (16 * d), 0);

        TextView tvHeader = new TextView(ctx);
        tvHeader.setText("Đặt Khám Phòng Khám & Bệnh Viện");
        tvHeader.setTextColor(primaryColor);
        tvHeader.setTextSize(18f);
        tvHeader.setTypeface(null, Typeface.BOLD);
        header.addView(tvHeader);
        root.addView(header);

        // 2. THANH TÌM KIẾM CƠ SỞ / CHUYÊN KHOA / BÁC SĨ
        MaterialCardView searchCard = new MaterialCardView(ctx);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (46 * d));
        searchLp.setMargins((int) (16 * d), (int) (12 * d), (int) (16 * d), 0);
        searchCard.setLayoutParams(searchLp);
        searchCard.setCardBackgroundColor(Color.WHITE);
        searchCard.setRadius(23 * d);
        searchCard.setCardElevation(1 * d);

        LinearLayout searchRow = new LinearLayout(ctx);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding((int) (16 * d), 0, (int) (16 * d), 0);

        ImageView ivSearch = new ImageView(ctx);
        ivSearch.setLayoutParams(new LinearLayout.LayoutParams((int) (20 * d), (int) (20 * d)));
        ivSearch.setImageResource(android.R.drawable.ic_menu_search);
        ivSearch.setColorFilter(Color.parseColor("#9E9E9E"));

        EditText edtSearch = new EditText(ctx);
        LinearLayout.LayoutParams edtLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        edtLp.setMargins((int) (10 * d), 0, 0, 0);
        edtSearch.setLayoutParams(edtLp);
        edtSearch.setBackground(null);
        edtSearch.setHint("Tìm bệnh viện, phòng khám, bác sĩ, chuyên khoa...");
        edtSearch.setTextColor(Color.parseColor("#212121"));
        edtSearch.setHintTextColor(Color.parseColor("#9E9E9E"));
        edtSearch.setTextSize(13f);
        edtSearch.setSingleLine(true);

        searchRow.addView(ivSearch);
        searchRow.addView(edtSearch);
        searchCard.addView(searchRow);
        root.addView(searchCard);

        // 3. BỘ LỌC CHIP (Tất cả / Bệnh viện / Phòng khám tư / Chọn theo bác sĩ)
        HorizontalScrollView scrollChips = new HorizontalScrollView(ctx);
        scrollChips.setHorizontalScrollBarEnabled(false);
        scrollChips.setClipToPadding(false);
        scrollChips.setPadding((int) (16 * d), (int) (8 * d), (int) (16 * d), (int) (8 * d));

        ChipGroup chipGroup = new ChipGroup(ctx);
        chipGroup.setSingleSelection(true);

        String[] filters = {"Tất cả", "Bệnh viện", "Phòng khám tư", "Khám theo bác sĩ"};
        for (int i = 0; i < filters.length; i++) {
            String fName = filters[i];
            Chip chip = new Chip(ctx);
            chip.setText(fName);
            chip.setCheckable(true);
            chip.setChecked(i == 0);
            chip.setOnClickListener(v -> {
                selectedFilter = fName;
                filterClinics();
            });
            chipGroup.addView(chip);
        }
        scrollChips.addView(chipGroup);
        root.addView(scrollChips);

        // 4. DANH SÁCH CƠ SỞ Y TẾ
        RecyclerView rvClinics = new RecyclerView(ctx);
        rvClinics.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        rvClinics.setLayoutManager(new LinearLayoutManager(ctx));
        rvClinics.setClipToPadding(false);
        rvClinics.setPadding((int) (12 * d), 0, (int) (12 * d), (int) (20 * d));

        seedClinicsData();
        filteredClinics.clear();
        filteredClinics.addAll(allClinics);

        adapter = new ClinicAdapter(filteredClinics, clinic -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, ClinicDetailBookingFragment.newInstance(clinic))
                    .addToBackStack(null)
                    .commit();
        });
        rvClinics.setAdapter(adapter);
        root.addView(rvClinics);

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

        return root;
    }

    private void seedClinicsData() {
        if (!allClinics.isEmpty()) return;

        allClinics.add(new Clinic(
                "CL-01",
                "Bệnh Viện Đại Học Y Dược TP.HCM (Cơ sở 1)",
                "Bệnh viện",
                "215 Hồng Bàng, P.11, Q.5, TP.HCM",
                "Thứ 2 - Thứ 7 (06:30 - 16:30)",
                "150.000đ - 400.000đ",
                4.9,
                "hospital1",
                Arrays.asList("Tiêu hóa - Gan mật", "Tim mạch", "Nội tiết", "Thần kinh", "Cơ xương khớp"),
                Arrays.asList("PGS. TS Nguyễn Quốc Bảo (Tiêu hóa)", "TS. BS Trần Minh Quân (Tim mạch)", "ThS. BS Lê Thị Lan (Nội tiết)")
        ));

        allClinics.add(new Clinic(
                "CL-02",
                "Phòng Khám Đa Khoa Quốc Tế MediCare Q.1",
                "Phòng khám tư",
                "68 Nguyễn Huệ, P. Bến Nghé, Q.1, TP.HCM",
                "Tất cả các ngày (07:30 - 20:30)",
                "250.000đ - 500.000đ",
                4.8,
                "hospital2",
                Arrays.asList("Nội tổng quát", "Da liễu", "Tai Mũi Họng", "Xét nghiệm & Siêu âm"),
                Arrays.asList("BS. CKI Phạm Thanh Thảo (Da liễu)", "ThS. BS Lê Ngọc Mai (Nội soi tiêu hóa)", "BS. CKII Hoàng Văn Sơn (Tai Mũi Họng)")
        ));

        allClinics.add(new Clinic(
                "CL-03",
                "Bệnh Viện Chợ Rẫy - Khu Khám Chuyên Gia",
                "Bệnh viện",
                "201B Nguyễn Chí Thanh, P.12, Q.5, TP.HCM",
                "Thứ 2 - Thứ 6 (07:00 - 16:00)",
                "200.000đ - 500.000đ",
                4.9,
                "hospital3",
                Arrays.asList("Tim mạch can thiệp", "Hô hấp", "Ngoại thần kinh", "Huyết học"),
                Arrays.asList("BS. CKII Lê Hoàng Nam (Tim mạch)", "PGS. TS Vũ Đình Khang (Hô hấp)")
        ));

        allClinics.add(new Clinic(
                "CL-04",
                "Phòng Khám Chuyên Khoa Nhi & Gia Đình Sunshine",
                "Phòng khám tư",
                "142 Nguyễn Thị Thập, P. Bình Thuận, Q.7, TP.HCM",
                "Tất cả các ngày (08:00 - 21:00)",
                "200.000đ - 350.000đ",
                4.8,
                "hospital4",
                Arrays.asList("Nhi tổng hợp", "Hô hấp nhi", "Dinh dưỡng trẻ em", "Tiêm chủng"),
                Arrays.asList("ThS. BS Trần Thị Minh (Nhi khoa)", "BS. CKI Võ Thị Kim Oanh (Dinh dưỡng nhi)")
        ));

        allClinics.add(new Clinic(
                "CL-05",
                "Bệnh Viện Hoàn Mỹ Sài Gòn",
                "Bệnh viện",
                "60-60A Phan Xích Long, P.1, Phú Nhuận, TP.HCM",
                "Thứ 2 - Chủ Nhật (06:30 - 19:00)",
                "180.000đ - 450.000đ",
                4.7,
                "hospital5",
                Arrays.asList("Sản phụ khoa", "Tim mạch", "Tiêu hóa", "Tầm soát ung thư"),
                Arrays.asList("ThS. BS Đỗ Thị Thanh Hương (Nội tim mạch)", "BS. CKII Nguyễn Thu Hà (Sản phụ khoa)")
        ));
    }

    private void filterClinics() {
        filteredClinics.clear();
        for (Clinic c : allClinics) {
            boolean matchFilter = true;
            if (selectedFilter.equals("Bệnh viện")) {
                matchFilter = c.getType().equalsIgnoreCase("Bệnh viện");
            } else if (selectedFilter.equals("Phòng khám tư")) {
                matchFilter = c.getType().equalsIgnoreCase("Phòng khám tư");
            } else if (selectedFilter.equals("Khám theo bác sĩ")) {
                matchFilter = c.getDoctorsAtClinic() != null && !c.getDoctorsAtClinic().isEmpty();
            }

            String allText = (c.getName() + " " + c.getAddress() + " "
                    + TextUtils.join(" ", c.getSpecialties()) + " "
                    + TextUtils.join(" ", c.getDoctorsAtClinic())).toLowerCase();

            boolean matchKeyword = searchKeyword.isEmpty() || allText.contains(searchKeyword);

            if (matchFilter && matchKeyword) {
                filteredClinics.add(c);
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private interface OnClinicClickListener {
        void onSelect(Clinic clinic);
    }

    private static class ClinicAdapter extends RecyclerView.Adapter<ClinicAdapter.ClinicVH> {
        private final List<Clinic> list;
        private final OnClinicClickListener listener;

        ClinicAdapter(List<Clinic> list, OnClinicClickListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ClinicVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            Context ctx = parent.getContext();
            float d = ctx.getResources().getDisplayMetrics().density;
            int primary = ContextCompat.getColor(ctx, R.color.mdc_primary);

            MaterialCardView card = new MaterialCardView(ctx);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins((int) (4 * d), (int) (6 * d), (int) (4 * d), (int) (6 * d));
            card.setLayoutParams(lp);
            card.setCardBackgroundColor(Color.WHITE);
            card.setRadius(16 * d);
            card.setCardElevation(2 * d);

            LinearLayout col = new LinearLayout(ctx);
            col.setOrientation(LinearLayout.VERTICAL);
            int p14 = (int) (14 * d);
            col.setPadding(p14, p14, p14, p14);

            // Dòng trên: Ảnh cơ sở + Tên + Loại hình
            LinearLayout top = new LinearLayout(ctx);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            MaterialCardView imgWrap = new MaterialCardView(ctx);
            imgWrap.setLayoutParams(new LinearLayout.LayoutParams((int) (64 * d), (int) (64 * d)));
            imgWrap.setRadius(12 * d);
            imgWrap.setCardElevation(0);

            ImageView iv = new ImageView(ctx);
            iv.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imgWrap.addView(iv);

            LinearLayout info = new LinearLayout(ctx);
            LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            infoLp.setMargins((int) (12 * d), 0, 0, 0);
            info.setLayoutParams(infoLp);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView tvBadge = new TextView(ctx);
            tvBadge.setTextSize(11f);
            tvBadge.setTypeface(null, Typeface.BOLD);
            tvBadge.setPadding((int) (8 * d), (int) (2 * d), (int) (8 * d), (int) (2 * d));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tvBadge.setLayoutParams(badgeLp);

            TextView tvName = new TextView(ctx);
            tvName.setTextColor(Color.parseColor("#212121"));
            tvName.setTextSize(15f);
            tvName.setTypeface(null, Typeface.BOLD);
            tvName.setPadding(0, (int) (4 * d), 0, (int) (2 * d));

            TextView tvSpec = new TextView(ctx);
            tvSpec.setTextColor(Color.parseColor("#616161"));
            tvSpec.setTextSize(12f);
            tvSpec.setMaxLines(2);

            info.addView(tvBadge);
            info.addView(tvName);
            info.addView(tvSpec);

            top.addView(imgWrap);
            top.addView(info);

            // Địa chỉ & Giờ làm việc
            TextView tvAddr = new TextView(ctx);
            tvAddr.setTextColor(Color.parseColor("#424242"));
            tvAddr.setTextSize(12.5f);
            tvAddr.setPadding(0, (int) (10 * d), 0, (int) (4 * d));

            TextView tvDoctorsCount = new TextView(ctx);
            tvDoctorsCount.setTextColor(primary);
            tvDoctorsCount.setTextSize(12f);
            tvDoctorsCount.setTypeface(null, Typeface.BOLD);

            // Dòng dưới: Giá khám + Nút Đặt lịch
            LinearLayout bottom = new LinearLayout(ctx);
            bottom.setOrientation(LinearLayout.HORIZONTAL);
            bottom.setGravity(Gravity.CENTER_VERTICAL);
            bottom.setPadding(0, (int) (10 * d), 0, 0);

            TextView tvFee = new TextView(ctx);
            tvFee.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            tvFee.setTextColor(Color.parseColor("#D32F2F"));
            tvFee.setTextSize(13f);
            tvFee.setTypeface(null, Typeface.BOLD);

            MaterialButton btnBook = new MaterialButton(ctx);
            btnBook.setText("Đặt Lịch Khám");
            btnBook.setTextSize(12f);
            btnBook.setCornerRadius((int) (18 * d));
            btnBook.setBackgroundColor(primary);
            btnBook.setTextColor(Color.WHITE);

            bottom.addView(tvFee);
            bottom.addView(btnBook);

            col.addView(top);
            col.addView(tvAddr);
            col.addView(tvDoctorsCount);
            col.addView(bottom);
            card.addView(col);

            return new ClinicVH(card, iv, tvBadge, tvName, tvSpec, tvAddr, tvDoctorsCount, tvFee, btnBook);
        }

        @Override
        public void onBindViewHolder(@NonNull ClinicVH h, int position) {
            Clinic c = list.get(position);
            Context ctx = h.itemView.getContext();

            int resId = ctx.getResources().getIdentifier(c.getImageName(), "drawable", ctx.getPackageName());
            h.iv.setImageResource(resId != 0 ? resId : R.drawable.pharmacitynguyentrai);

            h.tvBadge.setText(c.getType().toUpperCase() + " • ⭐ " + c.getRating());
            if (c.getType().equalsIgnoreCase("Bệnh viện")) {
                h.tvBadge.setBackgroundColor(Color.parseColor("#E3F2FD"));
                h.tvBadge.setTextColor(Color.parseColor("#1565C0"));
            } else {
                h.tvBadge.setBackgroundColor(Color.parseColor("#E8F5E9"));
                h.tvBadge.setTextColor(Color.parseColor("#2E7D32"));
            }

            h.tvName.setText(c.getName());
            h.tvSpec.setText("Chuyên khoa: " + TextUtils.join(", ", c.getSpecialties()));
            h.tvAddr.setText("📍 " + c.getAddress() + "\n🕒 " + c.getWorkingHours());
            h.tvDoctorsCount.setText("👨‍⚕️ Có " + c.getDoctorsAtClinic().size() + " bác sĩ chuyên khoa tiếp nhận đặt hẹn tại cơ sở");
            h.tvFee.setText("Phí khám: " + c.getFeeRange());

            View.OnClickListener openDetail = v -> listener.onSelect(c);
            h.itemView.setOnClickListener(openDetail);
            h.btnBook.setOnClickListener(openDetail);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class ClinicVH extends RecyclerView.ViewHolder {
            final ImageView iv;
            final TextView tvBadge, tvName, tvSpec, tvAddr, tvDoctorsCount, tvFee;
            final MaterialButton btnBook;

            ClinicVH(@NonNull View itemView, ImageView iv, TextView tvBadge, TextView tvName, TextView tvSpec,
                     TextView tvAddr, TextView tvDoctorsCount, TextView tvFee, MaterialButton btnBook) {
                super(itemView);
                this.iv = iv;
                this.tvBadge = tvBadge;
                this.tvName = tvName;
                this.tvSpec = tvSpec;
                this.tvAddr = tvAddr;
                this.tvDoctorsCount = tvDoctorsCount;
                this.tvFee = tvFee;
                this.btnBook = btnBook;
            }
        }
    }
}