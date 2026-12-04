package com.teamsi.cropdoctor.model;

public class Diagnosis {
    private final String rawLabel;
    private final String crop;
    private final String disease;
    private final float confidence;
    private final float cropConfidence;

    public Diagnosis(String rawLabel, float confidence) {
        this(rawLabel, confidence, confidence);
    }

    public Diagnosis(String rawLabel, float confidence, float cropConfidence) {
        String[] p = rawLabel.split("_{2,3}", 2);
        this.rawLabel = rawLabel;
        this.crop = p[0];
        this.disease = p.length > 1 ? p[1].replace('_', ' ') : "";
        this.confidence = Math.max(0f, Math.min(1f, confidence));
        this.cropConfidence = Math.max(0f, Math.min(1f, cropConfidence));
    }

    public String getRawLabel() { return rawLabel; }
    public String getCrop() { return crop; }
    public String getDisease() { return disease; }
    public float getConfidence() { return confidence; }
    public float getCropConfidence() { return cropConfidence; }
    public boolean isHealthy() { return disease.equalsIgnoreCase("Healthy"); }
    public boolean isNotACrop() { return crop.equals("Other"); }

    public Crop getCropType() { return CropRegistry.find(crop); }
}