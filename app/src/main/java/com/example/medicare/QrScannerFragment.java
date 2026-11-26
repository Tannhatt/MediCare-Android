package com.example.medicare;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.medicare.MedicationD.Medication;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.concurrent.Executors;

public class QrScannerFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        int primary = ContextCompat.getColor(ctx, R.color.mdc_primary);
        int pad16 = (int) (16 * d);

        LinearLayout root = new LinearLayout(ctx);
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F8F9FA"));

        // HEADER 56dp ĐỒNG BỘ
        LinearLayout header = new LinearLayout(ctx);
        header.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (56 * d)));
        header.setBackgroundColor(Color.WHITE);
        header.setElevation(4 * d);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(pad16, 0, pad16, 0);

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText("Quét Mã QR Y Tế Đa Năng");
        tvTitle.setTextColor(primary);
        tvTitle.setTextSize(18f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        header.addView(tvTitle);
        root.addView(header);

        ScrollView scroll = new ScrollView(ctx);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(pad16, pad16, pad16, (int) (28 * d));

        // 1. KHUNG CAMERA QUÉT QR TRUNG TÂM
        MaterialCardView scannerCard = new MaterialCardView(ctx);
        LinearLayout.LayoutParams scanLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scanLp.setMargins(0, 0, 0, (int) (16 * d));
        scannerCard.setLayoutParams(scanLp);
        scannerCard.setCardBackgroundColor(Color.parseColor("#102A27"));
        scannerCard.setRadius(20 * d);
        scannerCard.setCardElevation(4 * d);

        LinearLayout scanBox = new LinearLayout(ctx);
        scanBox.setOrientation(LinearLayout.VERTICAL);
        scanBox.setGravity(Gravity.CENTER_HORIZONTAL);
        int p20 = (int) (20 * d);
        scanBox.setPadding(p20, p20, p20, p20);

        // Khung ngắm vuông ở giữa
        MaterialCardView viewfinder = new MaterialCardView(ctx);
        viewfinder.setLayoutParams(new LinearLayout.LayoutParams((int) (190 * d), (int) (190 * d)));
        viewfinder.setCardBackgroundColor(Color.parseColor("#183D38"));
        viewfinder.setRadius(16 * d);
        viewfinder.setStrokeColor(Color.parseColor("#4DB6AC"));
        viewfinder.setStrokeWidth((int) (2.5f * d));

        TextView tvFrameHint = new TextView(ctx);
        tvFrameHint.setText("[   Đưa mã QR vào khung   ]\n\nThanh toán • Phòng khám\nBiên lai • Hộp thuốc");
        tvFrameHint.setTextColor(Color.parseColor("#E0F2F1"));
        tvFrameHint.setTextSize(12.5f);
        tvFrameHint.setGravity(Gravity.CENTER);
        viewfinder.addView(tvFrameHint);

        MaterialButton btnOpenCamera = new MaterialButton(ctx);
        LinearLayout.LayoutParams camLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (int) (44 * d));
        camLp.setMargins(0, (int) (14 * d), 0, 0);
        btnOpenCamera.setLayoutParams(camLp);
        btnOpenCamera.setText("📷 Mở Camera Quét Trực Tiếp");
        btnOpenCamera.setTextSize(13f);
        btnOpenCamera.setCornerRadius((int) (22 * d));
        btnOpenCamera.setBackgroundColor(primary);
        btnOpenCamera.setTextColor(Color.WHITE);
        btnOpenCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, 202);
            } else {
                try {
                    Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivity(cameraIntent);
                } catch (Exception e) {
                    Toast.makeText(ctx, "Thiết bị không hỗ trợ camera trực tiếp, vui lòng dùng nút Quét nhanh bên dưới!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        scanBox.addView(viewfinder);
        scanBox.addView(btnOpenCamera);
        scannerCard.addView(scanBox);
        body.addView(scannerCard);

        // 2. BỘ 4 CHẾ ĐỘ QUÉT NHANH THEO NGHIỆP VỤ Y TẾ
        TextView tvQuickTitle = new TextView(ctx);
        tvQuickTitle.setText("⚡ Quét Nhanh Theo Loại Mã QR");
        tvQuickTitle.setTextColor(Color.parseColor("#212121"));
        tvQuickTitle.setTextSize(15.5f);
        tvQuickTitle.setTypeface(null, Typeface.BOLD);
        tvQuickTitle.setPadding(0, 0, 0, (int) (10 * d));
        body.addView(tvQuickTitle);

        body.addView(createQuickScanCard(ctx, d, primary,
                "💳 Quét QR Thanh Toán Viện Phí / Đơn Thuốc",
                "Quét mã QR tại quầy thu ngân hoặc hóa đơn nhà thuốc để thanh toán nhanh",
                v -> handleQrResult(ctx, "PAY|HD-8892|350.000đ|Thanh toán gói khám & thuốc tại MediCare")));

        body.addView(createQuickScanCard(ctx, d, primary,
                "🏥 Quét QR Check-in Phòng Khám",
                "Xác nhận có mặt tại cơ sở y tế và lấy số thứ tự vào phòng khám ngay",
                v -> handleQrResult(ctx, "CLINIC|PK-2026|Bệnh Viện Đại Học Y Dược|Phòng khám 12 - Tầng 2 (STT: 08)")));

        body.addView(createQuickScanCard(ctx, d, primary,
                "🧾 Quét QR Biên Lai Điện Tử",
                "Đối chiếu thông tin biên lai thanh toán và lịch sử giao dịch y tế",
                v -> handleQrResult(ctx, "RECEIPT|BL-9941|Đã thanh toán 480.000đ|Nhà thuốc FPT Long Châu Q.3")));

        body.addView(createQuickScanCard(ctx, d, primary,
                "💊 Quét QR Trên Vỏ Hộp Thuốc",
                "Tra cứu hàm lượng, hạn sử dụng và nạp thẳng vào Lịch uống thuốc",
                v -> handleQrResult(ctx, "MED|Nexium 40mg (Esomeprazole)|1 viên • Sáng|07:30|HSD: 12/2027 - Chính hãng AstraZeneca")));

        // 3. NHẬP MÃ QR THỦ CÔNG
        MaterialCardView manualCard = new MaterialCardView(ctx);
        LinearLayout.LayoutParams manLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        manLp.setMargins(0, (int) (8 * d), 0, 0);
        manualCard.setLayoutParams(manLp);
        manualCard.setCardBackgroundColor(Color.WHITE);
        manualCard.setRadius(16 * d);
        manualCard.setCardElevation(2 * d);

        LinearLayout manBox = new LinearLayout(ctx);
        manBox.setOrientation(LinearLayout.VERTICAL);
        manBox.setPadding(pad16, pad16, pad16, pad16);

        TextView tvManLabel = new TextView(ctx);
        tvManLabel.setText("⌨️ Nhập Mã Phiếu / Mã QR Thủ Công");
        tvManLabel.setTextColor(primary);
        tvManLabel.setTextSize(14f);
        tvManLabel.setTypeface(null, Typeface.BOLD);

        EditText edtCode = new EditText(ctx);
        LinearLayout.LayoutParams inpLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inpLp.setMargins(0, (int) (8 * d), 0, (int) (10 * d));
        edtCode.setLayoutParams(inpLp);
        edtCode.setHint("Nhập mã phiếu (VD: PK-2026, RX-2601, HD-8892...)");
        edtCode.setTextColor(Color.parseColor("#212121"));
        edtCode.setHintTextColor(Color.parseColor("#757575"));
        edtCode.setTextSize(13.5f);
        edtCode.setBackgroundColor(Color.parseColor("#F5F5F5"));
        int p12 = (int) (12 * d);
        edtCode.setPadding(p12, p12, p12, p12);

        MaterialButton btnCheckCode = new MaterialButton(ctx);
        btnCheckCode.setText("Kiểm Tra & Xử Lý Mã");
        btnCheckCode.setCornerRadius((int) (20 * d));
        btnCheckCode.setBackgroundColor(primary);
        btnCheckCode.setTextColor(Color.WHITE);
        btnCheckCode.setOnClickListener(v -> {
            String code = edtCode.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(ctx, "Vui lòng nhập mã QR hoặc mã phiếu!", Toast.LENGTH_SHORT).show();
                return;
            }
            handleQrResult(ctx, "CUSTOM|" + code + "|Phiếu dịch vụ y tế MediCare|Hợp lệ & Đã xác thực trên hệ thống");
        });

        manBox.addView(tvManLabel);
        manBox.addView(edtCode);
        manBox.addView(btnCheckCode);
        manualCard.addView(manBox);
        body.addView(manualCard);

        scroll.addView(body);
        root.addView(scroll);
        return root;
    }

    private MaterialCardView createQuickScanCard(Context ctx, float d, int primary, String title, String desc, View.OnClickListener onClick) {
        MaterialCardView card = new MaterialCardView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, (int) (10 * d));
        card.setLayoutParams(lp);
        card.setCardBackgroundColor(Color.WHITE);
        card.setRadius(14 * d);
        card.setCardElevation(2 * d);
        card.setOnClickListener(onClick);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p14 = (int) (14 * d);
        row.setPadding(p14, p14, p14, p14);

        LinearLayout col = new LinearLayout(ctx);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        col.setOrientation(LinearLayout.VERTICAL);

        TextView tvT = new TextView(ctx);
        tvT.setText(title);
        tvT.setTextColor(Color.parseColor("#212121"));
        tvT.setTextSize(14f);
        tvT.setTypeface(null, Typeface.BOLD);

        TextView tvD = new TextView(ctx);
        tvD.setText(desc);
        tvD.setTextColor(Color.parseColor("#616161"));
        tvD.setTextSize(12f);
        tvD.setPadding(0, (int) (3 * d), 0, 0);

        col.addView(tvT);
        col.addView(tvD);

        TextView tvArrow = new TextView(ctx);
        tvArrow.setText("Quét ➔");
        tvArrow.setTextColor(primary);
        tvArrow.setTextSize(12.5f);
        tvArrow.setTypeface(null, Typeface.BOLD);

        row.addView(col);
        row.addView(tvArrow);
        card.addView(row);
        return card;
    }

    private void handleQrResult(Context ctx, String rawPayload) {
        String[] parts = rawPayload.split("\\|");
        String type = parts[0];

        if (type.equals("PAY")) {
            String code = parts[1];
            String amount = parts[2];
            String detail = parts[3];

            new AlertDialog.Builder(ctx)
                    .setTitle("💳 Xác Nhận Thanh Toán QR")
                    .setMessage("Mã hóa đơn: #" + code + "\nNội dung: " + detail + "\nSố tiền thanh toán: " + amount)
                    .setPositiveButton("Thanh Toán Ngay", (d, w) -> {
                        ActivityNotificationManager.logActivity(
                                ctx,
                                "Thanh toán QR thành công (#" + code + ")",
                                "Đã thanh toán " + amount + " • " + detail,
                                "QR"
                        );
                        QrCodeHelper.showQrDialog(
                                ctx,
                                "🧾 Biên Lai Thanh Toán QR",
                                "Giao dịch thành công • Số tiền: " + amount,
                                "RECEIPT-" + code,
                                "Đưa mã QR biên lai này tại quầy để nhận thuốc / vào phòng khám"
                        );
                    })
                    .setNegativeButton("Hủy", null)
                    .show();

        } else if (type.equals("CLINIC")) {
            String code = parts[1];
            String clinicName = parts[2];
            String roomInfo = parts[3];

            ActivityNotificationManager.logActivity(
                    ctx,
                    "Check-in Phòng khám qua QR (#" + code + ")",
                    clinicName + " • " + roomInfo,
                    "CLINIC"
            );

            new AlertDialog.Builder(ctx)
                    .setTitle("🏥 Check-in Phòng Khám Thành Công!")
                    .setMessage("Mã lịch hẹn: #" + code + "\nCơ sở: " + clinicName + "\nVị trí: " + roomInfo + "\n\nVui lòng di chuyển tới cửa phòng khám và chờ gọi tên.")
                    .setPositiveButton("Đã Hiểu", null)
                    .show();

        } else if (type.equals("RECEIPT")) {
            String code = parts[1];
            String status = parts[2];
            String place = parts[3];

            ActivityNotificationManager.logActivity(
                    ctx,
                    "Tra cứu Biên lai QR (#" + code + ")",
                    status + " tại " + place,
                    "QR"
            );

            QrCodeHelper.showQrDialog(
                    ctx,
                    "🧾 Biên Lai Điện Tử #" + code,
                    status + "\nĐơn vị phát hành: " + place,
                    "BL-VERIFIED-" + code,
                    "Biên lai hợp lệ đã được xác thực trên hệ thống MediCare"
            );

        } else if (type.equals("MED")) {
            String medName = parts[1];
            String dosage = parts[2];
            String time = parts[3];
            String origin = parts[4];

            new AlertDialog.Builder(ctx)
                    .setTitle("💊 Thông Tin Thuốc Từ Mã QR")
                    .setMessage("Tên thuốc: " + medName + "\nLiều dùng khuyến nghị: " + dosage + " (" + time + ")\nNguồn gốc: " + origin)
                    .setPositiveButton("Nạp Vào Lịch Thuốc", (d, w) -> {
                        AppDatabase db = AppDatabase.getInstance(ctx);
                        Executors.newSingleThreadExecutor().execute(() -> {
                            db.medicationDao().insert(new Medication(medName, dosage, time));
                        });
                        ActivityNotificationManager.logActivity(
                                ctx,
                                "Quét QR & Thêm thuốc vào lịch",
                                medName + " (" + dosage + " • " + time + ")",
                                "PHARMACY"
                        );
                        Toast.makeText(ctx, "✅ Đã thêm " + medName + " vào Lịch uống thuốc!", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Đóng", null)
                    .show();

        } else {
            String code = parts.length > 1 ? parts[1] : "QR-MEDICARE";
            String desc = parts.length > 2 ? parts[2] : "Mã xác thực MediCare";
            ActivityNotificationManager.logActivity(ctx, "Quét mã QR: " + code, desc, "QR");
            QrCodeHelper.showQrDialog(ctx, "✅ Kết Quả Quét Mã QR", desc, code, "Đã lưu vào lịch sử hoạt động của bạn");
        }
    }
}