package com.teamsi.cropdoctor.ml;

import android.content.Context;

public final class ClassifierProvider {
    private static DiseaseClassifier instance;

    private ClassifierProvider() {}

    public static synchronized DiseaseClassifier get(Context ctx) {
        if (instance == null) {
            try {
                instance = new OnnxDiseaseClassifier(ctx.getApplicationContext());
            } catch (Exception e) {
                throw new RuntimeException("Could not load the model", e);
            }
        }
        return instance;
    }
}
