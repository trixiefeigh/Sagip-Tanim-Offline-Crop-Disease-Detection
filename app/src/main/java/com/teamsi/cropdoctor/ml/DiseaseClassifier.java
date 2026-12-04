package com.teamsi.cropdoctor.ml;

import android.graphics.Bitmap;
import com.teamsi.cropdoctor.model.Diagnosis;
import java.util.List;

public interface DiseaseClassifier {

    List<Diagnosis> classify(Bitmap image, int topK);

    List<Diagnosis> classify(Bitmap image, int topK, String cropFilter);

    void close();
}
