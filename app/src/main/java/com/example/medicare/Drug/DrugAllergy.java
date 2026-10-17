package com.example.medicare.Drug;

import java.io.Serializable;
x
public class DrugAllergy implements Serializable {
    private String drugName;     // Tên hoạt chất/biệt dược (vd: Penicillin, Paracetamol)
    private String severity;     // Mức độ: Nhẹ, Trung bình, Nguy hiểm / Sốc phản vệ
    private String reaction;     // Triệu chứng: Phát ban, phù nề, khó thở...

    public DrugAllergy(String drugName, String severity, String reaction) {
        this.drugName = drugName;
        this.severity = severity;
        this.reaction = reaction;
    }

    public String getDrugName() { return drugName; }
    public String getSeverity() { return severity; }
    public String getReaction() { return reaction; }
}