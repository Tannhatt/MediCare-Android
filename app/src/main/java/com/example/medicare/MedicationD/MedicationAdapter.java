package com.example.medicare.MedicationD;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;

import java.util.ArrayList;
import java.util.List;

public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder> {

    private List<Medication> medicationList = new ArrayList<>();

    public MedicationAdapter() {
        super();
    }

    public void setMedications(List<Medication> medications) {
        this.medicationList = medications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medication, parent, false);
        return new MedicationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        Medication currentMed = medicationList.get(position);

        holder.tvName.setText(currentMed.name);
        holder.tvDosage.setText("💊 " + currentMed.dosage);
        holder.tvTime.setText(currentMed.time);

        // FIX LỖI TRÁO CHECKBOX KHI CUỘN RECYCLERVIEW
        holder.cbTaken.setOnCheckedChangeListener(null);
        holder.cbTaken.setChecked(currentMed.isTaken);

        holder.cbTaken.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentMed.isTaken = isChecked;
        });
    }

    @Override
    public int getItemCount() {
        return medicationList.size();
    }

    class MedicationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName;
        private TextView tvDosage;
        private TextView tvTime;
        private CheckBox cbTaken;

        public MedicationViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDosage = itemView.findViewById(R.id.tvDosage);
            tvTime = itemView.findViewById(R.id.tvTime);
            cbTaken = itemView.findViewById(R.id.cbTaken);
        }
    }

    public void filterList(List<Medication> filteredList) {
        this.medicationList = filteredList;
        notifyDataSetChanged();
    }
}