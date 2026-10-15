package com.example.medicare;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PharmacyListFragment extends Fragment {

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

        RecyclerView rv = view.findViewById(R.id.rvPharmacyList);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));

            // Dữ liệu mẫu các Nhà thuốc & Phòng khám hỗ trợ
            List<Pharmacy> list = new ArrayList<>();
            list.add(new Pharmacy("Nhà thuốc Long Châu - Cơ sở 1", "Sẵn hàng 100% thuốc trong đơn", "Cách bạn 500m • Mở cửa đến 22:00", "1800 6928"));
            list.add(new Pharmacy("Hệ thống Pharmacity", "Sẵn 2/3 loại thuốc", "Cách bạn 1.2 km • Mở cửa 24/7", "1800 6821"));
            list.add(new Pharmacy("Phòng Khám & Nhà Thuốc An Khánh", "Có Bác sĩ tư vấn tại chỗ", "Cách bạn 2.5 km • Đặt lịch tư vấn online", "028 7300 8888"));

            PharmacyAdapter adapter = new PharmacyAdapter(list, pharmacy -> {
                Toast.makeText(requireContext(), "Xem thông tin chi tiết: " + pharmacy.getName(), Toast.LENGTH_SHORT).show();
            });
            rv.setAdapter(adapter);
        }
    }

    // Model nội bộ đơn giản cho Nhà thuốc
    public static class Pharmacy {
        private String name, stockStatus, distance, phone;
        public Pharmacy(String name, String stockStatus, String distance, String phone) {
            this.name = name; this.stockStatus = stockStatus; this.distance = distance; this.phone = phone;
        }
        public String getName() { return name; }
        public String getStockStatus() { return stockStatus; }
        public String getDistance() { return distance; }
        public String getPhone() { return phone; }
    }

    // Adapter nội bộ render danh sách thẻ bọc khung rõ nét
    public static class PharmacyAdapter extends RecyclerView.Adapter<PharmacyAdapter.ViewHolder> {
        private final List<Pharmacy> list;
        private final OnPharmacyClickListener listener;
        public interface OnPharmacyClickListener { void onClick(Pharmacy pharmacy); }

        public PharmacyAdapter(List<Pharmacy> list, OnPharmacyClickListener listener) {
            this.list = list; this.listener = listener;
        }

        @NonNull @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pharmacy, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Pharmacy p = list.get(position);
            holder.tvName.setText("🏥 " + p.getName());
            holder.tvStock.setText("• Tình trạng: " + p.getStockStatus());
            holder.tvDetails.setText("• Vị trí: " + p.getDistance() + "\n• Hotline: " + p.getPhone());

            holder.itemView.setOnClickListener(v -> listener.onClick(p));
        }

        @Override public int getItemCount() { return list != null ? list.size() : 0; }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvStock, tvDetails;
            ViewHolder(@NonNull View v) {
                super(v);
                tvName = v.findViewById(R.id.tvPharmacyName);
                tvStock = v.findViewById(R.id.tvStockStatus);
                tvDetails = v.findViewById(R.id.tvPharmacyDetails);
            }
        }
    }
}