package com.example.medicare;

import android.app.AlertDialog;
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

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class EPharmacyFragment extends Fragment {

    private RecyclerView rvProducts;
    private PharmacyProductAdapter adapter;
    private List<ProductEntity> allDbProducts = new ArrayList<>();
    private TextView tvCartBadge;

    private String selectedCategory = "ALL";
    private String searchKeyword = "";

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

        // Nút mở màn hình Giỏ hàng
        View btnOpenCart = view.findViewById(R.id.btnOpenCart);
        if (btnOpenCart != null) {
            btnOpenCart.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CartFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        rvProducts = view.findViewById(R.id.rvPharmacyProducts);
        if (rvProducts != null) {
            rvProducts.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        }

        // Tải toàn bộ danh mục sản phẩm từ Room Database
        PharmacyDatabase db = PharmacyDatabase.getInstance(requireContext());
        allDbProducts = db.pharmacyDao().getAllProducts();

        adapter = new PharmacyProductAdapter(convertToMedicineList(allDbProducts), new PharmacyProductAdapter.OnProductClickListener() {
            @Override
            public void onProductClick(MedicineProduct product) {
                showProductDetailDialog(product);
            }

            @Override
            public void onAddToCartClick(MedicineProduct product) {
                CartManager.getInstance().addToCart(product);
                updateCartBadge();
                Toast.makeText(getContext(), "✅ Đã thêm " + product.getName() + " vào giỏ!", Toast.LENGTH_SHORT).show();
            }
        });

        if (rvProducts != null) {
            rvProducts.setAdapter(adapter);
        }

        // Kích hoạt bộ lọc Chip theo chuyên mục
        setupCategoryChips(view);

        // Kích hoạt thanh tìm kiếm
        EditText edtSearch = view.findViewById(R.id.edtSearchProduct);
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchKeyword = s.toString().trim().toLowerCase();
                    applyFilter();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        updateCartBadge();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void setupCategoryChips(View view) {
        Chip chipAll = view.findViewById(R.id.chipCatAll);
        Chip chipOTC = view.findViewById(R.id.chipCatOTC);
        Chip chipVitamins = view.findViewById(R.id.chipCatVitamins);
        Chip chipDevice = view.findViewById(R.id.chipCatDevice);

        if (chipAll != null) {
            chipAll.setOnClickListener(v -> {
                selectedCategory = "ALL";
                applyFilter();
            });
        }
        if (chipOTC != null) {
            chipOTC.setOnClickListener(v -> {
                selectedCategory = "Thuốc không kê đơn";
                applyFilter();
            });
        }
        if (chipVitamins != null) {
            chipVitamins.setOnClickListener(v -> {
                selectedCategory = "Vitamin & TPCN";
                applyFilter();
            });
        }
        if (chipDevice != null) {
            chipDevice.setOnClickListener(v -> {
                selectedCategory = "Thiết bị y tế";
                applyFilter();
            });
        }
    }

    private void applyFilter() {
        List<MedicineProduct> filtered = new ArrayList<>();
        for (ProductEntity entity : allDbProducts) {
            boolean matchCategory = selectedCategory.equals("ALL") || entity.getCategory().equalsIgnoreCase(selectedCategory);
            boolean matchKeyword = searchKeyword.isEmpty()
                    || entity.getName().toLowerCase().contains(searchKeyword)
                    || entity.getCategory().toLowerCase().contains(searchKeyword);

            if (matchCategory && matchKeyword) {
                filtered.add(entity.toMedicineProduct());
            }
        }
        adapter.updateList(filtered);
    }

    private List<MedicineProduct> convertToMedicineList(List<ProductEntity> entities) {
        List<MedicineProduct> list = new ArrayList<>();
        for (ProductEntity e : entities) {
            list.add(e.toMedicineProduct());
        }
        return list;
    }

    private void showProductDetailDialog(MedicineProduct product) {
        String desc = "";
        for (ProductEntity e : allDbProducts) {
            if (e.getId().equals(product.getId())) {
                desc = e.getDescription();
                break;
            }
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(product.getIcon() + " " + product.getName())
                .setMessage("• Phân loại: " + product.getCategory()
                        + "\n• Quy cách: " + product.getUnit()
                        + "\n• Giá bán: " + product.getFormattedPrice()
                        + "\n\n📋 Công dụng:\n" + desc)
                .setPositiveButton("🛒 Thêm vào giỏ", (dialog, which) -> {
                    CartManager.getInstance().addToCart(product);
                    updateCartBadge();
                    Toast.makeText(getContext(), "✅ Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void updateCartBadge() {
        int count = CartManager.getInstance().getTotalItemCount();
        if (tvCartBadge != null) {
            if (count > 0) {
                tvCartBadge.setText(String.valueOf(count));
                tvCartBadge.setVisibility(View.VISIBLE);
            } else {
                tvCartBadge.setVisibility(View.GONE);
            }
        }
    }
}