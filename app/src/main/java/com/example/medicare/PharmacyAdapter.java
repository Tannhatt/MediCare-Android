package com.example.medicare;

import android.content.Context;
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
        holder.tvAddressDistance.setText("📍 " + p.getAddress() + "\n• Cách bạn " + p.getDistance() + " km");
        holder.tvDoctorOrStock.setText("👨‍⚕️ " + p.getDoctorOrStock());
        holder.tvPhone.setText("📞 Hotline: " + p.getPhone());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(p);
            }
        });

        // Ánh xạ tên file ảnh tương ứng từng chi nhánh (tự dùng ảnh mặc định nếu chưa dán file mới)
        Context context = holder.itemView.getContext();
        String id = p.getId() != null ? p.getId() : "";
        String imageName;
        int fallbackRes;

        switch (id) {
            case "1":
                imageName = "pharmacitynguyentrai";
                fallbackRes = R.drawable.pharmacitynguyentrai;
                break;
            case "2":
                imageName = "pharmacityfptllonglhau";
                fallbackRes = R.drawable.pharmacityfptllonglhau;
                break;
            case "3":
                imageName = "nhathuocankhang";
                fallbackRes = R.drawable.nhathuocankhang;
                break;
            case "4":
                imageName = "pharmacity_quan1";
                fallbackRes = R.drawable.pharmacitynguyentrai;
                break;
            case "5":
                imageName = "longchau_quan7";
                fallbackRes = R.drawable.pharmacityfptllonglhau;
                break;
            case "6":
                imageName = "ankhang_binhthanh";
                fallbackRes = R.drawable.nhathuocankhang;
                break;
            case "7":
                imageName = "pharmacity_tanbinh";
                fallbackRes = R.drawable.pharmacitynguyentrai;
                break;
            case "8":
                imageName = "longchau_thuduc";
                fallbackRes = R.drawable.pharmacityfptllonglhau;
                break;
            default:
                imageName = "";
                fallbackRes = R.drawable.pharmacitynguyentrai;
                break;
        }

        int resId = !imageName.isEmpty()
                ? context.getResources().getIdentifier(imageName, "drawable", context.getPackageName())
                : 0;

        holder.ivPharmacyImage.setImageResource(resId != 0 ? resId : fallbackRes);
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