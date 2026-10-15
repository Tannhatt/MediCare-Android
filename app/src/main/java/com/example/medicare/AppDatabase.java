package com.example.medicare;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.medicare.MedicationD.Medication;

// version = 1: Đánh dấu phiên bản DB. Sau này lỡ có thêm cột thì tăng số này lên.
@Database(entities = {Medication.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Nơi chứa instance duy nhất của Database
    private static AppDatabase instance;

    // Khai báo DAO để các file khác có thể gọi được lệnh Thêm/Sửa/Xóa
    public abstract MedicationDao medicationDao();

    // Hàm gọi Database (Singleton Pattern)
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "medicare_db")
                    .fallbackToDestructiveMigration() // Tự xóa data cũ nếu cập nhật version DB
                    .build();
        }
        return instance;
    }
}
