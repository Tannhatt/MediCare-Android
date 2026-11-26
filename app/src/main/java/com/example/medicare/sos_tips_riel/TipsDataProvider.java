package com.example.medicare.sos_tips_riel; // Hoặc com.example nếu bạn gộp package



import com.example.medicare.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Cung cấp dữ liệu mẫu (hard-coded) cho màn hình Cẩm nang sức khỏe.
 * Bao gồm 12 mẹo thuộc 4 nhóm chính.
 */
public class TipsDataProvider {

    public static List<TipModel> getAllTips() {
        List<TipModel> list = new ArrayList<>();

        // ===== NHÓM 1: SƠ CỨU CƠ BẢN =====
        list.add(new TipModel(
                1,
                "Sơ cứu khi hóc xương",
                "Cách xử lý khi bị hóc xương cá hoặc dị vật",
                "1. Không cố nuốt thêm thức ăn để đẩy dị vật xuống.\n\n" +
                        "2. Nếu còn tỉnh táo, hãy ho mạnh để tống dị vật ra.\n\n" +
                        "3. Nếu không ho được, thực hiện nghiệm pháp Heimlich:\n" +
                        "   - Đứng sau lưng nạn nhân, vòng tay qua eo.\n" +
                        "   - Nắm tay lại, đặt trên rốn, dưới xương ức.\n" +
                        "   - Ấn mạnh vào bụng theo hướng lên trên 5 lần.\n\n" +
                        "4. Nếu nạn nhân bất tỉnh, gọi 115 ngay lập tức.\n\n" +
                        "5. Đến bệnh viện kiểm tra ngay cả khi đã nôn được dị vật.",
                "Sơ cứu cơ bản",
                R.drawable.ic_first_aid,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                2,
                "Sơ cứu khi bị bỏng",
                "Xử lý vết bỏng đúng cách để tránh nhiễm trùng",
                "1. Ngâm vùng bị bỏng vào nước mát (15-20°C) ít nhất 20 phút.\n\n" +
                        "2. Không dùng nước đá, không bôi kem đánh răng, mỡ trăn.\n\n" +
                        "3. Nhẹ nhàng tháo bỏ đồ trang sức, quần áo quanh vết bỏng.\n\n" +
                        "4. Che phủ vết bỏng bằng gạc sạch, không băng chặt.\n\n" +
                        "5. Uống thuốc giảm đau nếu cần.\n\n" +
                        "6. Đến bệnh viện nếu bỏng rộng > 3cm, bỏng mặt, tay, chân, hoặc bỏng do hóa chất.",
                "Sơ cứu cơ bản",
                R.drawable.ic_first_aid,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                3,
                "Cầm máu vết thương hở",
                "Cách cầm máu nhanh và an toàn",
                "1. Rửa tay sạch trước khi sơ cứu.\n\n" +
                        "2. Dùng gạc sạch hoặc vải sạch ấn trực tiếp lên vết thương.\n\n" +
                        "3. Giữ áp lực liên tục trong 5-10 phút.\n\n" +
                        "4. Nếu máu thấm qua gạc, không thay gạc mà thêm gạc mới lên trên.\n\n" +
                        "5. Nâng cao vùng bị thương lên trên tim nếu có thể.\n\n" +
                        "6. Gọi 115 nếu máu chảy không cầm được sau 10 phút.",
                "Sơ cứu cơ bản",
                R.drawable.ic_first_aid,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        // ===== NHÓM 2: BỆNH THƯỜNG GẶP =====
        list.add(new TipModel(
                4,
                "Xử lý cảm cúm tại nhà",
                "Cách giảm triệu chứng cảm cúm nhanh chóng",
                "1. Nghỉ ngơi hoàn toàn, tránh làm việc nặng.\n\n" +
                        "2. Uống nhiều nước ấm, nước gừng mật ong.\n\n" +
                        "3. Súc miệng nước muối 2-3 lần/ngày.\n\n" +
                        "4. Ăn thức ăn lỏng, dễ tiêu hóa như cháo, súp.\n\n" +
                        "5. Uống thuốc hạ sốt nếu sốt > 38.5°C.\n\n" +
                        "6. Đến bệnh viện nếu sốt kéo dài > 3 ngày hoặc khó thở.",
                "Bệnh thường gặp",
                R.drawable.ic_medicine,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                5,
                "Giảm đau đầu không dùng thuốc",
                "Các biện pháp tự nhiên giảm đau đầu",
                "1. Nằm nghỉ trong phòng tối, yên tĩnh.\n\n" +
                        "2. Massage nhẹ vùng thái dương, cổ vai gáy.\n\n" +
                        "3. Chườm khăn lạnh lên trán 10-15 phút.\n\n" +
                        "4. Uống đủ nước (2-2.5 lít/ngày).\n\n" +
                        "5. Tránh ánh sáng mạnh và tiếng ồn.\n\n" +
                        "6. Đến bệnh viện nếu đau đầu dữ dội, kéo dài, kèm sốt.",
                "Bệnh thường gặp",
                R.drawable.ic_medicine,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                6,
                "Xử lý tiêu chảy cấp",
                "Bù nước và điện giải đúng cách",
                "1. Uống dung dịch Oresol pha đúng tỷ lệ.\n\n" +
                        "2. Uống từng ngụm nhỏ, nhiều lần trong ngày.\n\n" +
                        "3. Ăn thức ăn lỏng, dễ tiêu: cháo, cơm nhão.\n\n" +
                        "4. Tránh đồ ăn dầu mỡ, cay nóng, sữa.\n\n" +
                        "5. Theo dõi dấu hiệu mất nước: khô miệng, tiểu ít.\n\n" +
                        "6. Đến bệnh viện nếu tiêu chảy > 2 ngày, có máu, hoặc sốt cao.",
                "Bệnh thường gặp",
                R.drawable.ic_medicine,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        // ===== NHÓM 3: DINH DƯỠNG & LỐI SỐNG =====
        list.add(new TipModel(
                7,
                "Chế độ ăn cân bằng",
                "Nguyên tắc dinh dưỡng cho người Việt",
                "1. Ăn đủ 4 nhóm chất: bột đường, đạm, béo, vitamin.\n\n" +
                        "2. Mỗi bữa có ít nhất 1 loại rau xanh.\n\n" +
                        "3. Ăn 2-3 phần trái cây mỗi ngày.\n\n" +
                        "4. Uống 1.5-2 lít nước/ngày.\n\n" +
                        "5. Hạn chế đường, muối, đồ chiên rán.\n\n" +
                        "6. Ăn đúng giờ, không bỏ bữa sáng.",
                "Dinh dưỡng & Lối sống",
                R.drawable.ic_nutrition,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                8,
                "Ngủ đủ giấc – Ngủ ngon",
                "Cải thiện chất lượng giấc ngủ",
                "1. Ngủ 7-8 tiếng mỗi đêm.\n\n" +
                        "2. Đi ngủ và thức dậy cùng giờ mỗi ngày.\n\n" +
                        "3. Tắt điện thoại, TV trước khi ngủ 30 phút.\n\n" +
                        "4. Phòng ngủ tối, mát, yên tĩnh.\n\n" +
                        "5. Tránh caffeine sau 4 giờ chiều.\n\n" +
                        "6. Tập thể dục nhẹ nhàng buổi sáng.",
                "Dinh dưỡng & Lối sống",
                R.drawable.ic_nutrition,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                9,
                "Giảm căng thẳng hiệu quả",
                "Quản lý stress trong cuộc sống",
                "1. Hít thở sâu 4-7-8: hít 4s, giữ 7s, thở 8s.\n\n" +
                        "2. Thiền 10 phút mỗi ngày.\n\n" +
                        "3. Đi bộ 15-20 phút trong công viên.\n\n" +
                        "4. Viết nhật ký cảm xúc.\n\n" +
                        "5. Nói chuyện với người thân, bạn bè.\n\n" +
                        "6. Hạn chế mạng xã hội trước khi ngủ.",
                "Dinh dưỡng & Lối sống",
                R.drawable.ic_nutrition,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        // ===== NHÓM 4: TẬP LUYỆN NHẸ =====
        list.add(new TipModel(
                10,
                "Bài tập khởi động buổi sáng",
                "5 phút khởi động đánh thức cơ thể",
                "1. Xoay cổ nhẹ nhàng 5 vòng mỗi chiều.\n\n" +
                        "2. Xoay vai 10 vòng trước – sau.\n\n" +
                        "3. Xoay hông 10 vòng.\n\n" +
                        "4. Gập người chạm mũi chân 10 lần.\n\n" +
                        "5. Đứng lên ngồi xuống 10 lần.\n\n" +
                        "6. Hít thở sâu kết thúc.",
                "Tập luyện nhẹ",
                R.drawable.ic_exercise,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                11,
                "Đi bộ đúng cách",
                "Đi bộ đúng tư thế để có lợi cho sức khỏe",
                "1. Giữ lưng thẳng, vai thả lỏng.\n\n" +
                        "2. Bước đều, không quá dài.\n\n" +
                        "3. Đánh tay tự nhiên theo nhịp bước.\n\n" +
                        "4. Đi 30 phút/ngày, 5 ngày/tuần.\n\n" +
                        "5. Mang giày thoải mái, đế mềm.\n\n" +
                        "6. Uống nước trước và sau khi đi bộ.",
                "Tập luyện nhẹ",
                R.drawable.ic_exercise,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        list.add(new TipModel(
                12,
                "Giãn cơ sau khi tập",
                "Giảm đau nhức cơ sau vận động",
                "1. Giãn cơ đùi trước: đứng 1 chân, kéo cổ chân ra sau 30s.\n\n" +
                        "2. Giãn cơ đùi sau: ngồi duỗi chân, gập người về trước 30s.\n\n" +
                        "3. Giãn cơ lưng: ngồi xoay người sang 2 bên 15s mỗi bên.\n\n" +
                        "4. Giãn cơ vai: kéo tay qua ngực 30s mỗi bên.\n\n" +
                        "5. Giãn cơ cổ: nghiêng đầu sang 2 bên 15s mỗi bên.\n\n" +
                        "6. Hít thở sâu trong suốt quá trình.",
                "Tập luyện nhẹ",
                R.drawable.ic_exercise,
                0 // TODO: GẮN HÌNH ẢNH TẠI ĐÂY
        ));

        return list;
    }
}