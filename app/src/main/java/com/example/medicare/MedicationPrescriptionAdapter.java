package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MedicationPrescriptionAdapter extends RecyclerView.Adapter<MedicationPrescriptionAdapter.ViewHolder> {

    private List<Prescription> prescriptionList = new ArrayList<>();
    private OnPrescriptionClickListener listener;

    public interface OnPrescriptionClickListener {
        void onItemClick(Prescription item);
        void onDeleteClick(Prescription item, int position);
    }

    public MedicationPrescriptionAdapter(List<Prescription> list, OnPrescriptionClickListener listener) {
        this.prescriptionList = list != null ? list : new ArrayList<>();
        this.listener = listener;
    }

    public void setPrescriptions(List<Prescription> list) {
        this.prescriptionList = list != null ? list : new ArrayList<>();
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

        if (holder.tvTitle != null) {
            String title = item.getTitle() != null ? item.getTitle() : "Đơn thuốc";
            holder.tvTitle.setText(title);
        }
        if (holder.tvDate != null) {
            String date = item.getDate() != null ? item.getDate() : "";
            holder.tvDate.setText("🗓 " + date);
        }
        if (holder.tvBadgeAllergy != null) {
            if (item.hasAllergyWarning()) { // Sử dụng hasAllergyWarning()
                holder.tvBadgeAllergy.setVisibility(View.VISIBLE);
            } else {
                holder.tvBadgeAllergy.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });

        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(item, holder.getAdapterPosition());
            });
        }
    }

    @Override
    public int getItemCount() {
        return prescriptionList != null ? prescriptionList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate, tvDoctor, tvBadgeAllergy;
        ImageView btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvDoctor = itemView.findViewById(R.id.tvDoctor);
            tvBadgeAllergy = itemView.findViewById(R.id.tvBadgeAllergy);
            btnDelete = itemView.findViewById(R.id.btnDeleteRx);
        }
    }
}