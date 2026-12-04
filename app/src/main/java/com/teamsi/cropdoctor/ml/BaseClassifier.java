package com.teamsi.cropdoctor.ml;

import android.graphics.Bitmap;
import com.teamsi.cropdoctor.model.Diagnosis;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseClassifier implements DiseaseClassifier {
    protected final List<String> labels;

    protected BaseClassifier(List<String> labels) {
        this.labels = labels;
    }

    /** Bawat subclass ay nagbabalik ng isang score bawat label. */
    protected abstract float[] predict(Bitmap image);

    /** Default: pinakamataas na score ang una. Puwedeng palitan ng subclass. */
    protected List<Diagnosis> rank(float[] scores, int topK) {
        List<Diagnosis> results = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            results.add(new Diagnosis(labels.get(i), scores[i]));
        }
        results.sort((a, b) -> Float.compare(b.getConfidence(), a.getConfidence()));
        return new ArrayList<>(results.subList(0, Math.min(topK, results.size())));
    }

    @Override
    public final List<Diagnosis> classify(Bitmap image, int topK) {
        return classify(image, topK, "");
    }

    @Override
    public final List<Diagnosis> classify(Bitmap image, int topK, String cropFilter) {
        float[] scores = predict(image);
        if (cropFilter != null && !cropFilter.isEmpty()) {
            List<Diagnosis> chosen = rankWithinCrop(scores, topK, cropFilter);
            if (!chosen.isEmpty()) return chosen;
        }
        return rank(scores, topK);
    }

    /**
     * Pumili na ang gumagamit ng pananim, kaya ang sakit lang sa loob nito ang titingnan.
     * - confidence ng sakit = bahagi ng score sa loob ng pananim (nagsusuma sa 100%).
     * - cropConfidence = kabuuang score ng piniling pananim, ibig sabihin gaano kasigurado
     *   ang model na iyon nga ang nasa larawan.
     * Walang laman ang ibinabalik kung walang label ang pananim na iyon.
     */
    protected List<Diagnosis> rankWithinCrop(float[] p, int topK, String crop) {
        List<Integer> idx = new ArrayList<>();
        float mass = 0f;
        for (int i = 0; i < labels.size(); i++) {
            if (cropKeyOf(labels.get(i)).equalsIgnoreCase(crop)) {
                idx.add(i);
                mass += p[i];
            }
        }
        List<Diagnosis> out = new ArrayList<>();
        if (idx.isEmpty() || mass <= 0f) return out;

        idx.sort((a, b) -> Float.compare(p[b], p[a]));
        for (int k = 0; k < Math.min(topK, idx.size()); k++) {
            int i = idx.get(k);
            out.add(new Diagnosis(labels.get(i), p[i] / mass, mass));
        }
        return out;
    }

    private static String cropKeyOf(String label) {
        return label.split("_{2,3}", 2)[0];
    }

    @Override
    public void close() {}
}