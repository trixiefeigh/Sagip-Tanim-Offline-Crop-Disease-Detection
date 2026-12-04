package com.teamsi.cropdoctor.ui;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.data.DiseaseRepository;
import com.teamsi.cropdoctor.data.HistoryRepository;
import com.teamsi.cropdoctor.ml.ClassifierProvider;
import com.teamsi.cropdoctor.ml.DiseaseClassifier;
import com.teamsi.cropdoctor.model.Crop;
import com.teamsi.cropdoctor.model.Diagnosis;
import com.teamsi.cropdoctor.model.DiseaseInfo;
import com.teamsi.cropdoctor.model.ScanRecord;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.ImageUtils;
import com.teamsi.cropdoctor.util.Ui;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResultActivity extends AppCompatActivity {
    public static final String EXTRA_IMAGE_URI = "image_uri";
    public static final String EXTRA_CROP_FILTER = "crop_filter";
    private static final String TAG = "CropDoctor";
    private static final float MIN_CROP_CONFIDENCE = 0.80f;
    private static final float MIN_DISEASE_CONFIDENCE = 0.80f;
    private static final float MIN_CROP_CONFIDENCE_SELECTED = 0.80f;
    private static final long MIN_SCAN_TIME_MS = 1100;

    private enum State { HEALTHY, DISEASE, UNSURE, NOT_CROP }

    private static final class Outcome {
        final State state;
        final Diagnosis best;
        final String displayName;
        final DiseaseInfo info;

        Outcome(State state, Diagnosis best, String displayName, DiseaseInfo info) {
            this.state = state;
            this.best = best;
            this.displayName = displayName;
            this.info = info;
        }
    }

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private DiseaseRepository diseaseRepo;
    private HistoryRepository historyRepo;

    private View photoFrame, scanDim, scanLine, resultGroup, confidenceGroup, txtDisclaimer;
    private ImageView imagePreview, imgBrackets;
    private TextView txtAnalyzing, chipStatus, txtCrop, txtDisease, txtPercent, txtMessage;
    private LinearProgressIndicator progressConfidence;
    private LinearLayout infoContainer;
    private MaterialCardView statusCard;
    private View btnAgain, btnAlmanac;
    private ObjectAnimator scanAnim;
    private boolean scanStopped = false;
    private String cropFilter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));

        diseaseRepo = new DiseaseRepository(this);
        historyRepo = new HistoryRepository(this);

        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(R.string.result_title);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(R.string.result_subtitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        photoFrame = findViewById(R.id.photoFrame);
        imagePreview = findViewById(R.id.imagePreview);
        scanDim = findViewById(R.id.scanDim);
        scanLine = findViewById(R.id.scanLine);
        imgBrackets = findViewById(R.id.imgBrackets);
        txtAnalyzing = findViewById(R.id.txtAnalyzing);
        resultGroup = findViewById(R.id.resultGroup);
        statusCard = findViewById(R.id.statusCard);
        chipStatus = findViewById(R.id.chipStatus);
        txtCrop = findViewById(R.id.txtCrop);
        txtDisease = findViewById(R.id.txtDisease);
        confidenceGroup = findViewById(R.id.confidenceGroup);
        txtPercent = findViewById(R.id.txtPercent);
        progressConfidence = findViewById(R.id.progressConfidence);
        txtMessage = findViewById(R.id.txtMessage);
        infoContainer = findViewById(R.id.infoContainer);
        txtDisclaimer = findViewById(R.id.txtDisclaimer);
        btnAgain = findViewById(R.id.btnAgain);
        btnAlmanac = findViewById(R.id.btnAlmanac);

        btnAgain.setOnClickListener(v -> finish());
        Anim.pressable(btnAgain);
        Anim.pressable(btnAlmanac);

        photoFrame.post(this::startScanAnimation);

        String chosen = getIntent().getStringExtra(EXTRA_CROP_FILTER);
        cropFilter = chosen == null ? "" : chosen;

        String uriString = getIntent().getStringExtra(EXTRA_IMAGE_URI);
        if (uriString == null) {
            showError();
            return;
        }
        analyze(Uri.parse(uriString));
    }

    // analyze image

    private void analyze(Uri uri) {
        worker.execute(() -> {
            long started = SystemClock.elapsedRealtime();
            try {
                Bitmap bmp = ImageUtils.load(this, uri, 1024);
                DiseaseClassifier classifier = ClassifierProvider.get(this);
                List<Diagnosis> top = classifier.classify(bmp, 3, cropFilter);
                Outcome outcome = decide(top);

                if (outcome.state == State.HEALTHY || outcome.state == State.DISEASE) {
                    historyRepo.add(bmp, outcome.best, outcome.displayName,
                            outcome.state == State.HEALTHY
                                    ? ScanRecord.STATUS_HEALTHY : ScanRecord.STATUS_DISEASE);
                }

                long wait = MIN_SCAN_TIME_MS - (SystemClock.elapsedRealtime() - started);
                if (wait > 0) SystemClock.sleep(wait);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    show(bmp, top, outcome);
                });
            } catch (Exception e) {
                Log.e(TAG, "Analysis failed", e);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    showError();
                });
            }
        });
    }

    private String displayNameFor(Diagnosis d) {
        DiseaseInfo info = diseaseRepo.find(d.getRawLabel());
        return (info != null && !info.getName().isEmpty()) ? info.getName() : d.getDisease();
    }

    private Outcome decide(List<Diagnosis> top) {
        Diagnosis best = top.get(0);
        DiseaseInfo info = best.isNotACrop() ? null : diseaseRepo.find(best.getRawLabel());
        String name = displayNameFor(best);

        State state;
        if (best.isNotACrop()) {
            state = State.NOT_CROP;
        } else if (isCropUnsure(best) || best.getConfidence() < MIN_DISEASE_CONFIDENCE) {
            state = State.UNSURE;
        } else {
            state = best.isHealthy() ? State.HEALTHY : State.DISEASE;
        }
        return new Outcome(state, best, name, info);
    }

    /** Sa Auto lang: hindi sigurado ang model kung anong pananim ito. */
    /** Hindi sigurado ang model kung anong pananim ito. */
    private boolean isCropUnsure(Diagnosis d) {
        float min = cropFilter.isEmpty() ? MIN_CROP_CONFIDENCE : MIN_CROP_CONFIDENCE_SELECTED;
        return d.getCropConfidence() < min;
    }

    // show result

    private void show(Bitmap bmp, List<Diagnosis> top, Outcome o) {
        imagePreview.setImageBitmap(bmp);
        stopScanAnimation();
        txtAnalyzing.setVisibility(View.GONE);

        int colorRes;
        int statusRes;
        int iconRes;
        switch (o.state) {
            case HEALTHY:
                colorRes = R.color.cd_healthy; statusRes = R.string.status_healthy; iconRes = R.drawable.ic_check;
                break;
            case DISEASE:
                colorRes = R.color.cd_danger; statusRes = R.string.status_disease; iconRes = R.drawable.ic_alert;
                break;
            case UNSURE:
                colorRes = R.color.cd_warning; statusRes = R.string.status_unsure; iconRes = R.drawable.ic_help;
                break;
            default:
                colorRes = R.color.cd_neutral; statusRes = R.string.status_not_crop; iconRes = R.drawable.ic_help;
                break;
        }
        int color = ContextCompat.getColor(this, colorRes);

        chipStatus.setText(statusRes);
        chipStatus.setCompoundDrawablesRelativeWithIntrinsicBounds(iconRes, 0, 0, 0);
        TextViewCompat.setCompoundDrawableTintList(chipStatus,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.white)));
        chipStatus.setBackground(Ui.pill(this, color));

        Crop crop = o.best.getCropType();
        String tip = crop != null ? getString(crop.getPhotoTipRes()) : "";

        boolean cropUnsure = o.state == State.UNSURE && isCropUnsure(o.best);
        txtCrop.setVisibility(o.state == State.NOT_CROP || cropUnsure ? View.GONE : View.VISIBLE);
        txtCrop.setText(Ui.cropLabel(this, o.best.getCrop()));
        txtMessage.setVisibility(View.VISIBLE);

        boolean showConfidence = o.state == State.HEALTHY || o.state == State.DISEASE;
        confidenceGroup.setVisibility(showConfidence ? View.VISIBLE : View.GONE);

        switch (o.state) {
            case HEALTHY:
                txtDisease.setText(R.string.healthy_title);
                txtMessage.setText(R.string.healthy_message);
                break;
            case DISEASE:
                txtDisease.setText(o.displayName);
                txtMessage.setVisibility(View.GONE);
                break;
            case UNSURE:
                txtDisease.setText(cropUnsure ? R.string.unsure_crop_title : R.string.unsure_title);
                txtMessage.setText(getString(R.string.unsure_message, cropUnsure ? "" : tip));
                break;
            default:
                txtDisease.setText(R.string.not_crop_title);
                txtMessage.setText(R.string.not_crop_message);
                break;
        }

        // card of infos
        infoContainer.removeAllViews();
        if (o.state == State.DISEASE) {
            boolean any = false;
            if (o.info != null) {
                any |= addInfoCard(R.drawable.ic_info, R.string.info_about, o.info.getDescription());
                any |= addInfoCard(R.drawable.ic_eye, R.string.info_symptoms, o.info.getSymptoms());
                any |= addInfoCard(R.drawable.ic_shield, R.string.info_actions, o.info.getActions());
            }
            if (!any) {
                addInfoCard(R.drawable.ic_info, R.string.info_about, getString(R.string.info_coming_soon));
            }
        }
        if ((o.state == State.DISEASE || o.state == State.UNSURE) && !cropUnsure && top.size() > 1) {
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i < top.size(); i++) {
                Diagnosis d = top.get(i);
                if (sb.length() > 0) sb.append('\n');
                sb.append("\u2022 ").append(displayNameFor(d))
                  .append(" (").append(Math.round(d.getConfidence() * 100)).append("%)");
            }
            addInfoCard(R.drawable.ic_help, R.string.info_others, sb.toString());
        }

        txtDisclaimer.setVisibility(o.state == State.DISEASE ? View.VISIBLE : View.GONE);

        final String almanacKey = o.best.getRawLabel();
        if (o.state == State.DISEASE) {
            btnAlmanac.setVisibility(View.VISIBLE);
            btnAlmanac.setOnClickListener(v -> {
                Intent i = new Intent(this, DiseaseDetailActivity.class);
                i.putExtra(DiseaseDetailActivity.EXTRA_KEY, almanacKey);
                startActivity(i);
            });
        } else {
            btnAlmanac.setVisibility(View.GONE);
        }

        // progress bar precent
        progressConfidence.setIndicatorColor(color);
        final int percent = Math.round(o.best.getConfidence() * 100);
        progressConfidence.setProgress(0);

        resultGroup.setVisibility(View.VISIBLE);
        List<View> views = new ArrayList<>();
        views.add(statusCard);
        for (int i = 0; i < infoContainer.getChildCount(); i++) views.add(infoContainer.getChildAt(i));
        if (txtDisclaimer.getVisibility() == View.VISIBLE) views.add(txtDisclaimer);
        views.add(btnAgain);
        if (btnAlmanac.getVisibility() == View.VISIBLE) views.add(btnAlmanac);
        Anim.stagger(40, 90, views.toArray(new View[0]));

        if (showConfidence) {
            resultGroup.postDelayed(() -> {
                if (isFinishing() || isDestroyed()) return;
                Anim.countUp(txtPercent, percent);
                progressConfidence.setProgressCompat(percent, true);
            }, 300);
        }
    }

    private boolean addInfoCard(int iconRes, int titleRes, String body) {
        if (body == null || body.trim().isEmpty()) return false;
        View card = getLayoutInflater().inflate(R.layout.view_info_card, infoContainer, false);
        ((ImageView) card.findViewById(R.id.infoIcon)).setImageResource(iconRes);
        ((TextView) card.findViewById(R.id.infoTitle)).setText(titleRes);
        ((TextView) card.findViewById(R.id.infoBody)).setText(body);
        infoContainer.addView(card);
        return true;
    }

    private void showError() {
        stopScanAnimation();
        txtAnalyzing.setVisibility(View.VISIBLE);
        txtAnalyzing.setText(R.string.error_photo);
    }

    // scanning animation

    private void startScanAnimation() {
        if (scanStopped || isFinishing() || isDestroyed()) return;
        float travel = Math.max(0f, photoFrame.getHeight() - scanLine.getHeight());
        scanAnim = ObjectAnimator.ofFloat(scanLine, View.TRANSLATION_Y, 0f, travel);
        scanAnim.setDuration(1300);
        scanAnim.setRepeatCount(ValueAnimator.INFINITE);
        scanAnim.setRepeatMode(ValueAnimator.REVERSE);
        scanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        scanAnim.start();
    }

    private void stopScanAnimation() {
        if (scanStopped) return;
        scanStopped = true;
        Anim.cancel(scanAnim);
        for (View v : new View[]{scanLine, scanDim, imgBrackets}) {
            v.animate().alpha(0f).setDuration(300)
                    .withEndAction(() -> v.setVisibility(View.GONE)).start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Anim.cancel(scanAnim);
        worker.shutdown();
    }
}
