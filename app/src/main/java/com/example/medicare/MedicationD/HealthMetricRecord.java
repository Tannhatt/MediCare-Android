package com.example.medicare.MedicationD;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "health_metrics",
        indices = {@Index(value = {"metricType", "timeRange", "dateKey", "slotIndex"}, unique = true)}
)
public class HealthMetricRecord {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String metricType;

    @NonNull
    public String timeRange;

    @NonNull
    public String dateKey;

    public int slotIndex;
    public String slotLabel;
    public float value;
    public float secondaryValue;
    public long updatedAt;

    public HealthMetricRecord(
            @NonNull String metricType,
            @NonNull String timeRange,
            @NonNull String dateKey,
            int slotIndex,
            String slotLabel,
            float value,
            float secondaryValue,
            long updatedAt
    ) {
        this.metricType = metricType;
        this.timeRange = timeRange;
        this.dateKey = dateKey;
        this.slotIndex = slotIndex;
        this.slotLabel = slotLabel;
        this.value = value;
        this.secondaryValue = secondaryValue;
        this.updatedAt = updatedAt;
    }
}
