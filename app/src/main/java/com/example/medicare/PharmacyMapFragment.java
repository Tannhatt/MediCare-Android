package com.example.medicare;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;

public class PharmacyMapFragment extends Fragment implements OnMapReadyCallback {

    private String pharmacyName, pharmacyAddress;
    private double lat, lng;

    public static PharmacyMapFragment newInstance(String name, String address, double lat, double lng) {
        PharmacyMapFragment fragment = new PharmacyMapFragment();
        Bundle args = new Bundle();
        args.putString("name", name);
        args.putString("address", address);
        args.putDouble("lat", lat);
        args.putDouble("lng", lng);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pharmacyName = getArguments().getString("name");
            pharmacyAddress = getArguments().getString("address");
            lat = getArguments().getDouble("lat");
            lng = getArguments().getDouble("lng");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pharmacy_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackMap);
        TextView tvTitle = view.findViewById(R.id.tvMapTitle);
        MaterialButton btnDirections = view.findViewById(R.id.btnDirections);

        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        if (tvTitle != null && pharmacyName != null) tvTitle.setText(pharmacyName);

        // Nút bấm mở ứng dụng Google Maps ngoài để chỉ đường giọng nói GPS
        if (btnDirections != null) {
            btnDirections.setOnClickListener(v -> openExternalGoogleMapsNavigation());
        }

        // Tích hợp Google Maps trực tiếp trong Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.fullMapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        LatLng location = new LatLng(lat, lng);

        // Tùy chỉnh hiển thị Bản đồ nhúng trong app
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);

        // Cắm Marker hiển thị Tên & Địa chỉ nhà thuốc
        googleMap.addMarker(new MarkerOptions()
                        .position(location)
                        .title(pharmacyName)
                        .snippet(pharmacyAddress))
                .showInfoWindow();

        // Di chuyển camera phóng to vị trí nhà thuốc (Zoom level 16.5f)
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16.5f));
    }

    private void openExternalGoogleMapsNavigation() {
        try {
            Uri gmmIntentUri = Uri.parse("google.navigation:q=" + lat + "," + lng + "&mode=d");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback nếu máy không cài app Google Maps
                Uri webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + lat + "," + lng);
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            }
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Không thể mở chỉ đường!", Toast.LENGTH_SHORT).show();
        }
    }
}