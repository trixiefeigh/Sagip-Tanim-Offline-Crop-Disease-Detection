package com.teamsi.cropdoctor.model;

import com.teamsi.cropdoctor.R;

public class Guava extends Crop {
    public Guava() { super("Guava"); }

    @Override
    public int getDisplayNameRes() { return R.string.crop_guava; }

    @Override
    public int getPhotoTipRes() { return R.string.tip_guava; }
}
