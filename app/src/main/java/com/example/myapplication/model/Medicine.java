package com.example.myapplication.model;

public class Medicine {
    private String name;
    private String usage;
    private String dosage;

    public Medicine(String name, String usage, String dosage) {
        this.name = name;
        this.usage = usage;
        this.dosage = dosage;
    }

    public String getName() { return name; }
    public String getUsage() { return usage; }
    public String getDosage() { return dosage; }
}