package com.example.medicare;

import java.io.Serializable;

public class Prescription implements Serializable {
    private String id;
    private String title;
    private String date;
    private String doctorName;
    private String medsDetail;      // Lưu chuỗi danh sách thuốc phân tách bằng dấu xuống dòng \n
    private String lifestyleAdvice; // Lời dặn chế độ sinh hoạt, ăn uống, kiêng cữ
    private boolean isAllergyWarning;
    private String allergyNote;

    // Thuộc tính mở rộng cho hồ sơ khám & bác sĩ
    private String hospital = "Bệnh viện Đại học Y Dược TP.HCM";
    private String specialty = "Nội Tổng Quát";
    private String status = "Đang điều trị";

    public Prescription(String id, String title, String date, String doctorName, String medsDetail, String lifestyleAdvice, boolean isAllergyWarning, String allergyNote) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.doctorName = doctorName;
        this.medsDetail = medsDetail;
        this.lifestyleAdvice = lifestyleAdvice;
        this.isAllergyWarning = isAllergyWarning;
        this.allergyNote = allergyNote;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getDoctorName() { return doctorName; }
    public String getMedsDetail() { return medsDetail; }
    public String getLifestyleAdvice() { return lifestyleAdvice; }
    public boolean isAllergyWarning() { return isAllergyWarning; }
    public String getAllergyNote() { return allergyNote; }
    public boolean hasAllergyWarning() { return isAllergyWarning; }

    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}