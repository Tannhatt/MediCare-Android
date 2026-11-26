package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class NewsDetailFragment extends Fragment {

    private static final String ARG_ARTICLE = "article";

    public static NewsDetailFragment newInstance(NewsArticle article) {
        NewsDetailFragment fragment = new NewsDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ARTICLE, article);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_news_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackNewsDetail);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvCategory = view.findViewById(R.id.tvDetailCategory);
        TextView tvTitle = view.findViewById(R.id.tvDetailTitle);
        TextView tvMeta = view.findViewById(R.id.tvDetailMeta);
        TextView tvContent = view.findViewById(R.id.tvDetailContent);

        if (getArguments() != null) {
            NewsArticle article = (NewsArticle) getArguments().getSerializable(ARG_ARTICLE);
            if (article != null) {
                tvCategory.setText(article.getCategory().toUpperCase());
                tvTitle.setText(article.getTitle());
                tvMeta.setText("🗓 Ngày đăng: " + article.getDate() + " • " + article.getReadTime());
                tvContent.setText(article.getContent());
            }
        }
    }
}