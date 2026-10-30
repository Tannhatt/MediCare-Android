package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
        holder.tvAddressDistance.setText("📍 " + p.getAddress() + "\n• " + p.getFormattedDistance());
        holder.tvDoctorOrStock.setText("👨‍⚕️ " + p.getDoctorOrStock());
        holder.tvPhone.setText("📞 Hotline: " + p.getPhone());

        // FIX LỖI CLICK: Đảm bảo toàn bộ thẻ Card bấm được
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(p);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddressDistance, tvDoctorOrStock, tvPhone;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvPharmacyName);
            tvAddressDistance = v.findViewById(R.id.tvPharmacyAddressDistance);
            tvDoctorOrStock = v.findViewById(R.id.tvPharmacyDoctorOrStock);
            tvPhone = v.findViewById(R.id.tvPharmacyPhone);
        }
    }
}