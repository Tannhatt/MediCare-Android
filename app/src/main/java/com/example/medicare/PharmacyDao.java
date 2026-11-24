package com.example.medicare;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PharmacyDao {

    @Query("SELECT * FROM pharmacy_products")
    List<ProductEntity> getAllProducts();

    @Query("SELECT * FROM pharmacy_products WHERE category = :category")
    List<ProductEntity> getProductsByCategory(String category);

    @Query("SELECT COUNT(*) FROM pharmacy_products")
    int getProductCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAllProducts(List<ProductEntity> products);

    @Insert
    long insertOrder(OrderEntity order);

    @Query("SELECT * FROM pharmacy_orders ORDER BY id DESC")
    List<OrderEntity> getAllOrders();
}