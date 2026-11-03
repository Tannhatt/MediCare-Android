package com.example.medicare;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartManager {

    private static CartManager instance;
    private final Map<String, MedicineProduct> cartItems = new HashMap<>();

    private CartManager() {}

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Thêm sản phẩm vào giỏ hàng
    public void addToCart(MedicineProduct product) {
        if (product == null || product.getId() == null) return;
        String id = product.getId();
        if (cartItems.containsKey(id)) {
            MedicineProduct existing = cartItems.get(id);
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + 1);
            }
        } else {
            product.setQuantity(1);
            cartItems.put(id, product);
        }
    }

    // Thiết lập số lượng cụ thể cho sản phẩm trong giỏ
    public void setQuantityInCart(MedicineProduct product, int quantity) {
        if (product == null || product.getId() == null) return;
        String id = product.getId();
        if (quantity <= 0) {
            cartItems.remove(id);
        } else {
            if (cartItems.containsKey(id)) {
                MedicineProduct existing = cartItems.get(id);
                if (existing != null) existing.setQuantity(quantity);
            } else {
                product.setQuantity(quantity);
                cartItems.put(id, product);
            }
        }
    }

    // Lấy số lượng của sản phẩm hiện có trong giỏ
    public int getQuantityInCart(MedicineProduct product) {
        if (product == null || product.getId() == null) return 0;
        MedicineProduct existing = cartItems.get(product.getId());
        return existing != null ? existing.getQuantity() : 0;
    }

    // Xóa sản phẩm khỏi giỏ
    public void removeFromCart(MedicineProduct product) {
        if (product != null && product.getId() != null) {
            cartItems.remove(product.getId());
        }
    }

    // Lấy danh sách toàn bộ sản phẩm trong giỏ
    public List<MedicineProduct> getCartItems() {
        return new ArrayList<>(cartItems.values());
    }

    // Tổng số lượng item trong giỏ (hiển thị lên Badge)
    public int getTotalItemCount() {
        int count = 0;
        for (MedicineProduct item : cartItems.values()) {
            count += item.getQuantity();
        }
        return count;
    }

    // Tổng giá tiền giỏ hàng
    public double getTotalPrice() {
        double total = 0;
        for (MedicineProduct item : cartItems.values()) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }

    public void clearCart() {
        cartItems.clear();
    }
}