package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Medicine;

import java.util.ArrayList;
import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> implements Filterable {
    private List<Medicine> medicineList;
    private List<Medicine> medicineListFull;

    public MedicineAdapter(List<Medicine> medicineList) {
        this.medicineList = medicineList;
        this.medicineListFull = new ArrayList<>(medicineList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        holder.tvName.setText(medicine.getName());
        holder.tvUsage.setText("Công dụng: " + medicine.getUsage());
        holder.tvDosage.setText("Liều dùng: " + medicine.getDosage());
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    @Override
    public Filter getFilter() {
        return medicineFilter;
    }

    private final Filter medicineFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Medicine> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(medicineListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Medicine item : medicineListFull) {
                    if (item.getName().toLowerCase().contains(filterPattern) ||
                            item.getUsage().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            medicineList.clear();
            medicineList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvUsage, tvDosage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMedicineName);
            tvUsage = itemView.findViewById(R.id.tvMedicineUsage);
            tvDosage = itemView.findViewById(R.id.tvMedicineDosage);
        }
    }
}