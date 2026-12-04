package com.teamsi.cropdoctor.ml;

import android.graphics.Bitmap;
import com.teamsi.cropdoctor.model.Diagnosis;
import java.util.List;

public interface DiseaseClassifier {
    /** Awtomatikong alamin ang pananim at ang sakit (Auto). */
    List<Diagnosis> classify(Bitmap image, int topK);

    /**
     * Kapag pumili ang gumagamit ng pananim, hahanapin lang ang sakit sa loob ng pananim na iyon.
     * cropFilter ay ang susi ng pananim, halimbawa "Rice". Walang laman = Auto.
     */
    List<Diagnosis> classify(Bitmap image, int topK, String cropFilter);

    void close();
}
