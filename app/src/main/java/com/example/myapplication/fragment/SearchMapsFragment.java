package com.example.myapplication.fragment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.MedicineAdapter;
import com.example.myapplication.model.Medicine;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;

public class SearchMapsFragment extends Fragment implements OnMapReadyCallback {

    private RecyclerView rvMedicines;
    private MedicineAdapter medicineAdapter;
    private List<Medicine> medicineList;
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_maps, container, false);

        rvMedicines = view.findViewById(R.id.rvMedicines);
        SearchView searchView = view.findViewById(R.id.searchViewMedicine);

        initMedicineData();
        medicineAdapter = new MedicineAdapter(medicineList);
        rvMedicines.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMedicines.setAdapter(medicineAdapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                medicineAdapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                medicineAdapter.getFilter().filter(newText);
                return false;
            }
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    private void initMedicineData() {
        medicineList = new ArrayList<>();
        medicineList.add(new Medicine("Paracetamol 500mg", "Giảm đau, hạ sốt", "1-2 viên/lần"));
        medicineList.add(new Medicine("Ibuprofen 400mg", "Kháng viêm, giảm đau nhức", "1 viên sau ăn"));
        medicineList.add(new Medicine("Berberin", "Điều trị tiêu chảy, nhiễm trùng ruột", "2-4 viên/lần"));
        medicineList.add(new Medicine("Amoxicillin 500mg", "Kháng sinh điều trị nhiễm khuẩn", "Uống theo chỉ định"));
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        getCurrentUserLocation();
    }

    private void getCurrentUserLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            return;
        }

        mMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 14f));

                // Đánh dấu các nhà thuốc xung quanh mẫu
                mMap.addMarker(new MarkerOptions().position(new LatLng(userLatLng.latitude + 0.003, userLatLng.longitude + 0.002)).title("Nhà thuốc Pharmacity"));
                mMap.addMarker(new MarkerOptions().position(new LatLng(userLatLng.latitude - 0.002, userLatLng.longitude - 0.003)).title("Nhà thuốc Long Châu"));
            }
        });
    }
}