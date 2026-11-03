package com.example.medicare.SOSTips;

import java.io.Serializable;

public class Tip implements Serializable {
    private String id;
    private String title;
    private String category;
    private String summary;
    private String readTime;
    private String icon;

    // Constructor đầy đủ cho giao diện sơ cứu mới
    public Tip(String id, String title, String category, String summary, String readTime, String icon) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.summary = summary;
        this.readTime = readTime;
        this.icon = icon;
    }

    // Constructor hỗ trợ tương thích mã cũ
    public Tip(String title, String summary, int imageResId) {
        this.id = String.valueOf(System.currentTimeMillis());
        this.title = title;
        this.category = "Mẹo y tế";
        this.summary = summary;
        this.readTime = "2 phút đọc";
        this.icon = "🚑";
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getSummary() { return summary; }
    public String getReadTime() { return readTime; }
    public String getIcon() { return icon; }
}