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
    private OnMedicationCheckedChangeListener onCheckedChangeListener;

    public interface OnMedicationCheckedChangeListener {
        void onCheckChanged(Medication medication, boolean isChecked, int position);
    }

    public MedicationAdapter() {
        super();
    }

    public void setOnCheckedChangeListener(OnMedicationCheckedChangeListener listener) {
        this.onCheckedChangeListener = listener;
    }

    public void setMedications(List<Medication> medications) {
        this.medicationList = medications;
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < medicationList.size()) {
            medicationList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, medicationList.size());
        }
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

        holder.cbTaken.setOnCheckedChangeListener(null);
        holder.cbTaken.setChecked(currentMed.isTaken);

        holder.cbTaken.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentMed.isTaken = isChecked;
            if (onCheckedChangeListener != null) {
                onCheckedChangeListener.onCheckChanged(currentMed, isChecked, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return medicationList.size();
    }

    class MedicationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvDosage, tvTime;
        private CheckBox cbTaken;

        public MedicationViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDosage = itemView.findViewById(R.id.tvDosage);
            tvTime = itemView.findViewById(R.id.tvTime);
            cbTaken = itemView.findViewById(R.id.cbTaken);
        }
    }
}