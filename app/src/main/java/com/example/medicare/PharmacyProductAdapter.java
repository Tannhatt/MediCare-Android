package com.example.medicare;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PharmacyProductAdapter extends RecyclerView.Adapter<PharmacyProductAdapter.ProductViewHolder> {

    private List<MedicineProduct> productList;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(MedicineProduct product);
        void onAddToCartClick(MedicineProduct product);
    }

    public PharmacyProductAdapter(List<MedicineProduct> productList, OnProductClickListener listener) {
        this.productList = productList != null ? productList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<MedicineProduct> newList) {
        this.productList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        MedicineProduct p = productList.get(position);

        if (holder.tvIcon != null) holder.tvIcon.setText(p.getIcon() != null ? p.getIcon() : "💊");
        if (holder.tvName != null) holder.tvName.setText(p.getName());
        if (holder.tvUnit != null) holder.tvUnit.setText(p.getUnit());
        if (holder.tvPrice != null) holder.tvPrice.setText(p.getFormattedPrice());

        if (holder.tvOriginalPrice != null) {
            if (p.getOriginalPrice() > p.getPrice()) {
                holder.tvOriginalPrice.setText(p.getFormattedOriginalPrice());
                holder.tvOriginalPrice.setPaintFlags(holder.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvOriginalPrice.setVisibility(View.VISIBLE);
            } else {
                holder.tvOriginalPrice.setVisibility(View.GONE);
            }
        }

        if (holder.tvDiscountTag != null) {
            if (p.getDiscountPercent() > 0) {
                holder.tvDiscountTag.setText("-" + p.getDiscountPercent() + "%");
                holder.tvDiscountTag.setVisibility(View.VISIBLE);
            } else {
                holder.tvDiscountTag.setVisibility(View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onProductClick(p);
        });

        if (holder.btnAddToCart != null) {
            holder.btnAddToCart.setOnClickListener(v -> {
                if (listener != null) listener.onAddToCartClick(p);
            });
        }

        
        android.content.Context context = holder.itemView.getContext();
        String imageName = p.getIcon(); 
        int resId = 0;

        if (imageName != null && !imageName.isEmpty()) {
            resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        }

        if (resId != 0) {
            holder.ivProductImage.setImageResource(resId);
        } else {
            
            holder.ivProductImage.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvDiscountTag, tvName, tvUnit, tvPrice, tvOriginalPrice;
        ImageView ivProductImage;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvDiscountTag = itemView.findViewById(R.id.tvDiscountTag);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvUnit = itemView.findViewById(R.id.tvProductUnit);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvOriginalPrice = itemView.findViewById(R.id.tvOriginalPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}