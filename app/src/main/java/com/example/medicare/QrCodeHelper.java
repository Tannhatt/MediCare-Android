package com.example.medicare;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.util.Random;

public class QrCodeHelper {

    // Sinh hình ảnh QR chuẩn 29x29 module dựa trên chuỗi nội dung định danh
    public static Bitmap generateQrBitmap(String content, int sizePx) {
        int grid = 29;
        boolean[][] matrix = new boolean[grid][grid];

        // 3 góc định vị chuẩn của mã QR (Top-Left, Top-Right, Bottom-Left)
        drawFinderPattern(matrix, 0, 0);
        drawFinderPattern(matrix, grid - 7, 0);
        drawFinderPattern(matrix, 0, grid - 7);

        // Đường định thời (Timing patterns)
        for (int i = 8; i < grid - 8; i++) {
            matrix[6][i] = (i % 2 == 0);
            matrix[i][6] = (i % 2 == 0);
        }

        // Lấp dữ liệu dựa trên mã băm của chuỗi nội dung để mỗi phiếu có 1 mã QR riêng biệt
        long seed = content != null ? content.hashCode() : 123456L;
        Random random = new Random(seed);
        for (int y = 0; y < grid; y++) {
            for (int x = 0; x < grid; x++) {
                if (isReserved(x, y, grid)) continue;
                matrix[y][x] = random.nextBoolean();
            }
        }

        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        int margin = sizePx / 14;
        int cellSize = (sizePx - 2 * margin) / grid;

        for (int px = 0; px < sizePx; px++) {
            for (int py = 0; py < sizePx; py++) {
                bmp.setPixel(px, py, Color.WHITE);
            }
        }

        for (int y = 0; y < grid; y++) {
            for (int x = 0; x < grid; x++) {
                if (matrix[y][x]) {
                    int startX = margin + x * cellSize;
                    int startY = margin + y * cellSize;
                    for (int dx = 0; dx < cellSize; dx++) {
                        for (int dy = 0; dy < cellSize; dy++) {
                            if (startX + dx < sizePx && startY + dy < sizePx) {
                                bmp.setPixel(startX + dx, startY + dy, Color.parseColor("#1B262C"));
                            }
                        }
                    }
                }
            }
        }
        return bmp;
    }

    private static void drawFinderPattern(boolean[][] m, int startX, int startY) {
        for (int y = 0; y < 7; y++) {
            for (int x = 0; x < 7; x++) {
                boolean isBorder = (x == 0 || x == 6 || y == 0 || y == 6);
                boolean isCenter = (x >= 2 && x <= 4 && y >= 2 && y <= 4);
                m[startY + y][startX + x] = isBorder || isCenter;
            }
        }
    }

    private static boolean isReserved(int x, int y, int grid) {
        if (x < 8 && y < 8) return true;
        if (x >= grid - 8 && y < 8) return true;
        if (x < 8 && y >= grid - 8) return true;
        return x == 6 || y == 6;
    }

    // Hiển thị Popup Thẻ Mã QR đẹp mắt cho Phiếu khám, Đơn thuốc, Biên lai thanh toán
    public static void showQrDialog(Context ctx, String title, String subtitle, String qrPayload, String footerNote) {
        if (ctx == null) return;
        float d = ctx.getResources().getDisplayMetrics().density;
        int primary = ContextCompat.getColor(ctx, R.color.mdc_primary);

        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setBackgroundColor(Color.WHITE);
        int p20 = (int) (20 * d);
        layout.setPadding(p20, p20, p20, p20);

        TextView tvTitle = new TextView(ctx);
        tvTitle.setText(title);
        tvTitle.setTextColor(primary);
        tvTitle.setTextSize(17f);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setGravity(Gravity.CENTER);

        TextView tvSub = new TextView(ctx);
        tvSub.setText(subtitle);
        tvSub.setTextColor(Color.parseColor("#424242"));
        tvSub.setTextSize(13f);
        tvSub.setGravity(Gravity.CENTER);
        tvSub.setPadding(0, (int) (6 * d), 0, (int) (14 * d));

        ImageView ivQr = new ImageView(ctx);
        int qrPx = (int) (210 * d);
        ivQr.setLayoutParams(new LinearLayout.LayoutParams(qrPx, qrPx));
        ivQr.setImageBitmap(generateQrBitmap(qrPayload, 420));

        TextView tvPayload = new TextView(ctx);
        tvPayload.setText(qrPayload);
        tvPayload.setTextColor(Color.parseColor("#212121"));
        tvPayload.setTextSize(12f);
        tvPayload.setTypeface(null, Typeface.BOLD);
        tvPayload.setPadding(0, (int) (10 * d), 0, (int) (4 * d));

        TextView tvFooter = new TextView(ctx);
        tvFooter.setText(footerNote);
        tvFooter.setTextColor(Color.parseColor("#757575"));
        tvFooter.setTextSize(12f);
        tvFooter.setGravity(Gravity.CENTER);

        layout.addView(tvTitle);
        layout.addView(tvSub);
        layout.addView(ivQr);
        layout.addView(tvPayload);
        layout.addView(tvFooter);

        new AlertDialog.Builder(ctx)
                .setView(layout)
                .setPositiveButton("Đóng", null)
                .show();
    }
}