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

    
    public static final String DEFAULT_FIREBASE_AVATAR_URL =
            "https://ui-avatars.com/api/?name=Nhat+Tan&background=007A6E&color=fff&size=256&bold=true";

    private static final String PREF_NAME = "MediCare_UserSession";
    private static final String KEY_AVATAR_URL = "user_avatar_url";

    
    
    
    public static void loadAvatar(Context context, ImageView imageView) {
        if (context == null || imageView == null) return;

        
        imageView.setImageTintList(null);

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String customAvatarUrl = prefs.getString(KEY_AVATAR_URL, "");

        String finalUrl;
        if (customAvatarUrl != null && customAvatarUrl.startsWith("http")) {
            
            finalUrl = customAvatarUrl;
        } else {
            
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
                .diskCacheStrategy(DiskCacheStrategy.ALL) 
                .circleCrop()
                .placeholder(R.mipmap.ic_launcher_round)
                .error(R.mipmap.ic_launcher_round)
                .into(imageView);
    }

    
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