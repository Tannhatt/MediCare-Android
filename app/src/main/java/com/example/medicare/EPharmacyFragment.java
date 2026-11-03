package com.example.medicare;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EPharmacyFragment extends Fragment {

    private RecyclerView rvProducts;
    private PharmacyProductAdapter adapter;
    private List<MedicineProduct> allProducts = new ArrayList<>();
    private TextView tvCartBadge;
    private int cartItemCount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_e_pharmacy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackEPharmacy);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        tvCartBadge = view.findViewById(R.id.tvCartBadge);

        View btnOpenCart = view.findViewById(R.id.btnOpenCart);
        if (btnOpenCart != null) {
            btnOpenCart.setOnClickListener(v -> {
                Toast.makeText(getContext(), "🛒 Giỏ hàng hiện có " + cartItemCount + " sản phẩm", Toast.LENGTH_SHORT).show();
            });
        }

        rvProducts = view.findViewById(R.id.rvPharmacyProducts);
        if (rvProducts != null) {
            rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        }

        initProductData();

        adapter = new PharmacyProductAdapter(allProducts, new PharmacyProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(MedicineProduct product) {
                Toast.makeText(getContext(), "🔍 " + product.getName() + " - Giá: " + product.getFormattedPrice(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAddToCartClick(MedicineProduct product) {
                cartItemCount++;
                updateCartBadge();
                Toast.makeText(getContext(), "✅ Đã thêm 1 " + product.getName() + " vào giỏ!", Toast.LENGTH_SHORT).show();
            }
        });

        if (rvProducts != null) {
            rvProducts.setAdapter(adapter);
        }

        EditText edtSearch = view.findViewById(R.id.edtSearchProduct);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterProducts(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void updateCartBadge() {
        if (tvCartBadge != null) {
            if (cartItemCount > 0) {
                tvCartBadge.setText(String.valueOf(cartItemCount));
                tvCartBadge.setVisibility(View.VISIBLE);
            } else {
                tvCartBadge.setVisibility(View.GONE);
            }
        }
    }

    private void filterProducts(String query) {
        if (query.trim().isEmpty()) {
            adapter.updateList(allProducts);
            return;
        }

        List<MedicineProduct> filtered = new ArrayList<>();
        for (MedicineProduct p : allProducts) {
            if (p.getName().toLowerCase().contains(query.toLowerCase()) || p.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(p);
            }
        }
        adapter.updateList(filtered);
    }

    private void initProductData() {
        allProducts.clear();
        allProducts.add(new MedicineProduct("1", "Panadol Extra Giảm Đau Hạ Sốt", "Thuốc không kê đơn", 45000, 52000, "💊", "Hộp 15 vỉ x 10 viên", 13));
        allProducts.add(new MedicineProduct("2", "Vitamin C 1000mg Tăng Đề Kháng", "Vitamin & TPCN", 120000, 150000, "🍊", "Lọ 60 viên sủi", 20));
        allProducts.add(new MedicineProduct("3", "Máy Đo Huyết Áp Bắp Tay Omron", "Thiết bị y tế", 850000, 980000, "🩺", "Bộ thiết bị chính hãng", 13));
        allProducts.add(new MedicineProduct("4", "Nước Muối Sinh Lý Natri Clorid 0.9%", "Chăm sóc cá nhân", 15000, 18000, "💧", "Chai 500ml", 16));
        allProducts.add(new MedicineProduct("5", "Khẩu Trang Y Tế 4 Lớp Kháng Khuẩn", "Thiết bị y tế", 35000, 45000, "😷", "Hộp 50 cái", 22));
    }
}