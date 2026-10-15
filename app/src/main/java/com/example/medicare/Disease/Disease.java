package com.example.medicare.Disease;

import java.io.Serializable;

public class Disease implements Serializable {
    private String name;               // Tên bệnh / Trạng thái
    private String searchKeywords;     // Từ khóa triệu chứng để tìm kiếm
    private String overview;           // 1. Nguyên nhân & Tổng quan

    public Disease() {
        super();
    }

    private String symptomsDetail;     // 2. Triệu chứng nhận biết
    private String adviceDetail;       // 3. Lời khuyên & Chăm sóc
    private String prescriptionDetail; // 4. Đơn thuốc chuẩn đề xuất

    public Disease(String name, String searchKeywords, String overview, String symptomsDetail, String adviceDetail, String prescriptionDetail) {
        this.name = name;
        this.searchKeywords = searchKeywords;
        this.overview = overview;
        this.symptomsDetail = symptomsDetail;
        this.adviceDetail = adviceDetail;
        this.prescriptionDetail = prescriptionDetail;
    }

    public String getName() { return name; }
    public String getSearchKeywords() { return searchKeywords; }
    public String getOverview() { return overview; }
    public String getSymptomsDetail() { return symptomsDetail; }
    public String getAdviceDetail() { return adviceDetail; }
    public String getPrescriptionDetail() { return prescriptionDetail; }
}