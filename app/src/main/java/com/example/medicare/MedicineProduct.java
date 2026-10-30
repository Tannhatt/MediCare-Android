package com.example.medicare;

public class MedicineProduct {
    private String id;
    private String name;
    private String category;
    private double price;
    private String unit; // Ví dụ: Hộp, Vỉ, Chai
    private String description;
    private int quantityInCart;

    public MedicineProduct(String id, String name, String category, double price, String unit, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.unit = unit;
        this.description = description;
        this.quantityInCart = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public String getUnit() { return unit; }
    public String getDescription() { return description; }
    public int getQuantityInCart() { return quantityInCart; }
    public void setQuantityInCart(int quantityInCart) { this.quantityInCart = quantityInCart; }
}