package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NewsFeedFragment extends Fragment {

    private RecyclerView rvNews;
    private NewsAdapter adapter;
    private final List<NewsArticle> newsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_news_feed, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackNewsFeed);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rvNews = view.findViewById(R.id.rvNewsFeed);
        rvNews.setLayoutManager(new LinearLayoutManager(requireContext()));

        initNewsData();

        adapter = new NewsAdapter(newsList, new NewsAdapter.OnNewsClickListener() {
            @Override
            public void onNewsClick(NewsArticle article) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, NewsDetailFragment.newInstance(article))
                        .addToBackStack(null)
                        .commit();
            }

            @Override
            public void onBookmarkClick(NewsArticle article, int position) {
                article.setSaved(!article.isSaved());
                adapter.notifyItemChanged(position);
                String msg = article.isSaved() ? "Đã lưu bài viết vào Hồ sơ!" : "Đã bỏ lưu bài viết";
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        rvNews.setAdapter(adapter);
    }

    private void initNewsData() {
        // Nếu danh sách đã được nạp trước đó (khi quay lại từ trang chi tiết) thì không nạp trùng nữa
        if (!newsList.isEmpty()) return;

        newsList.add(new NewsArticle("1", "10 Thực phẩm vàng giúp ổn định huyết áp cho người cao tuổi", "Dinh dưỡng",
                "Bổ sung các loại rau xanh, cá hồi và hạt ngũ cốc giúp bảo vệ tim mạch hiệu quả...",
                "Huyết áp cao là nguyên nhân hàng đầu dẫn đến các bệnh lý tim mạch nguy hiểm. Theo các chuyên gia y tế, chế độ ăn uống đóng vai trò 50% trong việc kiểm soát huyết áp.\n\n1. Rau lá xanh đậm: Chứa nhiều kali giúp thận đào thải bớt natri.\n2. Cá hồi & cá béo: Giàu Omega-3 giảm viêm và hạ huyết áp.\n3. Hạt hướng dương, hạt óc chó: Bổ sung Magie cho mạch máu co giãn mượt mà.\n4. Tỏi: Chứa Allicin tăng cường tuần hoàn máu.",
                "31/10/2026", "4 phút đọc", "🥦"));

        newsList.add(new NewsArticle("2", "Cảnh báo dịch sốt xuất huyết mùa mưa và cách phòng tránh", "Cảnh báo y tế",
                "Số ca mắc sốt xuất huyết có xu hướng gia tăng, cần chủ động diệt bọ quăng và muỗi...",
                "Mùa mưa tạo điều kiện cho muỗi vằn sinh sản nhanh chóng. Bộ Y tế khuyến cáo người dân thực hiện các biện pháp sau:\n\n• Đậy kín tất cả các dụng cụ chứa nước.\n• Thả cá vào dụng cụ chứa nước lớn để diệt bọ quăng.\n• Thay nước bình hoa hằng tuần.\n• Ngủ mùng kể cả ban ngày.",
                "30/10/2026", "3 phút đọc", "🦟"));

        newsList.add(new NewsArticle("3", "Lợi ích bất ngờ của việc đi bộ 30 phút mỗi ngày", "Sống khỏe",
                "Đi bộ đều đặn giúp cải thiện tinh thần, đốt cháy calo và duy trì xương khớp chắc khỏe...",
                "Không cần các bài tập quá sức, chỉ với 30 phút đi bộ mỗi ngày, cơ thể bạn sẽ nhận được những thay đổi kỳ diệu:\n\n1. Tăng cường sức khỏe tim mạch và giảm 30% nguy cơ đột quỵ.\n2. Đốt cháy 150 - 200 kcal giúp kiểm soát cân nặng.\n3. Giải phóng Endorphin giúp tinh thần vui vẻ, giảm Stress công việc.",
                "28/10/2026", "5 phút đọc", "🏃"));
    }
}