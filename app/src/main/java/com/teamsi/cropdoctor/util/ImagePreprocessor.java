package com.teamsi.cropdoctor.util;

import android.graphics.Bitmap;

public final class ImagePreprocessor {
    public static final int SIZE = 288;
    private static final int RESIZE_SHORTER_SIDE = 328;
    private static final float[] MEAN = {0.485f, 0.456f, 0.406f};
    private static final float[] STD = {0.229f, 0.224f, 0.225f};

    private ImagePreprocessor() {}

    public static float[] toNchw(Bitmap src) {
        int w = src.getWidth();
        int h = src.getHeight();
        float scale = (float) RESIZE_SHORTER_SIDE / Math.min(w, h);
        int nw = Math.max(RESIZE_SHORTER_SIDE, Math.round(w * scale));
        int nh = Math.max(RESIZE_SHORTER_SIDE, Math.round(h * scale));

        Bitmap resized = Bitmap.createScaledBitmap(src, nw, nh, true);
        int x0 = (nw - SIZE) / 2;
        int y0 = (nh - SIZE) / 2;
        Bitmap crop = Bitmap.createBitmap(resized, x0, y0, SIZE, SIZE);

        int[] px = new int[SIZE * SIZE];
        crop.getPixels(px, 0, SIZE, 0, 0, SIZE, SIZE);

        int plane = SIZE * SIZE;
        float[] out = new float[3 * plane];
        for (int i = 0; i < plane; i++) {
            int p = px[i];
            float r = ((p >> 16) & 0xFF) / 255f;
            float g = ((p >> 8) & 0xFF) / 255f;
            float b = (p & 0xFF) / 255f;
            out[i] = (r - MEAN[0]) / STD[0];
            out[plane + i] = (g - MEAN[1]) / STD[1];
            out[2 * plane + i] = (b - MEAN[2]) / STD[2];
        }
        return out;
    }
}