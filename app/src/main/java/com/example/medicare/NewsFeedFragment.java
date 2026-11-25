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
        if (!newsList.isEmpty()) return;

        // 3 bài viết gốc (đã có ảnh thật)
        newsList.add(new NewsArticle("1", "10 Thực phẩm vàng giúp ổn định huyết áp cho người cao tuổi", "Dinh dưỡng",
                "Bổ sung các loại rau xanh, cá hồi và hạt ngũ cốc giúp bảo vệ tim mạch hiệu quả...",
                "Huyết áp cao là nguyên nhân hàng đầu dẫn đến các bệnh lý tim mạch nguy hiểm. Theo các chuyên gia y tế, chế độ ăn uống đóng vai trò 50% trong việc kiểm soát huyết áp.\n\n1. Rau lá xanh đậm: Chứa nhiều kali giúp thận đào thải bớt natri.\n2. Cá hồi & cá béo: Giàu Omega-3 giảm viêm và hạ huyết áp.\n3. Hạt hướng dương, hạt óc chó: Bổ sung Magie cho mạch máu co giãn mượt mà.\n4. Tỏi: Chứa Allicin tăng cường tuần hoàn máu.",
                "31/10/2026", "4 phút đọc", "news_10thucpham"));

        newsList.add(new NewsArticle("2", "Cảnh báo dịch sốt xuất huyết mùa mưa và cách phòng tránh", "Cảnh báo y tế",
                "Số ca mắc sốt xuất huyết có xu hướng gia tăng, cần chủ động diệt bọ quăng và muỗi...",
                "Mùa mưa tạo điều kiện cho muỗi vằn sinh sản nhanh chóng. Bộ Y tế khuyến cáo người dân thực hiện các biện pháp sau:\n\n• Đậy kín tất cả các dụng cụ chứa nước.\n• Thả cá vào dụng cụ chứa nước lớn để diệt bọ quăng.\n• Thay nước bình hoa hằng tuần.\n• Ngủ mùng kể cả ban ngày.",
                "30/10/2026", "3 phút đọc", "news_canhbaosotxuathuyet"));

        newsList.add(new NewsArticle("3", "Lợi ích bất ngờ của việc đi bộ 30 phút mỗi ngày", "Sống khỏe",
                "Đi bộ đều đặn giúp cải thiện tinh thần, đốt cháy calo và duy trì xương khớp chắc khỏe...",
                "Không cần các bài tập quá sức, chỉ với 30 phút đi bộ mỗi ngày, cơ thể bạn sẽ nhận được những thay đổi kỳ diệu:\n\n1. Tăng cường sức khỏe tim mạch và giảm 30% nguy cơ đột quỵ.\n2. Đốt cháy 150 - 200 kcal giúp kiểm soát cân nặng.\n3. Giải phóng Endorphin giúp tinh thần vui vẻ, giảm Stress công việc.",
                "28/10/2026", "5 phút đọc", "news_loiichcuaviecdibo"));

        // 5 bài viết mở rộng (tên file ảnh tạm để bạn dán vào res/drawable)
        newsList.add(new NewsArticle("4", "Quy tắc 20-20-20 bảo vệ thị lực cho dân văn phòng", "Nhãn khoa",
                "Làm việc liên tục trước màn hình máy tính dễ gây khô mắt, nhức mỏi và suy giảm thị lực...",
                "Hội chứng thị giác màn hình ảnh hưởng tới phần lớn người làm việc văn phòng. Bác sĩ nhãn khoa khuyên bạn áp dụng quy tắc 20-20-20:\n\n• Cứ mỗi 20 phút làm việc với màn hình.\n• Hãy rời mắt nhìn ra xa khoảng 20 feet (tương đương 6 mét).\n• Duy trì tầm nhìn đó trong ít nhất 20 giây để cơ mắt được thư giãn hoàn toàn.",
                "26/10/2026", "3 phút đọc", "news_matvanphong"));

        newsList.add(new NewsArticle("5", "Nhận biết sớm dấu hiệu đột quỵ theo quy tắc F.A.S.T", "Cấp cứu y tế",
                "Cấp cứu trong 3 giờ vàng đầu tiên quyết định khả năng phục hồi hoàn toàn của người bệnh...",
                "Đột quỵ có thể xảy ra bất ngờ ở cả người trẻ tuổi. Hãy ghi nhớ 4 dấu hiệu F.A.S.T:\n\n• F (Face - Khuôn mặt): Méo miệng, nhân trung lệch sang một bên khi cười.\n• A (Arm - Tay): Tê bì, yếu liệt một bên tay, không giơ đều hai tay lên được.\n• S (Speech - Lời nói): Nói ngọng, dính chữ, khó diễn đạt.\n• T (Time - Thời gian): Gọi ngay cấp cứu 115 đưa tới cơ sở y tế gần nhất.",
                "24/10/2026", "5 phút đọc", "news_capcuudotquy"));

        newsList.add(new NewsArticle("6", "Chế độ ăn chuẩn cho người tiền tiểu đường & đái tháo đường", "Nội tiết",
                "Kiểm soát chỉ số đường huyết HbA1c an toàn bằng cách lựa chọn tinh bột hấp thu chậm...",
                "Người mắc bệnh tiểu đường không cần kiêng khem cực đoan mà cần ăn đúng cách:\n\n1. Ưu tiên gạo lứt, yến mạch, khoai lang thay cho cơm trắng tinh luyện.\n2. Ăn rau xanh trước khi ăn tinh bột và đạm để làm chậm quá trình hấp thu đường.\n3. Chia nhỏ thành 4 - 5 bữa trong ngày, tránh để quá đói hoặc ăn quá no.",
                "21/10/2026", "4 phút đọc", "news_tieuduong"));

        newsList.add(new NewsArticle("7", "Lịch tiêm chủng vắc-xin phòng cúm mùa & phế cầu 2026", "Y tế dự phòng",
                "Chủ động tiêm nhắc lại vắc-xin giúp giảm nguy cơ biến chứng viêm phổi nặng khi giao mùa...",
                "Thời điểm giao mùa cuối năm là lúc virus cúm A, cúm B và vi khuẩn phế cầu hoạt động mạnh.\n\n• Trẻ nhỏ trên 6 tháng tuổi, phụ nữ mang thai và người trên 60 tuổi nên tiêm phòng cúm định kỳ mỗi năm 1 lần.\n• Vắc-xin phế cầu giúp bảo vệ hệ hô hấp, giảm tỷ lệ nhập viện do viêm phổi và viêm tai giữa.",
                "18/10/2026", "3 phút đọc", "news_tiemchung"));

        newsList.add(new NewsArticle("8", "7 Thói quen buổi tối giúp cải thiện giấc ngủ sâu tự nhiên", "Sức khỏe tinh thần",
                "Ngủ đủ 7-8 tiếng chất lượng giúp não bộ phục hồi trí nhớ và cân bằng nội tiết tố...",
                "Mất ngủ kéo dài làm suy giảm miễn dịch và tăng nguy cơ trầm cảm. Hãy thử áp dụng:\n\n• Ngừng sử dụng điện thoại, máy tính trước giờ ngủ ít nhất 45 phút.\n• Giữ phòng ngủ yên tĩnh, thoáng mát ở nhiệt độ khoảng 25-26°C.\n• Tránh uống cà phê, trà đặc sau 15h chiều.",
                "15/10/2026", "4 phút đọc", "news_giacngu"));
    }
}