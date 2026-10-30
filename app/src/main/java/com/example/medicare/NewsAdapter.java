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

    private List<NewsArticle> newsList;
    private OnNewsClickListener listener;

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
        holder.tvNewsIcon.setText(article.getIconEmoji());
        holder.tvNewsTitle.setText(article.getTitle());
        holder.tvNewsSummary.setText(article.getSummary());

        if (article.isSaved()) {
            holder.btnBookmarkNews.setColorFilter(Color.parseColor("#FFC107")); // Vàng ngôi sao
        } else {
            holder.btnBookmarkNews.setColorFilter(Color.parseColor("#BDBDBD")); // Xám
        }

        holder.itemView.setOnClickListener(v -> listener.onNewsClick(article));
        holder.btnBookmarkNews.setOnClickListener(v -> listener.onBookmarkClick(article, position));
    }

    @Override
    public int getItemCount() {
        return newsList != null ? newsList.size() : 0;
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView tvNewsCategory, tvNewsDate, tvNewsIcon, tvNewsTitle, tvNewsSummary;
        ImageView btnBookmarkNews;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNewsCategory = itemView.findViewById(R.id.tvNewsCategory);
            tvNewsDate = itemView.findViewById(R.id.tvNewsDate);
            tvNewsIcon = itemView.findViewById(R.id.tvNewsIcon);
            tvNewsTitle = itemView.findViewById(R.id.tvNewsTitle);
            tvNewsSummary = itemView.findViewById(R.id.tvNewsSummary);
            btnBookmarkNews = itemView.findViewById(R.id.btnBookmarkNews);
        }
    }
}