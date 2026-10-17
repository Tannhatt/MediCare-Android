package com.example.medicare;

public class Pharmacy {
    private String name;
    private String address;
    private String doctorOrStock;
    private String phone;
    private double latitude;
    private double longitude;
    private float distanceInMeters;

    public Pharmacy(String name, String address, String doctorOrStock, String phone, double latitude, double longitude) {
        this.name = name;
        this.address = address;
        this.doctorOrStock = doctorOrStock;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getDoctorOrStock() { return doctorOrStock; }
    public String getPhone() { return phone; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public float getDistanceInMeters() { return distanceInMeters; }
    public void setDistanceInMeters(float distanceInMeters) { this.distanceInMeters = distanceInMeters; }

    public String getFormattedDistance() {
        if (distanceInMeters <= 0) return "Đang định vị...";
        if (distanceInMeters < 1000) {
            return String.format("Cách bạn %d m", Math.round(distanceInMeters));
        }
        return String.format("Cách bạn %.1f km", distanceInMeters / 1000f);
    }
}