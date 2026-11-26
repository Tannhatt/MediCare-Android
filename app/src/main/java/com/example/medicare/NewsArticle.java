package com.example.medicare;

import java.io.Serializable;

public class NewsArticle implements Serializable {
    private String id;
    private String title;
    private String category;
    private String summary;
    private String content;
    private String date;
    private String readTime;
    private String iconEmoji;
    private boolean isSaved;

    public NewsArticle(String id, String title, String category, String summary, String content, String date, String readTime, String iconEmoji) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.summary = summary;
        this.content = content;
        this.date = date;
        this.readTime = readTime;
        this.iconEmoji = iconEmoji;
        this.isSaved = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getSummary() { return summary; }
    public String getContent() { return content; }
    public String getDate() { return date; }
    public String getReadTime() { return readTime; }
    public String getIconEmoji() { return iconEmoji; }
    public boolean isSaved() { return isSaved; }
    public void setSaved(boolean saved) { isSaved = saved; }
}