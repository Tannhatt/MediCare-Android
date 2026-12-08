package com.example.medicare.Drug;

import java.io.Serializable;

public class DrugAllergy implements Serializable {
    private String drugName;     
    private String severity;     
    private String reaction;     

    public DrugAllergy(String drugName, String severity, String reaction) {
        this.drugName = drugName;
        this.severity = severity;
        this.reaction = reaction;
    }

    public String getDrugName() { return drugName; }
    public String getSeverity() { return severity; }
    public String getReaction() { return reaction; }
}