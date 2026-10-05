package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class MedicationAdapter extends RecyclerView.Adapter<MedicationAdapter.MedicationViewHolder> {

    private List<Medication> medicationList = new ArrayList<>();

    // Cập nhật lại danh sách thuốc khi Database có thay đổi
    public void setMedications(List<Medication> medications) {
        this.medicationList = medications;
        notifyDataSetChanged(); // Báo cho giao diện biết để vẽ lại
    }

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Nạp khuôn giao diện item_medication.xml
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medication, parent, false);
        return new MedicationViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        // Lấy thuốc hiện tại ra
        Medication currentMed = medicationList.get(position);

        // Đổ dữ liệu vào các thẻ TextView
        holder.tvName.setText(currentMed.name);
        holder.tvDosage.setText("💊 " + currentMed.dosage);
        holder.tvTime.setText(currentMed.time);
        holder.cbTaken.setChecked(currentMed.isTaken);

        // Xử lý sự kiện khi bấm vào checkbox (Sau này sẽ gọi DB để update)
        holder.cbTaken.setOnCheckedChangeListener((buttonView, isChecked) -> {
            currentMed.isTaken = isChecked;
            // TODO: Bắn sự kiện ra MainActivity để update xuống Room Database
        });
    }

    @Override
    public int getItemCount() {
        return medicationList.size();
    }

    // Lớp nội bộ để "bắt" các thành phần giao diện trong item_medication.xml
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
}