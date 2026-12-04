package com.teamsi.cropdoctor.util;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import androidx.exifinterface.media.ExifInterface;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.json.JSONObject;

/**
 * Sample photos of each disease, stored in assets/images/.
 * The file is found by disease key (e.g. "Rice___Blast") with ANY extension
 * (.jpg, .jpeg, .png, .webp), and large photos are downsampled before decoding.
 * Credits live in assets/images/credits.json as { "Rice___Blast": "Owner / Source" }.
 */
public final class AssetPhotos {
    private static final String DIR = "images";
    private static final String CREDITS_FILE = "credits.json";

    private AssetPhotos() {}

    /** File name inside assets/images for this key, or null if there is no photo. */
    public static String findFile(Context ctx, String key) {
        try {
            String[] files = ctx.getAssets().list(DIR);
            if (files == null) return null;
            for (String f : files) {
                int dot = f.lastIndexOf('.');
                String stem = dot > 0 ? f.substring(0, dot) : f;
                if (stem.equalsIgnoreCase(key)) return f;
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    /** Decodes the photo so its longest side is about maxSidePx, honoring EXIF rotation. */
    public static Bitmap load(Context ctx, String fileName, int maxSidePx) throws IOException {
        AssetManager am = ctx.getAssets();
        String path = DIR + "/" + fileName;

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = am.open(path)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSidePx) sample *= 2;

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream in = am.open(path)) {
            bmp = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bmp == null) throw new IOException("Could not decode " + path);

        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = am.open(path)) {
            orientation = new ExifInterface(in).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        } catch (IOException | RuntimeException ignored) {
        }
        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:  m.postRotate(90);  break;
            case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180); break;
            case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270); break;
            default: return bmp;
        }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
    }

    /** Credit text for this photo from credits.json, or "" when none is filled in. */
    public static String credit(Context ctx, String key) {
        try (InputStream in = ctx.getAssets().open(DIR + "/" + CREDITS_FILE)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            JSONObject o = new JSONObject(new String(bos.toByteArray(), "UTF-8"));
            return o.optString(key, "").trim();
        } catch (Exception e) {
            return "";
        }
    }
}