package com.example.medicare.Disease;

import java.util.ArrayList;
import java.util.List;

public class DiseaseRepository {

    public static List<Disease> getSampleDiseases() {
        List<Disease> list = new ArrayList<>();

        // 1. Đau đầu / Migraine
        list.add(new Disease(
                "Đau đầu căng thẳng & Migraine",
                "đau đầu, nhức đầu, choáng váng, mệt mỏi, thái dương",
                "Đau đầu là triệu chứng phổ biến do căng thẳng công việc, thiếu ngủ, thay đổi thời tiết hoặc rối loạn mạch máu não. Chiếm hơn 50% số ca khám thần kinh.",
                "• Cảm giác đau bó chặt quanh đầu hoặc giật nhói thái dương.\n• Đau lan xuống vùng cổ vai gáy, nhạy cảm với ánh sáng và tiếng ồn.\n• Mệt mỏi, khó tập trung làm việc.",
                "• Nghỉ ngơi trong phòng tối, yên tĩnh.\n• Uống đủ 2L nước ấm mỗi ngày, chườm ấm vùng cổ vai gáy.\n• Bổ sung thực phẩm giàu Magie (chuối, hạt bơ), tránh cà phê sau 15h.",
                "1. Paracetamol 500mg - 1 viên (Uống khi đau, cách nhau 4-6 tiếng)\n2. Vitamin B-Complex - 1 viên (Uống sau ăn sáng)"
        ));

        // 2. Viêm họng cấp
        list.add(new Disease(
                "Viêm họng cấp & Đau rát cổ họng",
                "ho, đau họng, rát họng, nuốt đau, viêm họng, sốt nhẹ",
                "Viêm họng cấp là tình trạng viêm nhiễm niêm mạc họng do vi khuẩn hoặc virus, thường xuất hiện khi thời tiết thay đổi đột ngột hoặc uống nhiều nước đá.",
                "• Cổ họng đau rát, vướng víu đặc biệt khi nuốt nước giọt hoặc thức ăn.\n• Ho khô hoặc ho có đờm nhẹ, giọng nói khàn.\n• Có thể kèm sốt nhẹ 37.5 - 38 độ C.",
                "• Súc họng bằng nước muối sinh lý 0.9% từ 3-4 lần/ngày.\n• Uống trà mật ong chanh ấm để làm dịu niêm mạc họng.\n• Hạn chế đồ ăn cay nóng, nước đá lạnh.",
                "1. Amoxicillin 500mg - 1 viên (Uống sáng/tối sau ăn)\n2. Alpha Choay - 2 viên (Ngậm dưới lưỡi 3 lần/ngày)\n3. Siro ho Prospan - 5ml (Uống khi ho)"
        ));

        // 3. Sốt cảm cúm
        list.add(new Disease(
                "Sốt cảm cúm mùa",
                "sốt, cảm cúm, sổ mũi, nghẹt mũi, ớn lạnh, đau người",
                "Cảm cúm là bệnh truyền nhiễm cấp tính đường hô hấp do virus gây ra. Bệnh lây lan nhanh qua đường hô hấp khi người bệnh ho hoặc xì mũi.",
                "• Sốt cao đột ngột từ 38 - 39 độ C, đi kèm ớn lạnh.\n• Đau nhức toàn thân, mỏi cơ khớp.\n• Chảy nước mũi trong, nghẹt mũi, hắt hơi liên tục.",
                "• Nằm nghỉ ngơi tuyệt đối ở nơi thoáng khí.\n• Lau mát cơ thể bằng nước ấm (không dùng nước lạnh).\n• Uống nhiều nước oresol để bù điện giải.",
                "1. Efferalgan 500mg (Sủi) - 1 viên (Pha nước uống khi sốt > 38.5 độ)\n2. Decolgen Forte - 1 viên (Uống 2 lần/ngày sau ăn)\n3. Vitamin C 1000mg - 1 viên (Uống sau ăn sáng)"
        ));

        // 4. Viêm dạ dày
        list.add(new Disease(
                "Viêm dạ dày & Trào ngược dạ dày",
                "đau dạ dày, đau bao tử, ợ chua, buồn nôn, trào ngược, đau thượng vị",
                "Viêm dạ dày xuất hiện do lớp niêm mạc bảo vệ dạ dày bị tổn thương bởi vi khuẩn HP, căng thẳng kéo dài hoặc thói quen ăn uống thất thường.",
                "• Đau âm ỉ hoặc nóng rát vùng thượng vị (trên rốn).\n• ợ hơi, ợ chua, có cảm giác đắng miệng vào buổi sáng.\n• Dễ buồn nôn, chướng bụng đầy hơi sau khi ăn.",
                "• Ăn đúng giờ, chia nhỏ các bữa ăn trong ngày.\n• Kiêng tuyệt đối rượu bia, ớt, tiêu, đồ chua và đồ uống có ga.\n• Không nằm ngay sau khi ăn ít nhất 30 phút.",
                "1. Yumangel (Thuốc chữ Y) - 1 gói (Uống trước khi ăn 30 phút)\n2. Omeprazol 20mg - 1 viên (Uống trước bữa ăn sáng)\n3. Phosphalugel - 1 gói (Uống khi có cơn đau nóng rát)"
        ));

        return list;
    }

    // Thuật toán tìm kiếm thông minh theo từ khóa
    public static List<Disease> searchDiseases(String keyword) {
        List<Disease> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) return results;

        String query = keyword.toLowerCase().trim();
        for (Disease d : getSampleDiseases()) {
            if (d.getName().toLowerCase().contains(query) || d.getSearchKeywords().toLowerCase().contains(query)) {
                results.add(d);
            }
        }
        return results;
    }
}