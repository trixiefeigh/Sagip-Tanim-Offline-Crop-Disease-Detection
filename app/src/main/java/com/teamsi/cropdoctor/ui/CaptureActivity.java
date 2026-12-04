package com.teamsi.cropdoctor.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.model.Crop;
import com.teamsi.cropdoctor.model.CropRegistry;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.Ui;
import java.io.File;

public class CaptureActivity extends AppCompatActivity {
    private static final String STATE_URI = "camera_uri";

    private Uri cameraUri;
    private ObjectAnimator pulseAnim;
    private ObjectAnimator leafAnim;

    private final ActivityResultLauncher<Uri> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), ok -> {
                if (ok && cameraUri != null) openResult(cameraUri);
            });

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) openResult(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capture);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));

        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(STATE_URI);
            if (saved != null) cameraUri = Uri.parse(saved);
        }

        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(R.string.capture_title);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(R.string.capture_subtitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        localizeCropChips();

        findViewById(R.id.btnCamera).setOnClickListener(v -> launchCamera());
        findViewById(R.id.btnGallery).setOnClickListener(v -> pickImage.launch("image/*"));
        Anim.pressable(findViewById(R.id.btnCamera));
        Anim.pressable(findViewById(R.id.btnGallery));

        Anim.stagger(100, 120, findViewById(R.id.cardFrame), findViewById(R.id.cropPicker), findViewById(R.id.buttonGroup));
        pulseAnim = Anim.pulse(findViewById(R.id.imgBrackets), 1.04f);
        leafAnim = Anim.floatLoop(findViewById(R.id.imgLeaf), 5);
    }


    private void localizeCropChips() {
        ChipGroup group = findViewById(R.id.chipsCrop);
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof Chip && child.getTag() != null) {
                Crop crop = CropRegistry.find(child.getTag().toString());
                if (crop != null) ((Chip) child).setText(crop.getDisplayNameRes());
            }
        }
    }

    private void launchCamera() {
        try {
            File dir = new File(getCacheDir(), "photos");
            dir.mkdirs();
            File file = File.createTempFile("leaf_", ".jpg", dir);
            cameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            takePhoto.launch(cameraUri);
        } catch (Exception e) {
            Toast.makeText(this, R.string.camera_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void openResult(Uri uri) {
        Intent i = new Intent(this, ResultActivity.class);
        i.putExtra(ResultActivity.EXTRA_IMAGE_URI, uri.toString());
        i.putExtra(ResultActivity.EXTRA_CROP_FILTER, selectedCrop());
        startActivity(i);
    }


    private String selectedCrop() {
        ChipGroup group = findViewById(R.id.chipsCrop);
        Chip chip = findViewById(group.getCheckedChipId());
        if (chip == null || chip.getTag() == null) return "";
        String tag = chip.getTag().toString();
        return "auto".equals(tag) ? "" : tag;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (cameraUri != null) outState.putString(STATE_URI, cameraUri.toString());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Anim.cancel(pulseAnim, leafAnim);
    }
}
