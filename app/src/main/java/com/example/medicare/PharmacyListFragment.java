package com.example.medicare;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class PharmacyListFragment extends Fragment {

    private RecyclerView rvPharmacyList;
    private PharmacyAdapter adapter;

    private final List<Pharmacy> allPharmacies = new ArrayList<>();
    private final List<Pharmacy> filteredPharmacies = new ArrayList<>();
    private int selectedChipId = R.id.chipNearest;
    private String pharmacyKeyword = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pharmacy_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackPharmacyList);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rvPharmacyList = view.findViewById(R.id.rvPharmacyList);
        if (rvPharmacyList != null) {
            rvPharmacyList.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        // Nạp dữ liệu vào danh sách gốc và sao chép sang danh sách hiển thị
        initPharmacyData();
        filteredPharmacies.clear();
        filteredPharmacies.addAll(allPharmacies);

        // Truyền filteredPharmacies vào Adapter để cập nhật khi lọc
        adapter = new PharmacyAdapter(filteredPharmacies, pharmacy -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, PharmacyMapFragment.newInstance(pharmacy))
                    .addToBackStack(null)
                    .commit();
        });

        if (rvPharmacyList != null) {
            rvPharmacyList.setAdapter(adapter);
        }

        View fabOpenFullMap = view.findViewById(R.id.fabOpenFullMap);
        if (fabOpenFullMap != null) {
            fabOpenFullMap.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new PharmacyMapFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        // 1. Lắng nghe chọn Chip nhà thuốc
        ChipGroup chipGroupPharmacy = view.findViewById(R.id.chipGroupPharmacy);
        if (chipGroupPharmacy != null) {
            chipGroupPharmacy.setOnCheckedStateChangeListener((group, checkedIds) -> {
                selectedChipId = checkedIds.isEmpty() ? R.id.chipNearest : checkedIds.get(0);
                filterPharmacies();
            });
        }

        // 2. Lắng nghe tìm kiếm tên nhà thuốc hoặc quận/huyện
        EditText edtSearchPharmacy = view.findViewById(R.id.edtSearchPharmacy);
        if (edtSearchPharmacy != null) {
            edtSearchPharmacy.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    pharmacyKeyword = s != null ? s.toString().trim().toLowerCase() : "";
                    filterPharmacies();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void initPharmacyData() {
        allPharmacies.clear();

        // 3 chi nhánh gốc (đã có ảnh thật)
        allPharmacies.add(new Pharmacy("1", "Pharmacity Chi Nhánh Nguyễn Trãi", "456 Nguyễn Trãi, Q.5, TP.HCM", 10.7580, 106.6750, 0.4, "08:00 - 22:00", "1800 6821", "Có dược sĩ tư vấn"));
        allPharmacies.add(new Pharmacy("2", "Nhà Thuốc FPT Long Châu Lê Văn Sỹ", "123 Lê Văn Sỹ, Q.3, TP.HCM", 10.7875, 106.6765, 0.8, "Mở cửa 24/7", "1800 6928", "Mở cửa 24/7 • Đủ thuốc kê đơn"));
        allPharmacies.add(new Pharmacy("3", "Nhà Thuốc An Khang CMT8", "789 Cách Mạng Tháng 8, Q.10, TP.HCM", 10.7800, 106.6690, 1.2, "07:00 - 21:30", "1900 1572", "Tư vấn tận tâm"));

        // 5 chi nhánh mở rộng (tên ảnh tạm: pharmacity_quan1, longchau_quan7, ankhang_binhthanh, pharmacity_tanbinh, longchau_thuduc)
        allPharmacies.add(new Pharmacy("4", "Pharmacity Hai Bà Trưng (24/7)", "215 Hai Bà Trưng, Q.1, TP.HCM", 10.7865, 106.6930, 1.5, "Mở cửa 24/7", "1800 6821", "Mở cửa 24/7 • Giao thuốc 30p"));
        allPharmacies.add(new Pharmacy("5", "Nhà Thuốc FPT Long Châu Nguyễn Thị Thập", "340 Nguyễn Thị Thập, Q.7, TP.HCM", 10.7380, 106.7120, 2.3, "06:30 - 22:30", "1800 6928", "Đủ thuốc đặc trị & TPCN"));
        allPharmacies.add(new Pharmacy("6", "Nhà Thuốc An Khang Xô Viết Nghệ Tĩnh", "182 Xô Viết Nghệ Tĩnh, Bình Thạnh, TP.HCM", 10.8015, 106.7110, 2.8, "07:00 - 22:00", "1900 1572", "Đo huyết áp miễn phí"));
        allPharmacies.add(new Pharmacy("7", "Pharmacity Cộng Hòa", "412 Cộng Hòa, Tân Bình, TP.HCM", 10.8020, 106.6480, 3.4, "07:00 - 23:00", "1800 6821", "Có dược sĩ tư vấn"));
        allPharmacies.add(new Pharmacy("8", "Nhà Thuốc FPT Long Châu Võ Văn Ngân (24/7)", "156 Võ Văn Ngân, TP. Thủ Đức, TP.HCM", 10.8505, 106.7620, 4.9, "Mở cửa 24/7", "1800 6928", "Mở cửa 24/7 • Đủ thuốc kê đơn"));
    }

    private void filterPharmacies() {
        filteredPharmacies.clear();

        for (Pharmacy p : allPharmacies) {
            String name = p.getName() != null ? p.getName().toLowerCase() : "";
            String address = p.getAddress() != null ? p.getAddress().toLowerCase() : "";
            String info = p.getDoctorOrStock() != null ? p.getDoctorOrStock().toLowerCase() : "";

            boolean matchChip = true;
            if (selectedChipId == R.id.chipOpen247) {
                matchChip = info.contains("24/7") || name.contains("24/7");
            } else if (selectedChipId == R.id.chipPharmacity) {
                matchChip = name.contains("pharmacity");
            } else if (selectedChipId == R.id.chipLongChau) {
                matchChip = name.contains("long châu");
            }

            boolean matchKeyword = pharmacyKeyword.isEmpty()
                    || name.contains(pharmacyKeyword)
                    || address.contains(pharmacyKeyword);

            if (matchChip && matchKeyword) {
                filteredPharmacies.add(p);
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
}