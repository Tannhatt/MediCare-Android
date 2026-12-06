package com.example.medicare;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class AvatarStorageHelper {

    // Dán Download URL tấm ảnh bạn vừa upload lên thư mục avatars/ trên Firebase Storage vào đây:
    public static final String DEFAULT_FIREBASE_AVATAR_URL =
            "https://ui-avatars.com/api/?name=Nhat+Tan&background=007A6E&color=fff&size=256&bold=true";

    private static final String PREF_NAME = "MediCare_UserSession";
    private static final String KEY_AVATAR_URL = "user_avatar_url";

    // Tải ảnh đại diện từ Firebase Storage (tự động cache Offline bằng Glide)
    // Tải ảnh đại diện từ URL / Firebase Storage (tự động cache Offline bằng Glide)
    // Tải ảnh đại diện động theo tên tài khoản từ Web Service API (tự động cache Offline bằng Glide)
    public static void loadAvatar(Context context, ImageView imageView) {
        if (context == null || imageView == null) return;

        // Xóa lớp phủ màu app:tint trong XML để hiển thị đúng màu ảnh từ API
        imageView.setImageTintList(null);

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String customAvatarUrl = prefs.getString(KEY_AVATAR_URL, "");

        String finalUrl;
        if (customAvatarUrl != null && customAvatarUrl.startsWith("http")) {
            // Ưu tiên dùng ảnh người dùng đã upload lên Firebase Storage (nếu có)
            finalUrl = customAvatarUrl;
        } else {
            // Tự động lấy tên người dùng đang đăng nhập để gọi REST API sinh ảnh đại diện cá nhân hóa
            String username = prefs.getString("logged_in_username", "MediCare User");
            String encodedName = "MediCare";
            try {
                encodedName = java.net.URLEncoder.encode(username.trim(), "UTF-8");
            } catch (Exception ignored) {}

            finalUrl = "https://ui-avatars.com/api/?name=" + encodedName
                    + "&background=007A6E&color=fff&size=256&bold=true";
        }

        Glide.with(context)
                .load(finalUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL) // Cache xuống đĩa để mất mạng vẫn hiển thị
                .circleCrop()
                .placeholder(R.mipmap.ic_launcher_round)
                .error(R.mipmap.ic_launcher_round)
                .into(imageView);
    }

    // (Tùy chọn) Upload ảnh mới từ thư viện điện thoại lên thư mục avatars/ của Firebase Storage
    public static void uploadAvatarToFirebase(Context context, Uri imageUri, String userId, ImageView targetView) {
        if (context == null || imageUri == null) return;

        StorageReference avatarRef = FirebaseStorage.getInstance()
                .getReference()
                .child("avatars/" + userId + ".jpg");

        Toast.makeText(context, "Đang tải ảnh đại diện lên Firebase Storage...", Toast.LENGTH_SHORT).show();

        avatarRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> avatarRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                    String newUrl = downloadUri.toString();
                    context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                            .edit()
                            .putString(KEY_AVATAR_URL, newUrl)
                            .apply();

                    loadAvatar(context, targetView);
                    Toast.makeText(context, "Đã lưu ảnh đại diện lên Firebase thành công!", Toast.LENGTH_SHORT).show();
                }))
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Lỗi upload Firebase: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}