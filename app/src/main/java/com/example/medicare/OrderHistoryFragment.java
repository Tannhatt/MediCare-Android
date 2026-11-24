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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class OrderHistoryFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView btnBack = view.findViewById(R.id.btnBackOrderHistory);
        if (btnBack != null) btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        RecyclerView rv = view.findViewById(R.id.rvOrderHistory);
        TextView tvEmpty = view.findViewById(R.id.tvEmptyOrderHistory);

        List<OrderEntity> orders = PharmacyDatabase.getInstance(requireContext()).pharmacyDao().getAllOrders();

        if (orders.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            rv.setLayoutManager(new LinearLayoutManager(requireContext()));
            rv.setAdapter(new RecyclerView.Adapter<OrderViewHolder>() {
                @NonNull
                @Override
                public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                    View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_history, parent, false);
                    return new OrderViewHolder(v);
                }

                @Override
                public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
                    OrderEntity order = orders.get(position);
                    holder.tvCode.setText("🧾 Đơn hàng #" + order.getOrderCode());
                    holder.tvStatus.setText(order.getStatus());
                    holder.tvDate.setText("🕒 " + order.getCreatedAt());
                    holder.tvSummary.setText(order.getItemsSummary());
                    holder.tvTotal.setText("Tổng: " + String.format(Locale.US, "%,.0f đ", order.getTotalAmount()).replace(",", "."));

                    holder.itemView.setOnClickListener(v -> {
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, OrderInvoiceFragment.newInstance(order))
                                .addToBackStack(null)
                                .commit();
                    });
                }

                @Override
                public int getItemCount() {
                    return orders.size();
                }
            });
        }
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvStatus, tvDate, tvSummary, tvTotal;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tvHistoryOrderCode);
            tvStatus = itemView.findViewById(R.id.tvHistoryStatus);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvSummary = itemView.findViewById(R.id.tvHistorySummary);
            tvTotal = itemView.findViewById(R.id.tvHistoryTotal);
        }
    }
}