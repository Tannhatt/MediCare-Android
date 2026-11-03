package com.example.medicare;

import java.io.Serializable;
import java.util.Objects;

public class MedicineProduct implements Serializable {
    private String id;
    private String name;
    private String category;
    private double price;
    private double originalPrice;
    private String icon;
    private String unit;
    private int discountPercent;
    private int quantity; // Số lượng đặt trong Giỏ hàng

    public MedicineProduct(String id, String name, String category, double price, double originalPrice, String icon, String unit, int discountPercent) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.originalPrice = originalPrice;
        this.icon = icon;
        this.unit = unit;
        this.discountPercent = discountPercent;
        this.quantity = 1; // Mặc định là 1 khi chọn mua
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public double getOriginalPrice() { return originalPrice; }
    public String getIcon() { return icon; }
    public String getUnit() { return unit; }
    public int getDiscountPercent() { return discountPercent; }

    // Getter & Setter cho Số lượng (Quantity)
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getFormattedPrice() {
        return String.format("%,.0f đ", price).replace(",", ".");
    }

    public String getFormattedOriginalPrice() {
        return String.format("%,.0f đ", originalPrice).replace(",", ".");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicineProduct that = (MedicineProduct) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}