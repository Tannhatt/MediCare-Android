package com.example.medicare;

import java.io.Serializable;

public class Pharmacy implements Serializable {
    private String id;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private double distance;
    private String operatingHours;
    private String phone;
    private String doctorOrStock;

    // Constructor đầy đủ có Tọa độ GPS (Latitude, Longitude)
    public Pharmacy(String id, String name, String address, double latitude, double longitude, double distance, String operatingHours, String phone, String doctorOrStock) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.distance = distance;
        this.operatingHours = operatingHours;
        this.phone = phone;
        this.doctorOrStock = doctorOrStock;
    }

    // Constructor linh hoạt dành cho danh sách đơn giản
    public Pharmacy(String id, String name, String address, double distance, String operatingHours, String phone, String doctorOrStock) {
        this(id, name, address, 10.7769, 106.7009, distance, operatingHours, phone, doctorOrStock);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getDistance() { return distance; }
    public String getOperatingHours() { return operatingHours; }
    public String getPhone() { return phone; }
    public String getDoctorOrStock() { return doctorOrStock; }

    public String getFormattedDistance() {
        if (distance < 1.0) {
            return (int) (distance * 1000) + "m";
        }
        return String.format("%.1f km", distance);
    }
}