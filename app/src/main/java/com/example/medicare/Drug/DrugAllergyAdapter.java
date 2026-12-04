package com.example.medicare.Drug;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;

import java.util.List;

public class DrugAllergyAdapter extends RecyclerView.Adapter<DrugAllergyAdapter.ViewHolder> {

    public interface OnAllergyDeleteListener {
        void onDelete(int position);
    }

    private final List<DrugAllergy> allergyList;
    private final OnAllergyDeleteListener deleteListener;

    public DrugAllergyAdapter(List<DrugAllergy> allergyList, OnAllergyDeleteListener listener) {
        this.allergyList = allergyList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_drug_allergy, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DrugAllergy item = allergyList.get(position);
        holder.tvDrugName.setText(item.getDrugName());
        holder.tvReaction.setText(holder.itemView.getContext()
                .getString(R.string.label_reaction_format, item.getReaction()));
        holder.tvSeverityBadge.setText(holder.itemView.getContext()
                .getString(R.string.label_severity_format, item.getSeverity()));

        holder.btnRemove.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return allergyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDrugName, tvReaction, tvSeverityBadge;
        ImageButton btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDrugName = itemView.findViewById(R.id.tvDrugName);
            tvReaction = itemView.findViewById(R.id.tvReaction);
            tvSeverityBadge = itemView.findViewById(R.id.tvSeverityBadge);
            btnRemove = itemView.findViewById(R.id.btnRemoveAllergy);
        }
    }
}