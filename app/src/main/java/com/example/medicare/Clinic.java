package com.example.medicare;

import java.io.Serializable;
import java.util.List;

public class Clinic implements Serializable {
    private final String id;
    private final String name;
    private final String type; // "Bệnh viện" hoặc "Phòng khám tư"
    private final String address;
    private final String workingHours;
    private final String feeRange;
    private final double rating;
    private final String imageName;
    private final List<String> specialties;
    private final List<String> doctorsAtClinic; // Danh sách bác sĩ làm việc trực tiếp tại cơ sở

    public Clinic(String id, String name, String type, String address, String workingHours,
                  String feeRange, double rating, String imageName,
                  List<String> specialties, List<String> doctorsAtClinic) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.address = address;
        this.workingHours = workingHours;
        this.feeRange = feeRange;
        this.rating = rating;
        this.imageName = imageName;
        this.specialties = specialties;
        this.doctorsAtClinic = doctorsAtClinic;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getAddress() { return address; }
    public String getWorkingHours() { return workingHours; }
    public String getFeeRange() { return feeRange; }
    public double getRating() { return rating; }
    public String getImageName() { return imageName; }
    public List<String> getSpecialties() { return specialties; }
    public List<String> getDoctorsAtClinic() { return doctorsAtClinic; }
}