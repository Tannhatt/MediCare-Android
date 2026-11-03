package com.example.medicare;

import java.io.Serializable;

public class Prescription implements Serializable {
    private String id;
    private String title;
    private String date;
    private String doctorName;
    private String medsDetail;
    private String lifestyleAdvice; // Lời dặn chế độ sinh hoạt, ăn uống, kiêng cữ
    private boolean isAllergyWarning; // Cờ cảnh báo dị ứng thuốc
    private String allergyNote;       // Chi tiết cảnh báo dị ứng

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

    public boolean hasAllergyWarning() {
        boolean hasAllergyWarning = false;
        return hasAllergyWarning;
    }
}