package com.example.medicare;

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

        // Gán hình ảnh cố định theo ID của từng bài viết
        String id = article.getId() != null ? article.getId() : "";
        switch (id) {
            case "1":
                holder.ivNewsImage.setImageResource(R.drawable.news_10thucpham);
                break;
            case "2":
                holder.ivNewsImage.setImageResource(R.drawable.news_canhbaosotxuathuyet);
                break;
            case "3":
                holder.ivNewsImage.setImageResource(R.drawable.news_loiichcuaviecdibo);
                break;
            default:
                holder.ivNewsImage.setImageResource(R.drawable.news_10thucpham);
                break;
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