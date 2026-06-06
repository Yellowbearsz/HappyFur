package com.example.happyfur;

public class NotificationModel {
    private String level;
    private String title;
    private String message;
    private String detail;
    private String time;

    public NotificationModel() {}

    public NotificationModel(String level, String title, String message, String detail, String time) {
        this.level = level;
        this.title = title;
        this.message = message;
        this.detail = detail;
        this.time = time;
    }

    // Getter & Setter (Encapsulation)
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}
