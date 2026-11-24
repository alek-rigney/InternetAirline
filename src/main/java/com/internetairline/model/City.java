package com.internetairline.model;

public class City {
    int cityId;
    String title;
    String state;

    public City() {
    }

    public City(int cityId, String title, String state) {
        this.cityId = cityId;
        this.title = title;
        this.state = state;
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getDisplayName() {
        return title + ", " + state;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
