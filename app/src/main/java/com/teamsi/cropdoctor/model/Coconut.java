package com.teamsi.cropdoctor.model;

import com.teamsi.cropdoctor.R;

public class Coconut extends Crop {
    public Coconut() { super("Coconut"); }

    @Override
    public int getDisplayNameRes() { return R.string.crop_coconut; }

    @Override
    public int getPhotoTipRes() { return R.string.tip_coconut; }
}
