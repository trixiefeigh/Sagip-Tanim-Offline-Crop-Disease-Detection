package com.teamsi.cropdoctor.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.Ui;
import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    private static final String TAG_ENGLISH = "en";
    private static final String TAG_TAGALOG = "fil";

    private MaterialCardView cardEnglish;
    private MaterialCardView cardTagalog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));

        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(R.string.settings_title);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(R.string.settings_subtitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        LinearLayout list = findViewById(R.id.languageList);
        cardEnglish = addOption(list, "EN", R.string.lang_english, R.string.lang_english_sub, TAG_ENGLISH);
        cardTagalog = addOption(list, "TL", R.string.lang_tagalog, R.string.lang_tagalog_sub, TAG_TAGALOG);
        showSelection(isTagalogNow());

        LinearLayout about = findViewById(R.id.aboutContainer);
        View aboutCard = getLayoutInflater().inflate(R.layout.view_info_card, about, false);
        ((ImageView) aboutCard.findViewById(R.id.infoIcon)).setImageResource(R.drawable.ic_info);
        ((TextView) aboutCard.findViewById(R.id.infoTitle)).setText(R.string.settings_about);
        ((TextView) aboutCard.findViewById(R.id.infoBody)).setText(R.string.settings_about_body);
        about.addView(aboutCard);

        MaterialButton replay = new MaterialButton(this);
        replay.setText(R.string.tour_replay);
        replay.setOnClickListener(v -> {
            getSharedPreferences("tour", MODE_PRIVATE).edit().putBoolean("seen", false).apply();
            startActivity(new Intent(this, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        });
        about.addView(replay);

        List<View> animated = new ArrayList<>();
        animated.add(findViewById(R.id.cardLanguage));
        animated.add(aboutCard);
        Anim.stagger(60, 100, animated.toArray(new View[0]));
    }

    private MaterialCardView addOption(LinearLayout parent, String code, int titleRes, int subRes, String tag) {
        MaterialCardView card = (MaterialCardView)
                getLayoutInflater().inflate(R.layout.item_language_option, parent, false);
        ((TextView) card.findViewById(R.id.txtCode)).setText(code);
        ((TextView) card.findViewById(R.id.txtLangTitle)).setText(titleRes);
        ((TextView) card.findViewById(R.id.txtLangSub)).setText(subRes);
        card.setOnClickListener(v -> chooseLanguage(tag));
        Anim.pressable(card);
        parent.addView(card);
        return card;
    }

    private boolean isTagalogNow() {
        String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
        return "fil".equals(lang) || "tl".equals(lang);
    }

    private void chooseLanguage(String tag) {
        boolean wantTagalog = TAG_TAGALOG.equals(tag);
        if (wantTagalog == isTagalogNow()) return;
        showSelection(wantTagalog);

        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
    }

    private void showSelection(boolean tagalog) {
        mark(cardEnglish, !tagalog);
        mark(cardTagalog, tagalog);
    }

    private void mark(MaterialCardView card, boolean selected) {
        card.setStrokeColor(ContextCompat.getColor(this, selected ? R.color.cd_forest : R.color.cd_line));
        card.findViewById(R.id.imgCheck).setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
    }
}
