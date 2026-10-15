package com.example.medicare.Disease;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;

import java.util.List;

public class DiseaseSearchAdapter extends RecyclerView.Adapter<DiseaseSearchAdapter.ViewHolder> {

    public interface OnDiseaseClickListener {
        void onDiseaseClick(Disease disease);
    }

    private List<Disease> diseaseList;
    private final OnDiseaseClickListener listener;

    public DiseaseSearchAdapter(List<Disease> diseaseList, OnDiseaseClickListener listener) {
        this.diseaseList = diseaseList;
        this.listener = listener;
    }

    public void updateList(List<Disease> newList) {
        this.diseaseList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Disease disease = diseaseList.get(position);
        holder.text1.setText("🔍 " + disease.getName());
        holder.text1.setTextSize(16);
        holder.text1.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.mdc_primary));

        holder.text2.setText("Triệu chứng: " + disease.getSearchKeywords());
        holder.text2.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.mdc_text_body));

        holder.itemView.setOnClickListener(v -> listener.onDiseaseClick(disease));
    }

    @Override
    public int getItemCount() {
        return diseaseList != null ? diseaseList.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}