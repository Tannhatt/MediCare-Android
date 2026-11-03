package com.example.medicare.SOSTips;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medicare.R;

import java.util.ArrayList;
import java.util.List;

public class TipAdapter extends RecyclerView.Adapter<TipAdapter.TipViewHolder> {

    private List<Tip> tipList;
    private OnTipClickListener listener;

    public interface OnTipClickListener {
        void onTipClick(Tip tip);
    }

    public TipAdapter(List<Tip> tipList, OnTipClickListener listener) {
        this.tipList = tipList != null ? tipList : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public TipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tip_card, parent, false);
        return new TipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TipViewHolder holder, int position) {
        Tip tip = tipList.get(position);

        if (holder.tvIcon != null) holder.tvIcon.setText(tip.getIcon() != null ? tip.getIcon() : "🚑");
        if (holder.tvTitle != null) holder.tvTitle.setText(tip.getTitle());
        if (holder.tvCategory != null) holder.tvCategory.setText(tip.getCategory());
        if (holder.tvSummary != null) holder.tvSummary.setText(tip.getSummary());
        if (holder.tvReadTime != null) holder.tvReadTime.setText("⏱ " + tip.getReadTime());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTipClick(tip);
        });
    }

    @Override
    public int getItemCount() {
        return tipList != null ? tipList.size() : 0;
    }

    static class TipViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvCategory, tvSummary, tvReadTime;

        public TipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvTipIcon);
            tvTitle = itemView.findViewById(R.id.tvTipTitle);
            tvCategory = itemView.findViewById(R.id.tvTipCategory);
            tvSummary = itemView.findViewById(R.id.tvTipSummary);
            tvReadTime = itemView.findViewById(R.id.tvTipReadTime);
        }
    }
}