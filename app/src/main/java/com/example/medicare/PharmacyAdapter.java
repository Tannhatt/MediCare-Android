package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PharmacyAdapter extends RecyclerView.Adapter<PharmacyAdapter.ViewHolder> {
    private final List<Pharmacy> list;
    private final OnPharmacyClickListener listener;

    public interface OnPharmacyClickListener {
        void onClick(Pharmacy pharmacy);
    }

    public PharmacyAdapter(List<Pharmacy> list, OnPharmacyClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pharmacy_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pharmacy p = list.get(position);

        holder.tvName.setText("🏥 " + p.getName());
        holder.tvAddressDistance.setText("📍 " + p.getAddress() + "\n• ");
        holder.tvDoctorOrStock.setText("👨‍⚕️ " + p.getDoctorOrStock());
        holder.tvPhone.setText("📞 Hotline: " + p.getPhone());

        // FIX LỖI CLICK: Đảm bảo toàn bộ thẻ Card bấm được
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(p);
            }
        });

        String nameLower = p.getName() != null ? p.getName().toLowerCase() : "";

        if (nameLower.contains("nguyễn trãi")) {
            holder.ivPharmacyImage.setImageResource(R.drawable.pharmacitynguyentrai);
        } else if (nameLower.contains("long châu")) {
            holder.ivPharmacyImage.setImageResource(R.drawable.pharmacityfptllonglhau);
        } else if (nameLower.contains("an khang")) {
            holder.ivPharmacyImage.setImageResource(R.drawable.nhathuocankhang);
        } else {
            holder.ivPharmacyImage.setImageResource(R.drawable.pharmacitynguyentrai);
        }
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddressDistance, tvDoctorOrStock, tvPhone;
        ImageView ivPharmacyImage;

        ViewHolder(@NonNull View v) {
            super(v);
            ivPharmacyImage = v.findViewById(R.id.ivPharmacyImage);

            tvName = v.findViewById(R.id.tvPharmacyName);
            tvAddressDistance = v.findViewById(R.id.tvPharmacyAddressDistance);
            tvDoctorOrStock = v.findViewById(R.id.tvPharmacyDoctorOrStock);
            tvPhone = v.findViewById(R.id.tvPharmacyPhone);
        }
    }
}