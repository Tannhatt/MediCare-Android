package com.example.medicare;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private final List<NewsArticle> newsList;
    private final OnNewsClickListener listener;

    public interface OnNewsClickListener {
        void onNewsClick(NewsArticle article);
        void onBookmarkClick(NewsArticle article, int position);
    }

    public NewsAdapter(List<NewsArticle> newsList, OnNewsClickListener listener) {
        this.newsList = newsList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_news_card, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        NewsArticle article = newsList.get(position);

        holder.tvNewsCategory.setText(article.getCategory().toUpperCase());
        holder.tvNewsDate.setText(article.getDate() + " • " + article.getReadTime());
        holder.tvNewsTitle.setText(article.getTitle());
        holder.tvNewsSummary.setText(article.getSummary());

        // Tự động nạp ảnh theo tên file trong article.getIconEmoji()
        Context context = holder.itemView.getContext();
        String imgName = article.getIconEmoji();
        int resId = 0;
        if (imgName != null && !imgName.isEmpty()) {
            resId = context.getResources().getIdentifier(imgName, "drawable", context.getPackageName());
        }

        if (resId != 0) {
            holder.ivNewsImage.setImageResource(resId);
        } else {
            // Ảnh dự phòng nếu bạn chưa kịp dán file .png mới vào drawable
            holder.ivNewsImage.setImageResource(R.drawable.news_10thucpham);
        }

        if (article.isSaved()) {
            holder.btnBookmarkNews.setColorFilter(Color.parseColor("#FFC107"));
        } else {
            holder.btnBookmarkNews.setColorFilter(Color.parseColor("#BDBDBD"));
        }

        holder.itemView.setOnClickListener(v -> listener.onNewsClick(article));
        holder.btnBookmarkNews.setOnClickListener(v -> listener.onBookmarkClick(article, position));
    }

    @Override
    public int getItemCount() {
        return newsList != null ? newsList.size() : 0;
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView tvNewsCategory, tvNewsDate, tvNewsTitle, tvNewsSummary;
        ImageView ivNewsImage, btnBookmarkNews;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNewsCategory = itemView.findViewById(R.id.tvNewsCategory);
            tvNewsDate = itemView.findViewById(R.id.tvNewsDate);
            ivNewsImage = itemView.findViewById(R.id.ivNewsImage);
            tvNewsTitle = itemView.findViewById(R.id.tvNewsTitle);
            tvNewsSummary = itemView.findViewById(R.id.tvNewsSummary);
            btnBookmarkNews = itemView.findViewById(R.id.btnBookmarkNews);
        }
    }
}