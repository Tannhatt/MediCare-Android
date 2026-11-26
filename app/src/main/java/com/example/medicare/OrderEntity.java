package com.example.medicare;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "pharmacy_orders")
public class OrderEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String orderCode;
    private String customerName;
    private String phoneNumber;
    private String deliveryAddress;
    private String paymentMethod;
    private String itemsSummary;
    private double subtotal;
    private double shippingFee;
    private double totalAmount;
    private String status;
    private String createdAt;

    public OrderEntity(String orderCode, String customerName, String phoneNumber, String deliveryAddress,
                       String paymentMethod, String itemsSummary, double subtotal, double shippingFee,
                       double totalAmount, String status, String createdAt) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.deliveryAddress = deliveryAddress;
        this.paymentMethod = paymentMethod;
        this.itemsSummary = itemsSummary;
        this.subtotal = subtotal;
        this.shippingFee = shippingFee;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getOrderCode() { return orderCode; }
    public String getCustomerName() { return customerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getItemsSummary() { return itemsSummary; }
    public double getSubtotal() { return subtotal; }
    public double getShippingFee() { return shippingFee; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}