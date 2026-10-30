package com.example.medicare;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<MedicineProduct> cartList = new ArrayList<>();

    private CartManager() {}

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addToCart(MedicineProduct product) {
        for (MedicineProduct item : cartList) {
            if (item.getId().equals(product.getId())) {
                item.setQuantityInCart(item.getQuantityInCart() + 1);
                return;
            }
        }
        product.setQuantityInCart(1);
        cartList.add(product);
    }

    public List<MedicineProduct> getCartList() { return cartList; }

    public int getTotalItemCount() {
        int count = 0;
        for (MedicineProduct item : cartList) {
            count += item.getQuantityInCart();
        }
        return count;
    }

    public double getTotalPrice() {
        double total = 0;
        for (MedicineProduct item : cartList) {
            total += item.getPrice() * item.getQuantityInCart();
        }
        return total;
    }

    public void clearCart() {
        cartList.clear();
    }
}