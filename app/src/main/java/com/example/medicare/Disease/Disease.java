package com.example.medicare.Disease;

import java.io.Serializable;

public class Disease implements Serializable {
    private String name;               
    private String searchKeywords;     
    private String overview;           

    public Disease() {
        super();
    }

    private String symptomsDetail;     
    private String adviceDetail;       
    private String prescriptionDetail; 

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