package com.example.medicare;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class NotificationsFragment extends Fragment {

    private LinearLayout listContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.content.Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int primaryColor = ContextCompat.getColor(ctx, R.color.mdc_primary);

        LinearLayout root = new LinearLayout(ctx);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F8F9FA"));

        // Header đồng bộ 56dp
        LinearLayout header = new LinearLayout(ctx);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * d)));
        header.setBackgroundColor(Color.WHITE);
        header.setElevation(4 * d);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding((int) (16 * d), 0, (int) (16 * d), 0);

        ImageView btnBack = new ImageView(ctx);
        btnBack.setLayoutParams(new LinearLayout.LayoutParams((int) (32 * d), (int) (32 * d)));
        btnBack.setPadding((int) (4 * d), (int) (4 * d), (int) (4 * d), (int) (4 * d));
        btnBack.setImageResource(android.R.drawable.ic_menu_revert);
        btnBack.setColorFilter(primaryColor);
        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        TextView tvTitle = new TextView(ctx);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMargins((int) (12 * d), 0, 0, 0);
        tvTitle.setLayoutParams(titleParams);
        tvTitle.setText("Thông Báo & Lịch Sử Hoạt Động");
        tvTitle.setTextColor(primaryColor);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView btnClear = new TextView(ctx);
        btnClear.setText("Xóa tất cả");
        btnClear.setTextColor(Color.parseColor("#D32F2F"));
        btnClear.setTextSize(12f);
        btnClear.setTypeface(null, Typeface.BOLD);
        btnClear.setOnClickListener(v -> new AlertDialog.Builder(ctx)
                .setTitle("Xóa lịch sử thông báo?")
                .setMessage("Toàn bộ nhật ký hoạt động sẽ được làm mới.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    ActivityNotificationManager.clearAllLogs(ctx);
                    renderLogs();
                    Toast.makeText(ctx, "Đã xóa lịch sử thông báo", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show());

        header.addView(btnBack);
        header.addView(tvTitle);
        header.addView(btnClear);

        ScrollView scrollView = new ScrollView(ctx);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        listContainer = new LinearLayout(ctx);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        int pad16 = (int) (16 * d);
        listContainer.setPadding(pad16, pad16, pad16, pad16);

        scrollView.addView(listContainer);
        root.addView(header);
        root.addView(scrollView);

        renderLogs();
        return root;
    }

    private void renderLogs() {
        if (listContainer == null || getContext() == null) return;
        listContainer.removeAllViews();
        android.content.Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;

        List<ActivityNotificationManager.LogItem> logs = ActivityNotificationManager.getAllLogs(ctx);
        for (ActivityNotificationManager.LogItem item : logs) {
            MaterialCardView card = new MaterialCardView(ctx);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, (int) (10 * d));
            card.setLayoutParams(lp);
            card.setCardBackgroundColor(Color.WHITE);
            card.setRadius(14 * d);
            card.setCardElevation(2 * d);

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.VERTICAL);
            int p14 = (int) (14 * d);
            row.setPadding(p14, p14, p14, p14);

            TextView tvTitle = new TextView(ctx);
            tvTitle.setText(item.title);
            tvTitle.setTextColor(Color.parseColor("#212121"));
            tvTitle.setTextSize(14.5f);
            tvTitle.setTypeface(null, Typeface.BOLD);

            TextView tvDetail = new TextView(ctx);
            tvDetail.setText(item.detail);
            tvDetail.setTextColor(Color.parseColor("#424242"));
            tvDetail.setTextSize(13f);
            tvDetail.setPadding(0, (int) (4 * d), 0, (int) (6 * d));

            TextView tvTime = new TextView(ctx);
            tvTime.setText(item.time);
            tvTime.setTextColor(Color.parseColor("#757575"));
            tvTime.setTextSize(11.5f);

            row.addView(tvTitle);
            row.addView(tvDetail);
            row.addView(tvTime);
            card.addView(row);
            listContainer.addView(card);

            card.setOnClickListener(v -> {
                if ("CLINIC".equalsIgnoreCase(item.type)) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new ClinicBookingHistoryFragment())
                            .addToBackStack(null)
                            .commit();
                } else if ("PRESCRIPTION".equalsIgnoreCase(item.type)) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new PrescriptionFragment())
                            .addToBackStack(null)
                            .commit();
                } else if ("DOCTOR".equalsIgnoreCase(item.type)) {
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, new DoctorBookingFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }
    }
}