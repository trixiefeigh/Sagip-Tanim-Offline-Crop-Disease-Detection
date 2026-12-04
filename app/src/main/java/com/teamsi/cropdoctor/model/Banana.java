package com.teamsi.cropdoctor.model;

import com.teamsi.cropdoctor.R;

public class Banana extends Crop {
    public Banana() { super("Banana"); }

    @Override
    public int getDisplayNameRes() { return R.string.crop_banana; }

    @Override
    public int getPhotoTipRes() { return R.string.tip_banana; }
}
