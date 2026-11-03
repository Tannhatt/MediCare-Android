package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PharmacyListFragment extends Fragment {

    private RecyclerView rvPharmacyList;
    private PharmacyAdapter adapter;
    private List<Pharmacy> pharmacyList = new ArrayList<>();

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

        initPharmacyData();

        adapter = new PharmacyAdapter(pharmacyList, pharmacy -> {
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
    }

    private void initPharmacyData() {
        pharmacyList.clear();
        pharmacyList.add(new Pharmacy("1", "Pharmacity Chi Nhánh Nguyễn Trãi", "456 Nguyễn Trãi, Q.5, TP.HCM", 10.7580, 106.6750, 0.4, "08:00 - 22:00", "1800 6821", "Có dược sĩ tư vấn"));
        pharmacyList.add(new Pharmacy("2", "Nhà Thuốc FPT Long Châu", "123 Lê Văn Sỹ, Q.3, TP.HCM", 10.7875, 106.6765, 0.8, "Mở cửa 24/7", "1800 6928", "Đủ thuốc kê đơn"));
        pharmacyList.add(new Pharmacy("3", "Nhà Thuốc An Khang", "789 Cách Mạng Tháng 8, Q.10, TP.HCM", 10.7800, 106.6690, 1.2, "07:00 - 21:30", "1900 1572", "Tư vấn tận tâm"));
    }
}