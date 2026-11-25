package com.example.medicare;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.ArrayList;
import java.util.List;

@Database(entities = {ProductEntity.class, OrderEntity.class}, version = 1, exportSchema = false)
public abstract class PharmacyDatabase extends RoomDatabase {

    private static PharmacyDatabase instance;

    public abstract PharmacyDao pharmacyDao();

    public static synchronized PharmacyDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            PharmacyDatabase.class,
                            "medicare_pharmacy_db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        instance.seedProductsIfEmpty();
        return instance;
    }

    private void seedProductsIfEmpty() {
        if (pharmacyDao().getProductCount() > 0) return;

        List<ProductEntity> list = new ArrayList<>();

        // 1. NHÓM THUỐC KHÔNG KÊ ĐƠN (6 sản phẩm)
        list.add(new ProductEntity("OTC01", "Panadol Extra Giảm Đau Hạ Sốt", "Thuốc không kê đơn", 45000, 52000, "panadol", "Hộp 15 vỉ x 10 viên", 13, "Giảm đau đầu, đau cơ, hạ sốt nhanh chứa Paracetamol & Caffeine."));
        list.add(new ProductEntity("OTC02", "Efferalgan 500mg Viên Sủi Hạ Sốt", "Thuốc không kê đơn", 68000, 75000, "efferalgan", "Hộp 4 vỉ x 4 viên sủi", 9, "Viên sủi giảm đau hạ sốt vị cam dễ uống, hấp thu nhanh."));
        list.add(new ProductEntity("OTC03", "Gaviscon Hỗn Dịch Dạ Dày", "Thuốc không kê đơn", 145000, 165000, "gaviscon", "Hộp 24 gói x 10ml", 12, "Giảm nhanh triệu chứng trào ngược dạ dày, ợ nóng, khó tiêu."));
        list.add(new ProductEntity("OTC04", "Siro Ho Bảo Thanh NS", "Thuốc không kê đơn", 55000, 62000, "sirohons", "Chai 125ml", 11, "Bổ phế, trừ ho, hóa đờm, giảm đau rát họng từ thảo dược."));
        list.add(new ProductEntity("OTC05", "Nước Muối Sinh Lý Natri Clorid 0.9%", "Thuốc không kê đơn", 15000, 18000, "nuocmuoisinhly", "Chai 500ml", 16, "Súc miệng họng, rửa vết thương và vệ sinh mũi hàng ngày."));
        list.add(new ProductEntity("OTC06", "Thuốc Nhỏ Mắt V.Rohto Vitamin", "Thuốc không kê đơn", 52000, 60000, "vrohto", "Chai 13ml", 13, "Bổ sung Vitamin E, B6 giúp giảm mỏi mắt, khô mắt khi dùng máy tính."));

        // 2. NHÓM VITAMIN & TPCN (5 sản phẩm)
        list.add(new ProductEntity("VIT01", "Vitamin C 1000mg Tăng Đề Kháng", "Vitamin & TPCN", 120000, 150000, "vitamincdekhang", "Tuýp 20 viên sủi", 20, "Tăng cường hệ miễn dịch, chống oxy hóa và giảm mệt mỏi."));
        list.add(new ProductEntity("VIT02", "Dầu Cá Omega 3 Fish Oil 1000mg", "Vitamin & TPCN", 320000, 380000, "omega3fishoil", "Lọ 100 viên nang mềm", 15, "Bổ sung EPA & DHA tốt cho tim mạch, trí não và thị lực."));
        list.add(new ProductEntity("VIT03", "Viên Uống Bổ Não Hoạt Huyết Dưỡng Não", "Vitamin & TPCN", 115000, 135000, "hoathuyetduongnao", "Hộp 5 vỉ x 20 viên", 14, "Tăng cường tuần hoàn máu não, cải thiện trí nhớ và giấc ngủ."));
        list.add(new ProductEntity("VIT04", "Canxi Hữu Cơ & Vitamin D3 K2", "Vitamin & TPCN", 260000, 310000, "canxihuucod3k2", "Lọ 60 viên nén", 16, "Hỗ trợ xương chắc khỏe, phòng ngừa loãng xương cho người lớn."));
        list.add(new ProductEntity("VIT05", "Men Vi Sinh Enterogermina 2 Tỷ Bào Tử", "Vitamin & TPCN", 165000, 185000, "enterogermina2", "Hộp 20 ống x 5ml", 10, "Cân bằng hệ vi sinh đường ruột, hỗ trợ tiêu hóa khỏe mạnh."));

        // 3. NHÓM THIẾT BỊ Y TẾ (5 sản phẩm)
        list.add(new ProductEntity("DEV01", "Máy Đo Huyết Áp Bắp Tay Omron HEM-7120", "Thiết bị y tế", 850000, 980000, "omronhem7120", "Bộ máy chính hãng", 13, "Công nghệ Intellisense đo huyết áp tự động chính xác cao, cảnh báo rối loạn nhịp tim."));
        list.add(new ProductEntity("DEV02", "Nhiệt Kế Hồng Ngoại Đo Trán Microlife", "Thiết bị y tế", 690000, 790000, "microlife", "Hộp 1 thiết bị", 12, "Đo thân nhiệt không tiếp xúc trong 1 giây, cảnh báo sốt bằng màn hình đổi màu."));
        list.add(new ProductEntity("DEV03", "Máy Đo Nồng Độ Oxy Máu SpO2 Đầu Ngón Tay", "Thiết bị y tế", 240000, 300000, "oxygenspo2", "Hộp 1 máy + Pin", 20, "Đo nhanh chỉ số SpO2 và nhịp tim PR với màn hình OLED sắc nét."));
        list.add(new ProductEntity("DEV04", "Khẩu Trang Y Tế 4 Lớp Kháng Khuẩn", "Thiết bị y tế", 35000, 45000, "khautrangyte", "Hộp 50 cái", 22, "Lọc bụi mịn và vi khuẩn hiệu quả, quai đeo co giãn êm tai."));
        list.add(new ProductEntity("DEV05", "Bộ Bông Băng Gạc Sơ Cứu Cá Nhân", "Thiết bị y tế", 65000, 80000, "banggacsocuu", "Hộp 100 miếng đa kích cỡ", 18, "Băng keo y tế vô trùng, thoáng khí, chống thấm nước cho gia đình."));

        pharmacyDao().insertAllProducts(list);
    }
}