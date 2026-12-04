package com.teamsi.cropdoctor.ml;

import android.graphics.Bitmap;
import java.util.Arrays;
import java.util.Random;

public class MockClassifier extends BaseClassifier {
    private final Random rng = new Random();

    public MockClassifier() {
        super(Arrays.asList(
                "Banana__Sigatoka", "Rice__Blast", "Guava__Scab",
                "Coconut__Bud_Rot", "Calamansi__Canker", "Other__Not_A_Crop"));
    }

    @Override
    protected float[] predict(Bitmap image) {
        float[] s = new float[labels.size()];
        float sum = 0f;
        for (int i = 0; i < s.length; i++) {
            s[i] = rng.nextFloat();
            sum += s[i];
        }
        int winner = rng.nextInt(s.length);
        s[winner] += 2f;
        sum += 2f;
        for (int i = 0; i < s.length; i++) s[i] /= sum;
        return s;
    }
}