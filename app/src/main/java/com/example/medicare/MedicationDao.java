package com.example.medicare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.medicare.MedicationD.Medication;

import java.util.List;

@Dao
public interface MedicationDao {

    // 1. Thêm một lịch uống thuốc mới
    @Insert
    void insert(Medication medication);

    // 2. Lấy danh sách TOÀN BỘ lịch uống thuốc hôm nay
    @Query("SELECT * FROM medications ORDER BY time ASC")
    List<Medication> getAllMedications();

    // 3. Cập nhật trạng thái (VD: Đánh dấu là ĐÃ UỐNG)
    @Update
    void update(Medication medication);

    // 4. Xóa một lịch uống thuốc
    @Delete
    void delete(Medication medication);
}
