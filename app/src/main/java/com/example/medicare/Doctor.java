package com.example.medicare;

public class Doctor {
    private String name;
    private String specialty;
    private String hospital;
    private double rating;
    private String price;
    private String availableTime;

    public Doctor(String name, String specialty, String hospital, double rating, String price, String availableTime) {
        this.name = name;
        this.specialty = specialty;
        this.hospital = hospital;
        this.rating = rating;
        this.price = price;
        this.availableTime = availableTime;
    }

    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public String getHospital() { return hospital; }
    public double getRating() { return rating; }
    public String getPrice() { return price; }
    public String getAvailableTime() { return availableTime; }
}