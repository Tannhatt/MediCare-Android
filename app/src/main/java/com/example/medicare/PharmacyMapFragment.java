package com.example.medicare;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.io.Serializable;

public class PharmacyMapFragment extends Fragment {

    private static final String ARG_PHARMACY = "pharmacy";
    private Pharmacy selectedPharmacy;

    public static PharmacyMapFragment newInstance(Pharmacy pharmacy) {
        PharmacyMapFragment fragment = new PharmacyMapFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PHARMACY, (Serializable) pharmacy);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pharmacy_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            selectedPharmacy = (Pharmacy) getArguments().getSerializable(ARG_PHARMACY);
        }

        ImageView btnBack = view.findViewById(R.id.btnBackPharmacyMap);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvName = view.findViewById(R.id.tvMapPharmacyName);
        TextView tvAddress = view.findViewById(R.id.tvMapPharmacyAddress);
        TextView tvDistance = view.findViewById(R.id.tvMapDistanceBadge);
        MaterialButton btnCall = view.findViewById(R.id.btnCallPharmacy);
        MaterialButton btnStartNav = view.findViewById(R.id.btnStartNavigation);

        if (selectedPharmacy != null) {
            if (tvName != null) tvName.setText(selectedPharmacy.getName());
            if (tvAddress != null) tvAddress.setText(selectedPharmacy.getAddress());
            if (tvDistance != null) tvDistance.setText("📍 " + selectedPharmacy.getFormattedDistance());

            if (btnCall != null) {
                btnCall.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + selectedPharmacy.getPhone()));
                    startActivity(intent);
                });
            }

            if (btnStartNav != null) {
                btnStartNav.setOnClickListener(v -> openExternalGoogleMapsNavigation(selectedPharmacy.getAddress()));
            }
        } else {
            if (tvName != null) tvName.setText("Nhà thuốc MediCare GPS");
            if (tvAddress != null) tvAddress.setText("Vị trí quầy thuốc gần nhất trong bán kính 1km");
            if (btnStartNav != null) {
                btnStartNav.setOnClickListener(v -> openExternalGoogleMapsNavigation("Nhà thuốc gần đây"));
            }
        }
    }

    private void openExternalGoogleMapsNavigation(String destination) {
        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + Uri.encode(destination));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent webMapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(destination)));
            startActivity(webMapIntent);
        }
    }
}