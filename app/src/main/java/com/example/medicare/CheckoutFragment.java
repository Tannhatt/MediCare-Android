package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckoutFragment extends Fragment {

    private TextInputEditText edtName, edtPhone, edtAddress;
    private RadioGroup rgPayment;
    private double subtotal = 0;
    private double shippingFee = 0;
    private double totalAmount = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_checkout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackCheckout);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        edtName = view.findViewById(R.id.edtCustomerName);
        edtPhone = view.findViewById(R.id.edtCustomerPhone);
        edtAddress = view.findViewById(R.id.edtDeliveryAddress);
        rgPayment = view.findViewById(R.id.rgPaymentMethod);

        // Tự động điền tên người dùng từ phiên đăng nhập
        SharedPreferences prefs = requireActivity().getSharedPreferences("MediCare_UserSession", Context.MODE_PRIVATE);
        String savedUsername = prefs.getString("logged_in_username", "");
        if (!savedUsername.isEmpty() && edtName != null) {
            edtName.setText(savedUsername);
        }

        // Tính toán tiền hàng & phí ship
        int totalQty = CartManager.getInstance().getTotalItemCount();
        subtotal = CartManager.getInstance().getTotalPrice();
        shippingFee = (subtotal >= 300000 || subtotal == 0) ? 0 : 25000;
        totalAmount = subtotal + shippingFee;

        TextView tvItemCount = view.findViewById(R.id.tvCheckoutItemCount);
        TextView tvSubtotal = view.findViewById(R.id.tvCheckoutSubtotal);
        TextView tvShipping = view.findViewById(R.id.tvCheckoutShipping);
        TextView tvTotal = view.findViewById(R.id.tvCheckoutTotal);

        if (tvItemCount != null) tvItemCount.setText("Tiền hàng (" + totalQty + " sản phẩm)");
        if (tvSubtotal != null) tvSubtotal.setText(formatMoney(subtotal));
        if (tvShipping != null) {
            tvShipping.setText(shippingFee == 0 ? "Miễn phí (0 đ)" : formatMoney(shippingFee));
        }
        if (tvTotal != null) tvTotal.setText(formatMoney(totalAmount));

        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmOrder);
        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> processOrder());
        }
    }

    private void processOrder() {
        String name = edtName.getText() != null ? edtName.getText().toString().trim() : "";
        String phone = edtPhone.getText() != null ? edtPhone.getText().toString().trim() : "";
        String address = edtAddress.getText() != null ? edtAddress.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Vui lòng nhập họ tên người nhận");
            edtName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(phone) || phone.length() < 9) {
            edtPhone.setError("Vui lòng nhập số điện thoại hợp lệ");
            edtPhone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(address)) {
            edtAddress.setError("Vui lòng nhập địa chỉ giao hàng");
            edtAddress.requestFocus();
            return;
        }

        String paymentMethod = "Thanh toán tiền mặt (COD)";
        int checkedId = rgPayment.getCheckedRadioButtonId();
        if (checkedId == R.id.rbEwallet) {
            paymentMethod = "Ví điện tử MoMo / ZaloPay";
        } else if (checkedId == R.id.rbBankTransfer) {
            paymentMethod = "Chuyển khoản Ngân hàng VietQR";
        }

        // Tạo chuỗi tóm tắt các mặt hàng đã mua
        List<MedicineProduct> cartItems = CartManager.getInstance().getCartItems();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cartItems.size(); i++) {
            MedicineProduct p = cartItems.get(i);
            double linePrice = p.getPrice() * p.getQuantity();
            sb.append("• ").append(p.getName())
                    .append(" (x").append(p.getQuantity()).append(") - ")
                    .append(formatMoney(linePrice));
            if (i < cartItems.size() - 1) sb.append("\n");
        }

        String orderCode = "MDC-" + (System.currentTimeMillis() % 1000000);
        String createdAt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String status = checkedId == R.id.rbCod ? "Chờ giao hàng (COD)" : "Đã thanh toán trực tuyến";

        OrderEntity newOrder = new OrderEntity(
                orderCode,
                name,
                phone,
                address,
                paymentMethod,
                sb.toString(),
                subtotal,
                shippingFee,
                totalAmount,
                status,
                createdAt
        );

        // Lưu hóa đơn vào Room Database
        PharmacyDatabase.getInstance(requireContext()).pharmacyDao().insertOrder(newOrder);

        // Làm trống giỏ hàng
        CartManager.getInstance().clearCart();

        Toast.makeText(getContext(), "🎉 Đặt hàng thành công! Mã đơn: " + orderCode, Toast.LENGTH_LONG).show();

        // Dọn Checkout & Cart khỏi BackStack rồi mở thẳng Hóa Đơn Điện Tử
        getParentFragmentManager().popBackStack();
        getParentFragmentManager().popBackStack();
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, OrderInvoiceFragment.newInstance(newOrder))
                .addToBackStack(null)
                .commit();
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "%,.0f đ", amount).replace(",", ".");
    }
}