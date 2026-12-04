package com.teamsi.cropdoctor.model;

public abstract class Crop {
    private final String name;

    protected Crop(String name) { this.name = name; }


    public String getName() { return name; }


    public abstract int getDisplayNameRes();

    public abstract int getPhotoTipRes();
}
