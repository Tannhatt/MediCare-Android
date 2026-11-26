package com.example.medicare;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pharmacy_products")
public class ProductEntity {

    @PrimaryKey
    @NonNull
    private String id;
    private String name;
    private String category;
    private double price;
    private double originalPrice;
    private String icon;
    private String unit;
    private int discountPercent;
    private String description;

    public ProductEntity(@NonNull String id, String name, String category, double price, double originalPrice, String icon, String unit, int discountPercent, String description) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.originalPrice = originalPrice;
        this.icon = icon;
        this.unit = unit;
        this.discountPercent = discountPercent;
        this.description = description;
    }

    @NonNull
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public double getOriginalPrice() { return originalPrice; }
    public String getIcon() { return icon; }
    public String getUnit() { return unit; }
    public int getDiscountPercent() { return discountPercent; }
    public String getDescription() { return description; }

    // Chuyển đổi sang MedicineProduct để dùng mượt với CartManager & Adapter
    public MedicineProduct toMedicineProduct() {
        return new MedicineProduct(id, name, category, price, originalPrice, icon, unit, discountPercent);
    }
}