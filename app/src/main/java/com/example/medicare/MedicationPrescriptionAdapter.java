package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class MedicationPrescriptionAdapter extends RecyclerView.Adapter<MedicationPrescriptionAdapter.ViewHolder> {

    public interface OnPrescriptionClickListener {
        void onItemClick(Prescription prescription);
        void onDeleteClick(Prescription prescription, int position);
    }

    private List<Prescription> prescriptionList;
    private final OnPrescriptionClickListener listener;

    public MedicationPrescriptionAdapter(List<Prescription> prescriptionList, OnPrescriptionClickListener listener) {
        this.prescriptionList = prescriptionList;
        this.listener = listener;
    }

    public void updateData(List<Prescription> list) {
        this.prescriptionList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_prescription_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Prescription item = prescriptionList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getDate());
        holder.tvDoctor.setText("Kê đơn: " + item.getDoctorName());

        // Hiện cảnh báo dị ứng nếu phát hiện thuốc trùng với tiền sử dị ứng
        if (item.isAllergyWarning()) {
            holder.tvBadgeAllergy.setVisibility(View.VISIBLE);
        } else {
            holder.tvBadgeAllergy.setVisibility(View.GONE);
        }

        // Bấm vào thẻ -> Xem chi tiết
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));

        // Bấm nút xóa -> Hỏi xác nhận
        holder.btnDelete.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(holder.itemView.getContext())
                    .setTitle("Xóa đơn thuốc")
                    .setMessage("Bạn có chắc chắn muốn xóa " + item.getTitle() + " khỏi tủ đơn thuốc?")
                    .setPositiveButton("Xóa", (dialog, which) -> listener.onDeleteClick(item, position))
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return prescriptionList != null ? prescriptionList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvDoctor, tvBadgeAllergy;
        ImageView btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDoctor = itemView.findViewById(R.id.tvDoctor);
            tvBadgeAllergy = itemView.findViewById(R.id.tvBadgeAllergy);
            btnDelete = itemView.findViewById(R.id.btnDeleteRx);
        }
    }
}