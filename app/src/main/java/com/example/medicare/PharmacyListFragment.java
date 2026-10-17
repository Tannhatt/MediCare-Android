package com.example.medicare;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PharmacyListFragment extends Fragment {

    private RecyclerView rv;
    private PharmacyAdapter adapter;
    private List<Pharmacy> pharmacyList;
    private FusedLocationProviderClient fusedLocationClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pharmacy_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackPharmacy);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rv = view.findViewById(R.id.rvPharmacyList);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        initPharmacyData();
        setupAdapterAndLocation();
    }

    private void initPharmacyData() {
        pharmacyList = new ArrayList<>();
        // Tọa độ mẫu tại TP.HCM
        pharmacyList.add(new Pharmacy("Nhà thuốc Long Châu - Cơ sở 1", "123 Quận 1, TP.HCM", "Sẵn hàng 100% thuốc trong đơn", "1800 6928", 10.7769, 106.7009));
        pharmacyList.add(new Pharmacy("Hệ thống Pharmacity", "456 Quận 3, TP.HCM", "Mở cửa 24/7 • Sẵn 2/3 loại thuốc", "1800 6821", 10.7821, 106.6912));
        pharmacyList.add(new Pharmacy("Phòng Khám & Nhà Thuốc An Khánh", "789 TP. Thủ Đức", "BS. Nguyễn Văn A trực tư vấn", "028 7300 8888", 10.8012, 106.7423));
    }

    private void setupAdapterAndLocation() {
        adapter = new PharmacyAdapter(pharmacyList, pharmacy -> {
            // CHUYỂN SANG MÀN HÌNH BẢN ĐỒ FULL SCREEN
            PharmacyMapFragment mapFragment = PharmacyMapFragment.newInstance(
                    pharmacy.getName(),
                    pharmacy.getAddress(),
                    pharmacy.getLatitude(),
                    pharmacy.getLongitude()
            );

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, mapFragment)
                    .addToBackStack(null)
                    .commit();
        });

        rv.setAdapter(adapter);
        calculateAndSortDistances();
    }

    private void calculateAndSortDistances() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                float[] results = new float[1];
                for (Pharmacy p : pharmacyList) {
                    Location.distanceBetween(location.getLatitude(), location.getLongitude(), p.getLatitude(), p.getLongitude(), results);
                    p.setDistanceInMeters(results[0]);
                }

                // THUẬT TOÁN AUTOMATIC SORT: Sắp xếp danh sách theo khoảng cách tăng dần
                Collections.sort(pharmacyList, (p1, p2) -> Float.compare(p1.getDistanceInMeters(), p2.getDistanceInMeters()));
                adapter.notifyDataSetChanged();
            }
        });
    }
}