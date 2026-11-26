package com.example.medicare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<MedicineProduct> cartList;
    private final OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onCartUpdated();
    }

    public CartAdapter(List<MedicineProduct> cartList, OnCartChangeListener listener) {
        this.cartList = cartList != null ? cartList : new ArrayList<>();
        this.listener = listener;
    }

    public void refreshData(List<MedicineProduct> newList) {
        this.cartList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        MedicineProduct item = cartList.get(position);

        // Trong onBindViewHolder: thay dòng holder.tvIcon.setText(...) bằng đoạn nạp ảnh này
        android.content.Context context = holder.itemView.getContext();
        String imageName = item.getIcon();
        int resId = 0;

        if (imageName != null && !imageName.isEmpty()) {
            resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        }

        if (resId != 0) {
            holder.ivImage.setImageResource(resId);
        } else {
            holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.tvName.setText(item.getName());
        holder.tvUnit.setText(item.getUnit());
        holder.tvQty.setText(String.valueOf(item.getQuantity()));

        double lineTotal = item.getPrice() * item.getQuantity();
        holder.tvPrice.setText(String.format(Locale.US, "%,.0f đ", lineTotal).replace(",", "."));

        // Nút tăng số lượng
        holder.btnIncrease.setOnClickListener(v -> {
            CartManager.getInstance().setQuantityInCart(item, item.getQuantity() + 1);
            refreshData(CartManager.getInstance().getCartItems());
            if (listener != null) listener.onCartUpdated();
        });

        // Nút giảm số lượng
        holder.btnDecrease.setOnClickListener(v -> {
            int newQty = item.getQuantity() - 1;
            CartManager.getInstance().setQuantityInCart(item, newQty);
            refreshData(CartManager.getInstance().getCartItems());
            if (listener != null) listener.onCartUpdated();
        });

        // Nút xóa hẳn sản phẩm
        holder.btnRemove.setOnClickListener(v -> {
            CartManager.getInstance().removeFromCart(item);
            refreshData(CartManager.getInstance().getCartItems());
            if (listener != null) listener.onCartUpdated();
        });
    }

    @Override
    public int getItemCount() {
        return cartList != null ? cartList.size() : 0;
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvName, tvUnit, tvPrice, tvQty;
        TextView btnDecrease, btnIncrease, btnRemove;
        // Trong CartViewHolder: đổi TextView tvIcon thành ImageView ivImage
        ImageView ivImage;


        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            // Trong constructor CartViewHolder:
            ivImage = itemView.findViewById(R.id.ivCartItemImage);
            tvName = itemView.findViewById(R.id.tvCartItemName);
            tvUnit = itemView.findViewById(R.id.tvCartItemUnit);
            tvPrice = itemView.findViewById(R.id.tvCartItemPrice);
            tvQty = itemView.findViewById(R.id.tvCartItemQty);
            btnDecrease = itemView.findViewById(R.id.btnDecreaseQty);
            btnIncrease = itemView.findViewById(R.id.btnIncreaseQty);
            btnRemove = itemView.findViewById(R.id.btnRemoveCartItem);
        }
    }
}