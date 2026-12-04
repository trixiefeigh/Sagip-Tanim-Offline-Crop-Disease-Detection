package com.teamsi.cropdoctor.data;

import android.content.Context;
import android.graphics.Bitmap;
import com.teamsi.cropdoctor.model.Diagnosis;
import com.teamsi.cropdoctor.model.ScanRecord;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;

public class HistoryRepository {
    private static final int MAX_RECORDS = 60;
    private static final int MAX_IMAGE_SIDE = 640;

    private final File jsonFile;
    private final File imageDir;

    public HistoryRepository(Context ctx) {
        File base = ctx.getApplicationContext().getFilesDir();
        jsonFile = new File(base, "history.json");
        imageDir = new File(base, "history");
        imageDir.mkdirs();
    }

    public synchronized List<ScanRecord> all() {
        List<ScanRecord> list = new ArrayList<>();
        if (!jsonFile.exists()) return list;
        try (FileInputStream in = new FileInputStream(jsonFile)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            JSONArray arr = new JSONArray(new String(bos.toByteArray(), "UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                list.add(ScanRecord.fromJson(arr.getJSONObject(i)));
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public synchronized ScanRecord add(Bitmap photo, Diagnosis d, String displayName, String status) {
        long id = System.currentTimeMillis();
        String fileName = id + ".jpg";
        try (FileOutputStream os = new FileOutputStream(new File(imageDir, fileName))) {
            scaleDown(photo).compress(Bitmap.CompressFormat.JPEG, 85, os);
        } catch (IOException e) {
            e.printStackTrace();
            fileName = "";
        }
        ScanRecord record = new ScanRecord(id, d.getRawLabel(), displayName,
                d.getConfidence(), status, fileName);

        List<ScanRecord> list = all();
        list.add(0, record);
        while (list.size() > MAX_RECORDS) {
            ScanRecord old = list.remove(list.size() - 1);
            imageFile(old).delete();
        }
        writeAll(list);
        return record;
    }

    public synchronized void clear() {
        for (ScanRecord r : all()) imageFile(r).delete();
        jsonFile.delete();
    }

    public File imageFile(ScanRecord r) {
        return new File(imageDir, r.getImageFile());
    }

    private void writeAll(List<ScanRecord> list) {
        try {
            JSONArray arr = new JSONArray();
            for (ScanRecord r : list) arr.put(r.toJson());
            File tmp = new File(jsonFile.getParentFile(), "history.tmp");
            try (FileOutputStream os = new FileOutputStream(tmp)) {
                os.write(arr.toString().getBytes("UTF-8"));
            }
            if (!tmp.renameTo(jsonFile)) {
                jsonFile.delete();
                tmp.renameTo(jsonFile);
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    private static Bitmap scaleDown(Bitmap src) {
        int longest = Math.max(src.getWidth(), src.getHeight());
        if (longest <= MAX_IMAGE_SIDE) return src;
        float scale = (float) MAX_IMAGE_SIDE / longest;
        return Bitmap.createScaledBitmap(src,
                Math.round(src.getWidth() * scale), Math.round(src.getHeight() * scale), true);
    }
}
