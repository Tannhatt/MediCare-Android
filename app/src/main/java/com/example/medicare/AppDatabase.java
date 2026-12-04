package com.example.medicare;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.medicare.MedicationD.HealthMetricRecord;
import com.example.medicare.MedicationD.Medication;

// version = 3: Bổ sung cột dateKey cho health_metrics để tổng hợp dữ liệu theo ngày/tuần/tháng.
@Database(entities = {Medication.class, HealthMetricRecord.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Nơi chứa instance duy nhất của Database
    private static AppDatabase instance;

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `health_metrics` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`metricType` TEXT NOT NULL, " +
                    "`timeRange` TEXT NOT NULL, " +
                    "`slotIndex` INTEGER NOT NULL, " +
                    "`slotLabel` TEXT, " +
                    "`value` REAL NOT NULL, " +
                    "`secondaryValue` REAL NOT NULL, " +
                    "`updatedAt` INTEGER NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_health_metrics_metricType_timeRange_slotIndex` " +
                    "ON `health_metrics` (`metricType`, `timeRange`, `slotIndex`)");
        }
    };

    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `health_metrics_new` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`metricType` TEXT NOT NULL, " +
                    "`timeRange` TEXT NOT NULL, " +
                    "`dateKey` TEXT NOT NULL, " +
                    "`slotIndex` INTEGER NOT NULL, " +
                    "`slotLabel` TEXT, " +
                    "`value` REAL NOT NULL, " +
                    "`secondaryValue` REAL NOT NULL, " +
                    "`updatedAt` INTEGER NOT NULL)");
            db.execSQL("INSERT OR IGNORE INTO `health_metrics_new` " +
                    "(`id`, `metricType`, `timeRange`, `dateKey`, `slotIndex`, `slotLabel`, `value`, `secondaryValue`, `updatedAt`) " +
                    "SELECT `id`, `metricType`, `timeRange`, " +
                    "CASE WHEN `timeRange` = 'PERIODIC_3M' THEN 'PERIODIC' " +
                    "ELSE strftime('%Y-%m-%d', `updatedAt` / 1000, 'unixepoch', 'localtime') END, " +
                    "`slotIndex`, `slotLabel`, `value`, `secondaryValue`, `updatedAt` FROM `health_metrics`");
            db.execSQL("DROP TABLE `health_metrics`");
            db.execSQL("ALTER TABLE `health_metrics_new` RENAME TO `health_metrics`");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_health_metrics_metricType_timeRange_dateKey_slotIndex` " +
                    "ON `health_metrics` (`metricType`, `timeRange`, `dateKey`, `slotIndex`)");
        }
    };

    // Khai báo DAO để các file khác có thể gọi được lệnh Thêm/Sửa/Xóa
    public abstract MedicationDao medicationDao();

    public abstract HealthMetricDao healthMetricDao();

    // Hàm gọi Database (Singleton Pattern)
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "medicare_db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
