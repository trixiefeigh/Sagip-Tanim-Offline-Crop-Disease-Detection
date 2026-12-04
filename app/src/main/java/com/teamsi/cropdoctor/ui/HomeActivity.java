package com.teamsi.cropdoctor.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;
import com.google.android.material.card.MaterialCardView;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.data.DiseaseRepository;
import com.teamsi.cropdoctor.model.Crop;
import com.teamsi.cropdoctor.model.CropRegistry;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.TourOverlay;
import com.teamsi.cropdoctor.util.Ui;

public class HomeActivity extends AppCompatActivity {
    private ObjectAnimator leafAnim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.heroContent));
        Ui.padBottom(findViewById(R.id.body));
        Ui.padTop(findViewById(R.id.topBar));

        View btnScan = findViewById(R.id.btnScan);
        View btnHistory = findViewById(R.id.btnHistory);
        View btnAlmanac = findViewById(R.id.btnAlmanac);

        btnScan.setOnClickListener(v -> startActivity(new Intent(this, CaptureActivity.class)));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnAlmanac.setOnClickListener(v -> startActivity(new Intent(this, CropGuideActivity.class)));
        View btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        Anim.pressable(btnSettings);
        Anim.pressable(btnScan);
        Anim.pressable(btnHistory);
        Anim.pressable(btnAlmanac);

        buildCropCards();
        playIntro();
        leafAnim = Anim.floatLoop(findViewById(R.id.imgHeroLeaf), 8);
        chooseLanguageThenTour();
    }

    /** Sa unang bukas, pipili muna ng wika bago ipakita ang gabay. */
    private void chooseLanguageThenTour() {
        SharedPreferences prefs = getSharedPreferences("tour", MODE_PRIVATE);
        if (prefs.getBoolean("language_chosen", false)) {
            showTourOnFirstUse();
            return;
        }
        String[] choices = {"English", "Tagalog"};
        new AlertDialog.Builder(this)
                .setTitle("Choose language / Pumili ng wika")
                .setCancelable(false)
                .setItems(choices, (dialog, which) -> {
                    prefs.edit().putBoolean("language_chosen", true).apply();
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(which == 0 ? "en" : "fil"));
                    showTourOnFirstUse();
                })
                .show();
    }

    private void showTourOnFirstUse() {
        SharedPreferences prefs = getSharedPreferences("tour", MODE_PRIVATE);
        if (prefs.getBoolean("seen", false)) return;

        // Maghintay muna matapos ang animation (at ang pag-reload kapag nagpalit ng wika).
        findViewById(R.id.body).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            prefs.edit().putBoolean("seen", true).apply();
            TourOverlay.start(this,
                    new TourOverlay.Step(null,
                            R.string.tour_welcome_title, R.string.tour_welcome_body),
                    new TourOverlay.Step(findViewById(R.id.btnScan),
                            R.string.tour_scan_title, R.string.tour_scan_body),
                    new TourOverlay.Step(findViewById(R.id.btnHistory),
                            R.string.tour_history_title, R.string.tour_history_body),
                    new TourOverlay.Step(findViewById(R.id.btnAlmanac),
                            R.string.tour_guide_title, R.string.tour_guide_body),
                    new TourOverlay.Step(findViewById(R.id.btnSettings),
                            R.string.tour_settings_title, R.string.tour_settings_body));
        }, 1300);
    }

    private void buildCropCards() {
        DiseaseRepository repo = new DiseaseRepository(this);
        LinearLayout row = findViewById(R.id.cropRow);
        int[] pastels = {
                R.color.pastel_lime, R.color.pastel_peach, R.color.pastel_lavender,
                R.color.pastel_pink, R.color.pastel_mint};
        int i = 0;
        for (Crop crop : CropRegistry.all()) {
            MaterialCardView card = (MaterialCardView)
                    getLayoutInflater().inflate(R.layout.item_crop_card, row, false);
            card.setCardBackgroundColor(ContextCompat.getColor(this, pastels[i % pastels.length]));
            ((TextView) card.findViewById(R.id.txtCropName)).setText(getString(crop.getDisplayNameRes()));
            int count = repo.diseaseCount(crop.getName());
            ((TextView) card.findViewById(R.id.txtCropCount))
                    .setText(getString(R.string.crop_disease_count_fmt, count));
            card.setOnClickListener(v -> {
                Intent in = new Intent(this, CropGuideActivity.class);
                in.putExtra(CropGuideActivity.EXTRA_CROP, crop.getName());
                startActivity(in);
            });
            Anim.pressable(card);
            row.addView(card);
            i++;
        }
    }

    private void playIntro() {
        Anim.stagger(80, 70,
                findViewById(R.id.txtBadge), findViewById(R.id.logoCircle),
                findViewById(R.id.txtTitle), findViewById(R.id.txtTagline));
        Anim.stagger(420, 80,
                findViewById(R.id.btnScan), findViewById(R.id.rowShortcuts),
                findViewById(R.id.txtCropsTitle), findViewById(R.id.cropScroll),
                findViewById(R.id.cardTip));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Anim.cancel(leafAnim);
    }
}
