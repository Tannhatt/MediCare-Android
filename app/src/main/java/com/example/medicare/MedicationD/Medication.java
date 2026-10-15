package com.example.medicare.MedicationD;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medications")
public class Medication {

    @PrimaryKey(autoGenerate = true)
    public int id; // ID tự tăng

    public String name; // Tên thuốc (VD: Paracetamol)
    public String dosage; // Liều lượng (VD: 1 viên)
    public String time; // Giờ uống (VD: 08:00)
    public boolean isTaken; // Trạng thái: Đã uống hay chưa?

    // Constructor (Hàm khởi tạo)
    public Medication(String name, String dosage, String time) {
        this.name = name;
        this.dosage = dosage;
        this.time = time;
        this.isTaken = false; // Mặc định khi tạo lịch là chưa uống
    }

    public boolean isTaken() {
        return isTaken;
    }

    public void setTaken(boolean taken) {
        isTaken = taken;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
