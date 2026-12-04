package com.example.medicare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.medicare.MedicationD.HealthMetricRecord;

import java.util.List;

@Dao
public interface HealthMetricDao {

    @Query("SELECT * FROM health_metrics WHERE metricType = :metricType AND timeRange = :timeRange ORDER BY slotIndex ASC")
    List<HealthMetricRecord> getRecordsForMetricAndRange(String metricType, String timeRange);

    @Query("SELECT * FROM health_metrics WHERE timeRange = 'DAILY' AND dateKey = :dateKey ORDER BY metricType ASC, slotIndex ASC")
    List<HealthMetricRecord> getDailyRecordsForDate(String dateKey);

    @Query("SELECT * FROM health_metrics WHERE timeRange = 'DAILY' AND dateKey >= :startDateKey AND dateKey <= :endDateKey ORDER BY dateKey ASC, slotIndex ASC")
    List<HealthMetricRecord> getDailyRecordsBetween(String startDateKey, String endDateKey);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(HealthMetricRecord record);

    @Query("DELETE FROM health_metrics WHERE metricType = :metricType AND timeRange = :timeRange AND dateKey = :dateKey AND slotIndex = :slotIndex")
    void deleteSlot(String metricType, String timeRange, String dateKey, int slotIndex);
}
