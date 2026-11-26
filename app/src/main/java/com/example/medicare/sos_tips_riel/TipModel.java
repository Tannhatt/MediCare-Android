package com.example.medicare.sos_tips_riel;

import java.io.Serializable;

/**
 * Model đại diện cho một mẹo sức khỏe / hướng dẫn sơ cứu.
 * Implement Serializable để có thể truyền qua Intent giữa các Activity.
 */
public class TipModel implements Serializable {

    private int id;
    private String title;        // Tiêu đề mẹo
    private String shortDesc;    // Mô tả ngắn trên danh sách
    private String content;      // Nội dung chi tiết từng bước
    private String category;     // Nhóm: Sơ cứu, Bệnh thường gặp, Dinh dưỡng, Tập luyện
    private int iconResId;       // Resource ID icon vector
    private int imageResId;      // Resource ID hình minh họa (0 nếu không có)

    public TipModel(int id, String title, String shortDesc, String content,
                    String category, int iconResId, int imageResId) {
        this.id = id;
        this.title = title;
        this.shortDesc = shortDesc;
        this.content = content;
        this.category = category;
        this.iconResId = iconResId;
        this.imageResId = imageResId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getShortDesc() { return shortDesc; }
    public void setShortDesc(String shortDesc) { this.shortDesc = shortDesc; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }
}