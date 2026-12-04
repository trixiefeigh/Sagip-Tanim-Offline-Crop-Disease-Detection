package com.teamsi.cropdoctor.model;

import org.json.JSONException;
import org.json.JSONObject;

public class ScanRecord {
    public static final String STATUS_HEALTHY = "healthy";
    public static final String STATUS_DISEASE = "disease";

    private final long id;
    private final String rawLabel;
    private final String displayName;
    private final float confidence;
    private final String status;
    private final String imageFile;
    public ScanRecord(long id, String rawLabel, String displayName,
                      float confidence, String status, String imageFile) {
        this.id = id;
        this.rawLabel = rawLabel;
        this.displayName = displayName;
        this.confidence = confidence;
        this.status = status;
        this.imageFile = imageFile;
    }

    public long getId() { return id; }
    public String getRawLabel() { return rawLabel; }
    public String getDisplayName() { return displayName; }
    public float getConfidence() { return confidence; }
    public String getStatus() { return status; }
    public String getImageFile() { return imageFile; }
    public boolean isHealthy() { return STATUS_HEALTHY.equals(status); }

    public String getCrop() {
        return rawLabel.split("_{2,3}", 2)[0];
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("label", rawLabel);
        o.put("name", displayName);
        o.put("confidence", confidence);
        o.put("status", status);
        o.put("image", imageFile);
        return o;
    }

    public static ScanRecord fromJson(JSONObject o) {
        return new ScanRecord(
                o.optLong("id"),
                o.optString("label"),
                o.optString("name"),
                (float) o.optDouble("confidence", 0),
                o.optString("status", STATUS_DISEASE),
                o.optString("image"));
    }
}
