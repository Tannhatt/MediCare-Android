package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.medicare.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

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

        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        if (tvTitle != null && pharmacyName != null) tvTitle.setText(pharmacyName);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.fullMapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        LatLng location = new LatLng(lat, lng);
        googleMap.addMarker(new MarkerOptions().position(location).title(pharmacyName).snippet(pharmacyAddress)).showInfoWindow();
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 16f));
    }
}