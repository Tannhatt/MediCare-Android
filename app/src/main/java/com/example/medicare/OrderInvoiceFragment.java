package com.example.medicare;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class OrderInvoiceFragment extends Fragment {

    private static final String ARG_ORDER = "order_entity";
    private OrderEntity order;

    public static OrderInvoiceFragment newInstance(OrderEntity order) {
        OrderInvoiceFragment fragment = new OrderInvoiceFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ORDER, order);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_invoice, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            order = (OrderEntity) getArguments().getSerializable(ARG_ORDER);
        }

        ImageView btnBack = view.findViewById(R.id.btnBackInvoice);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        if (order != null) {
            TextView tvCode = view.findViewById(R.id.tvInvoiceOrderCode);
            TextView tvDate = view.findViewById(R.id.tvInvoiceDate);
            TextView tvStatus = view.findViewById(R.id.tvInvoiceStatus);
            TextView tvPayment = view.findViewById(R.id.tvInvoicePayment);
            TextView tvCustomer = view.findViewById(R.id.tvInvoiceCustomerInfo);
            TextView tvItems = view.findViewById(R.id.tvInvoiceItemsSummary);
            TextView tvSubtotal = view.findViewById(R.id.tvInvoiceSubtotal);
            TextView tvShipping = view.findViewById(R.id.tvInvoiceShipping);
            TextView tvTotal = view.findViewById(R.id.tvInvoiceTotal);

            if (tvCode != null) tvCode.setText("Mã hóa đơn: #" + order.getOrderCode());
            if (tvDate != null) tvDate.setText("🕒 Thời gian: " + order.getCreatedAt());
            if (tvStatus != null) tvStatus.setText("📌 Trạng thái: " + order.getStatus());
            if (tvPayment != null) tvPayment.setText("💳 Thanh toán: " + order.getPaymentMethod());
            if (tvCustomer != null) {
                tvCustomer.setText("📍 Người nhận: " + order.getCustomerName() + " (" + order.getPhoneNumber() + ")\nĐịa chỉ: " + order.getDeliveryAddress());
            }
            if (tvItems != null) tvItems.setText(order.getItemsSummary());
            if (tvSubtotal != null) tvSubtotal.setText(formatMoney(order.getSubtotal()));
            if (tvShipping != null) {
                tvShipping.setText(order.getShippingFee() == 0 ? "Miễn phí (0 đ)" : formatMoney(order.getShippingFee()));
            }
            if (tvTotal != null) tvTotal.setText(formatMoney(order.getTotalAmount()));
        }

        MaterialButton btnHistory = view.findViewById(R.id.btnInvoiceViewHistory);
        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new OrderHistoryFragment())
                        .addToBackStack(null)
                        .commit();
            });
        }

        MaterialButton btnContinue = view.findViewById(R.id.btnInvoiceContinueShopping);
        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "%,.0f đ", amount).replace(",", ".");
    }
}