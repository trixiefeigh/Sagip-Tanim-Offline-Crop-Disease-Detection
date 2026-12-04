package com.teamsi.cropdoctor.model;

import com.teamsi.cropdoctor.R;

public class Rice extends Crop {
    public Rice() { super("Rice"); }

    @Override
    public int getDisplayNameRes() { return R.string.crop_rice; }

    @Override
    public int getPhotoTipRes() { return R.string.tip_rice; }
}
