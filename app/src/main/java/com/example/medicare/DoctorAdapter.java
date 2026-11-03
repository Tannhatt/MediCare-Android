package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private List<Doctor> doctorList;
    private OnDoctorClickListener listener;

    public interface OnDoctorClickListener {
        void onDoctorClick(Doctor doctor);
    }

    public DoctorAdapter(List<Doctor> doctorList, OnDoctorClickListener listener) {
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

        if (holder.tvDoctorName != null) holder.tvDoctorName.setText(doctor.getName());
        if (holder.tvDoctorSpecialty != null) holder.tvDoctorSpecialty.setText("Chuyên khoa: " + doctor.getSpecialty());
        if (holder.tvDoctorHospital != null) holder.tvDoctorHospital.setText("🏥 " + doctor.getHospital());
        if (holder.tvDoctorRating != null) holder.tvDoctorRating.setText("⭐ " + doctor.getRating() + " (120 đánh giá)");
        if (holder.tvDoctorPrice != null) holder.tvDoctorPrice.setText(doctor.getPrice());

        // BẮT SỰ KIỆN CLICK CHO CẢ THẺ VÀ NÚT ĐẶT LỊCH
        View.OnClickListener clickListener = v -> {
            if (listener != null) listener.onDoctorClick(doctor);
        };

        holder.itemView.setOnClickListener(clickListener);
        if (holder.btnBookDoctor != null) holder.btnBookDoctor.setOnClickListener(clickListener);
    }

    @Override
    public int getItemCount() {
        return doctorList != null ? doctorList.size() : 0;
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        TextView tvDoctorName, tvDoctorSpecialty, tvDoctorHospital, tvDoctorRating, tvDoctorPrice;
        Button btnBookDoctor;

        public DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ đúng ID từ item_doctor_card.xml
            tvDoctorName = itemView.findViewById(R.id.tvDoctorNameCard);
            tvDoctorSpecialty = itemView.findViewById(R.id.tvDoctorSpecialtyCard);
            tvDoctorHospital = itemView.findViewById(R.id.tvDoctorHospitalCard);
            tvDoctorRating = itemView.findViewById(R.id.tvDoctorRating);
            tvDoctorPrice = itemView.findViewById(R.id.tvDoctorPrice);
            btnBookDoctor = itemView.findViewById(R.id.btnBookDoctorNow);
        }
    }
}