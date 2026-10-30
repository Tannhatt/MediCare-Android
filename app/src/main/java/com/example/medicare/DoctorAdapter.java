package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private List<Doctor> doctorList;
    private OnDoctorBookClickListener listener;

    public interface OnDoctorBookClickListener {
        void onBookClick(Doctor doctor);
    }

    public DoctorAdapter(List<Doctor> doctorList, OnDoctorBookClickListener listener) {
        this.doctorList = doctorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_doctor_card, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        Doctor doctor = doctorList.get(position);

        holder.tvDoctorName.setText(doctor.getName());
        holder.tvDoctorSpecialty.setText("Chuyên khoa: " + doctor.getSpecialty());
        holder.tvDoctorHospital.setText("🏥 " + doctor.getHospital());
        holder.tvDoctorRating.setText("⭐ " + doctor.getRating());
        holder.tvDoctorPrice.setText(doctor.getPrice());

        holder.btnBookDoctor.setOnClickListener(v -> listener.onBookClick(doctor));
    }

    @Override
    public int getItemCount() {
        return doctorList != null ? doctorList.size() : 0;
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDoctorName, tvDoctorSpecialty, tvDoctorHospital, tvDoctorRating, tvDoctorPrice;
        MaterialButton btnBookDoctor;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDoctorName = itemView.findViewById(R.id.tvDoctorName);
            tvDoctorSpecialty = itemView.findViewById(R.id.tvDoctorSpecialty);
            tvDoctorHospital = itemView.findViewById(R.id.tvDoctorHospital);
            tvDoctorRating = itemView.findViewById(R.id.tvDoctorRating);
            tvDoctorPrice = itemView.findViewById(R.id.tvDoctorPrice);
            btnBookDoctor = itemView.findViewById(R.id.btnBookDoctor);
        }
    }
}