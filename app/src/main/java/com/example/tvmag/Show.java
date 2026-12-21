package com.example.tvmag;

import java.io.Serializable;

public class Show implements Serializable {
    private String id;
    private String title;
    private String category;
    private int minutes;
    private String rec;



    public Show(String title, String category, int minutes, String rec) {
        this.title = title;
        this.category = category;
        this.minutes = minutes;
        this.rec = rec;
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

    public String getRec(){
        return rec;
    }
}
