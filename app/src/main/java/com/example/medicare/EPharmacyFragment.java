package com.example.medicare;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class EPharmacyFragment extends Fragment {

    private RecyclerView rvPharmacyProducts;
    private TextView tvCartBadge, tvCartTotalPrice;
    private MaterialButton btnCheckout;

    private PharmacyProductAdapter adapter;
    private List<MedicineProduct> productList = new ArrayList<>();
    private DecimalFormat currencyFormat = new DecimalFormat("#,### VNĐ");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_e_pharmacy, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackPharmacyStore);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        tvCartBadge = view.findViewById(R.id.tvCartBadge);
        tvCartTotalPrice = view.findViewById(R.id.tvCartTotalPrice);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        rvPharmacyProducts = view.findViewById(R.id.rvPharmacyProducts);
        rvPharmacyProducts.setLayoutManager(new LinearLayoutManager(requireContext()));

        initProductData();

        adapter = new PharmacyProductAdapter(productList, product -> {
            CartManager.getInstance().addToCart(product);
            updateCartUI();
            Toast.makeText(getContext(), "Đã thêm " + product.getName() + " vào giỏ!", Toast.LENGTH_SHORT).show();
        });

        rvPharmacyProducts.setAdapter(adapter);
        updateCartUI();

        btnCheckout.setOnClickListener(v -> handleCheckout());
    }

    private void initProductData() {
        productList.add(new MedicineProduct("1", "Panadol Extra 500mg", "Giảm đau, hạ sốt", 180000, "Hộp 180 viên", "Điều trị đau đầu, sốt hiệu quả"));
        productList.add(new MedicineProduct("2", "Amoxicillin 500mg Mekophar", "Kháng sinh nhiễm khuẩn", 95000, "Hộp 100 viên", "Thuốc kháng sinh đường hô hấp"));
        productList.add(new MedicineProduct("3", "Vitamin C Zinc 1000mg", "Thực phẩm bảo vệ sức khỏe", 120000, "Chai 30 viên sủi", "Tăng cường sức đề kháng"));
        productList.add(new MedicineProduct("4", "Siro Ho Astex", "Siro ho thảo dược", 45000, "Chai 90ml", "Giảm ho, long đờm cho trẻ em và người lớn"));
        productList.add(new MedicineProduct("5", "Men Vi Sinh Bio-Acimin Gold", "Hỗ trợ tiêu hóa", 165000, "Hộp 30 gói", "Bổ sung vi khuẩn có lợi cho đường ruột"));
    }

    private void updateCartUI() {
        int count = CartManager.getInstance().getTotalItemCount();
        double total = CartManager.getInstance().getTotalPrice();

        tvCartBadge.setText("🛒 " + count);
        tvCartTotalPrice.setText(currencyFormat.format(total));
    }

    private void handleCheckout() {
        if (CartManager.getInstance().getTotalItemCount() == 0) {
            Toast.makeText(getContext(), "Giỏ hàng đang trống! Vui lòng chọn thuốc trước.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Xác nhận Đặt hàng Giao tận nơi")
                .setMessage("Tổng đơn hàng: " + currencyFormat.format(CartManager.getInstance().getTotalPrice()) +
                        "\n\n• Hình thức: Thanh toán khi nhận hàng (COD)" +
                        "\n• Thời gian giao dự kiến: 1 - 2 giờ")
                .setPositiveButton("XÁC NHẬN ĐẶT HÀNG", (dialog, which) -> {
                    CartManager.getInstance().clearCart();
                    updateCartUI();
                    Toast.makeText(getContext(), "🎉 Đặt hàng thành công! Đơn hàng đang được đóng gói.", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("HỦY", null)
                .show();
    }
}