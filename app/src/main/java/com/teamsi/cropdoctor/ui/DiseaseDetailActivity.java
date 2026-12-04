package com.teamsi.cropdoctor.ui;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.data.DiseaseRepository;
import com.teamsi.cropdoctor.model.Crop;
import com.teamsi.cropdoctor.model.CropRegistry;
import com.teamsi.cropdoctor.model.DiseaseInfo;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.AssetPhotos;
import com.teamsi.cropdoctor.util.Ui;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DiseaseDetailActivity extends AppCompatActivity {
    public static final String EXTRA_KEY = "disease_key";
    private static final int PHOTO_MAX_SIDE_PX = 1200;

    private LinearLayout cards;
    private final List<View> animated = new ArrayList<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_disease_detail);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String key = getIntent().getStringExtra(EXTRA_KEY);
        if (key == null) {
            finish();
            return;
        }
        String[] parts = key.split("_{2,3}", 2);
        String cropName = parts[0];
        String fallback = parts.length > 1 ? parts[1].replace('_', ' ') : "";

        DiseaseInfo info = new DiseaseRepository(this).find(key);
        String name = (info != null && !info.getName().isEmpty()) ? info.getName() : fallback;
        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(name);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(Ui.cropLabel(this, cropName));

        cards = findViewById(R.id.cardsContainer);
        addExamplePhoto(key, name); // first card, so farmers can compare with their own leaf
        boolean any = false;
        if (info != null) {
            any |= addCard(R.drawable.ic_info, R.string.info_about, info.getDescription());
            any |= addCard(R.drawable.ic_eye, R.string.info_symptoms, info.getSymptoms());
            any |= addCard(R.drawable.ic_shield, R.string.info_actions, info.getActions());
        }
        if (!any) {
            addCard(R.drawable.ic_info, R.string.info_about, getString(R.string.info_coming_soon));
        }
        Crop crop = CropRegistry.find(cropName);
        if (crop != null) {
            addCard(R.drawable.ic_camera, R.string.info_photo, getString(crop.getPhotoTipRes()));
        }

        animated.add(findViewById(R.id.txtDisclaimer));
        Anim.stagger(60, 80, animated.toArray(new View[0]));
    }

    /** Sample photo card with a small credit line. Nothing is shown if the disease has no photo. */
    private void addExamplePhoto(String key, String diseaseName) {
        final String file = AssetPhotos.findFile(this, key);
        if (file == null) return;

        View card = getLayoutInflater().inflate(R.layout.view_example_photo, cards, false);
        ImageView photo = card.findViewById(R.id.imgExample);
        TextView creditText = card.findViewById(R.id.txtPhotoCredit);

        photo.setContentDescription(getString(R.string.photo_content_desc_fmt, diseaseName));
        String credit = AssetPhotos.credit(this, key);
        if (credit.isEmpty()) {
            // No specific owner filled in credits.json yet: show the general credit line.
            creditText.setText(R.string.photo_credit_default);
        } else {
            creditText.setText(getString(R.string.photo_credit_fmt, credit));
        }
        cards.addView(card);
        animated.add(card);

        // Decode off the main thread: some photos are several MB.
        worker.execute(() -> {
            try {
                Bitmap bmp = AssetPhotos.load(this, file, PHOTO_MAX_SIDE_PX);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    photo.setImageBitmap(bmp);
                    photo.animate().alpha(1f).setDuration(200).start();
                });
            } catch (IOException e) {
                runOnUiThread(() -> card.setVisibility(View.GONE));
            }
        });
    }

    private boolean addCard(int iconRes, int titleRes, String body) {
        if (body == null || body.trim().isEmpty()) return false;
        View card = getLayoutInflater().inflate(R.layout.view_info_card, cards, false);
        ((ImageView) card.findViewById(R.id.infoIcon)).setImageResource(iconRes);
        ((TextView) card.findViewById(R.id.infoTitle)).setText(titleRes);
        ((TextView) card.findViewById(R.id.infoBody)).setText(body);
        cards.addView(card);
        animated.add(card);
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        worker.shutdown();
    }
}