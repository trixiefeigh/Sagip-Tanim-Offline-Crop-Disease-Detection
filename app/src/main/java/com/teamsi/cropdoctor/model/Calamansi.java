package com.teamsi.cropdoctor.model;

import com.teamsi.cropdoctor.R;

public class Calamansi extends Crop {
    public Calamansi() { super("Calamansi"); }

    @Override
    public int getDisplayNameRes() { return R.string.crop_calamansi; }

    @Override
    public int getPhotoTipRes() { return R.string.tip_calamansi; }
}
