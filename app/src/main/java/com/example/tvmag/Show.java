package com.example.tvmag;

public class Show {
    private String id;
    private String title;
    private String category;
    private int minutes;

    public Show(String title, String category, int minutes) {
        this.title = title;
        this.category = category;
        this.minutes = minutes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getMinutes() {
        return minutes;
    }
}
