package com.teamsi.cropdoctor.ui;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.data.DiseaseRepository;
import com.teamsi.cropdoctor.model.Crop;
import com.teamsi.cropdoctor.model.CropRegistry;
import com.teamsi.cropdoctor.model.DiseaseInfo;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.Ui;
import java.util.ArrayList;
import java.util.List;

public class CropGuideActivity extends AppCompatActivity {
    public static final String EXTRA_CROP = "crop";

    private DiseaseRepository repo;
    private final List<TextView> chips = new ArrayList<>();
    private LinearLayout listContainer;
    private FrameLayout tipContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop_guide);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));

        repo = new DiseaseRepository(this);
        listContainer = findViewById(R.id.listContainer);
        tipContainer = findViewById(R.id.tipContainer);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        int total = 0;
        for (Crop c : CropRegistry.all()) total += repo.diseaseCount(c.getName());
        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(R.string.almanac_title);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(
                getString(R.string.almanac_subtitle_fmt, CropRegistry.all().size(), total));

        String wanted = getIntent().getStringExtra(EXTRA_CROP);
        Crop start = CropRegistry.all().get(0);
        LinearLayout chipRow = findViewById(R.id.chipRow);
        for (Crop c : CropRegistry.all()) {
            TextView chip = makeChip(getString(c.getDisplayNameRes()));
            chip.setOnClickListener(v -> select(c));
            chips.add(chip);
            chipRow.addView(chip);
            if (c.getName().equalsIgnoreCase(wanted)) start = c;
        }
        select(start);
    }

    private TextView makeChip(String label) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(16);
        t.setTypeface(t.getTypeface(), Typeface.BOLD);
        t.setPadding(Ui.dp(this, 22), Ui.dp(this, 11), Ui.dp(this, 22), Ui.dp(this, 11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(Ui.dp(this, 10));
        t.setLayoutParams(lp);
        Anim.pressable(t);
        return t;
    }

    private void styleChip(TextView t, boolean on) {
        t.setBackgroundResource(on ? R.drawable.bg_chip_on : R.drawable.bg_chip_off);
        t.setTextColor(ContextCompat.getColor(this, on ? R.color.white : R.color.cd_forest));
    }

    private void select(Crop crop) {
        List<Crop> crops = CropRegistry.all();
        for (int i = 0; i < chips.size(); i++) {
            styleChip(chips.get(i), crops.get(i) == crop);
        }


        tipContainer.removeAllViews();
        View tip = getLayoutInflater().inflate(R.layout.view_info_card, tipContainer, false);
        ((ImageView) tip.findViewById(R.id.infoIcon)).setImageResource(R.drawable.ic_camera);
        ((TextView) tip.findViewById(R.id.infoTitle)).setText(R.string.info_photo);
        ((TextView) tip.findViewById(R.id.infoBody)).setText(getString(crop.getPhotoTipRes()));
        tipContainer.addView(tip);

        listContainer.removeAllViews();
        List<String> keys = repo.keysForCrop(crop.getName());
        List<View> animated = new ArrayList<>();
        animated.add(tip);
        if (keys.isEmpty()) {
            View empty = getLayoutInflater().inflate(R.layout.view_info_card, listContainer, false);
            ((ImageView) empty.findViewById(R.id.infoIcon)).setImageResource(R.drawable.ic_info);
            ((TextView) empty.findViewById(R.id.infoTitle)).setText(R.string.almanac_title);
            ((TextView) empty.findViewById(R.id.infoBody)).setText(R.string.info_coming_soon);
            listContainer.addView(empty);
            animated.add(empty);
        }
        for (String key : keys) {
            DiseaseInfo info = repo.find(key);
            String fallback = key.split("_{2,3}", 2)[1].replace('_', ' ');
            String name = (info != null && !info.getName().isEmpty()) ? info.getName() : fallback;

            View card = getLayoutInflater().inflate(R.layout.item_disease_card, listContainer, false);
            ((TextView) card.findViewById(R.id.txtDiseaseName)).setText(name);
            card.setOnClickListener(v -> {
                Intent i = new Intent(this, DiseaseDetailActivity.class);
                i.putExtra(DiseaseDetailActivity.EXTRA_KEY, key);
                startActivity(i);
            });
            Anim.pressable(card);
            listContainer.addView(card);
            if (animated.size() < 8) animated.add(card);
        }
        Anim.stagger(0, 60, animated.toArray(new View[0]));
    }
}
