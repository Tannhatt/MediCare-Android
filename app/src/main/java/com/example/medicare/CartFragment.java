package com.example.medicare;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private RecyclerView rvCartItems;
    private LinearLayout llEmptyCart;
    private MaterialCardView cardCartBottomBar;
    private TextView tvCartSubtotal, btnClearCart;
    private CartAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackCart);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        rvCartItems = view.findViewById(R.id.rvCartItems);
        llEmptyCart = view.findViewById(R.id.llEmptyCart);
        cardCartBottomBar = view.findViewById(R.id.cardCartBottomBar);
        tvCartSubtotal = view.findViewById(R.id.tvCartSubtotal);
        btnClearCart = view.findViewById(R.id.btnClearCart);

        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new CartAdapter(CartManager.getInstance().getCartItems(), this::updateCartUI);
        rvCartItems.setAdapter(adapter);

        if (btnClearCart != null) {
            btnClearCart.setOnClickListener(v -> {
                if (CartManager.getInstance().getTotalItemCount() == 0) return;
                new AlertDialog.Builder(requireContext())
                        .setTitle("Xóa giỏ hàng")
                        .setMessage("Bạn có chắc muốn xóa toàn bộ sản phẩm khỏi giỏ hàng?")
                        .setPositiveButton("Xóa hết", (dialog, which) -> {
                            CartManager.getInstance().clearCart();
                            adapter.refreshData(CartManager.getInstance().getCartItems());
                            updateCartUI();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }

        MaterialButton btnGoShopping = view.findViewById(R.id.btnGoShopping);
        if (btnGoShopping != null) {
            btnGoShopping.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        MaterialButton btnCheckout = view.findViewById(R.id.btnProceedToCheckout);
        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                if (CartManager.getInstance().getTotalItemCount() == 0) {
                    Toast.makeText(getContext(), "Giỏ hàng đang trống!", Toast.LENGTH_SHORT).show();
                    return;
                }
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new CheckoutFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        updateCartUI();
    }

    private void updateCartUI() {
        List<MedicineProduct> items = CartManager.getInstance().getCartItems();
        if (items.isEmpty()) {
            llEmptyCart.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
            cardCartBottomBar.setVisibility(View.GONE);
            if (btnClearCart != null) btnClearCart.setVisibility(View.GONE);
        } else {
            llEmptyCart.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
            cardCartBottomBar.setVisibility(View.VISIBLE);
            if (btnClearCart != null) btnClearCart.setVisibility(View.VISIBLE);

            double subtotal = CartManager.getInstance().getTotalPrice();
            tvCartSubtotal.setText(String.format(Locale.US, "%,.0f đ", subtotal).replace(",", "."));
        }
    }
}