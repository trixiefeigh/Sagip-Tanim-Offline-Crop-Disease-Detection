package com.teamsi.cropdoctor.data;

import android.content.Context;
import com.teamsi.cropdoctor.model.DiseaseInfo;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class DiseaseRepository {
    private JSONObject root = new JSONObject();
    private final boolean tagalog;

    public DiseaseRepository(Context ctx) {
        String lang = ctx.getResources().getConfiguration().getLocales().get(0).getLanguage();
        tagalog = "fil".equals(lang) || "tl".equals(lang);
        try (InputStream in = ctx.getAssets().open("diseases.json")) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) bos.write(buf, 0, n);
            root = new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public DiseaseInfo find(String rawLabel) {
        JSONObject o = root.optJSONObject(rawLabel);
        if (o == null) return null;
        return new DiseaseInfo(
                pick(o, "name"),
                pick(o, "description"),
                pick(o, "symptoms"),
                withSource(pick(o, "management"), pick(o, "source")));
    }

    public List<String> keysForCrop(String crop) {
        List<String> keys = new ArrayList<>();
        Iterator<String> it = root.keys();
        while (it.hasNext()) {
            String k = it.next();
            if (k.startsWith(crop + "___")) keys.add(k);
        }
        Collections.sort(keys);
        return keys;
    }

    private static String withSource(String actions, String source) {
        return source.isEmpty() ? actions : actions + "\n\n" + source;
    }

    public int diseaseCount(String crop) {
        int count = 0;
        for (String key : keysForCrop(crop)) {
            if (!key.endsWith("___Healthy")) count++;
        }
        return count;
    }

    private String pick(JSONObject o, String field) {
        if (tagalog) {
            String t = text(o, field + "_fil");
            if (!t.trim().isEmpty()) return t;
        }
        return text(o, field);
    }

    private static String text(JSONObject o, String field) {
        JSONArray list = o.optJSONArray(field);
        if (list == null) return o.optString(field, "");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.length(); i++) {
            if (sb.length() > 0) sb.append('\n');
            sb.append("\u2022 ").append(list.optString(i));
        }
        return sb.toString();
    }
}
