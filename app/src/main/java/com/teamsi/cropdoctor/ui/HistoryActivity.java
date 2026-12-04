package com.teamsi.cropdoctor.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.teamsi.cropdoctor.R;
import com.teamsi.cropdoctor.data.DiseaseRepository;
import com.teamsi.cropdoctor.data.HistoryRepository;
import com.teamsi.cropdoctor.model.DiseaseInfo;
import com.teamsi.cropdoctor.model.ScanRecord;
import com.teamsi.cropdoctor.util.Anim;
import com.teamsi.cropdoctor.util.Ui;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private HistoryRepository repo;
    private DiseaseRepository diseaseRepo;
    private LinearLayout listContainer;
    private View emptyState;
    private TextView headerAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        Ui.edgeToEdge(this);
        Ui.padTop(findViewById(R.id.headerContent));
        Ui.padBottom(findViewById(R.id.content));

        repo = new HistoryRepository(this);
        diseaseRepo = new DiseaseRepository(this);
        listContainer = findViewById(R.id.listContainer);
        emptyState = findViewById(R.id.emptyState);
        headerAction = findViewById(R.id.headerAction);

        ((TextView) findViewById(R.id.txtHeaderTitle)).setText(R.string.history_title);
        ((TextView) findViewById(R.id.txtHeaderSubtitle)).setText(R.string.history_subtitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        headerAction.setText(R.string.history_clear);
        headerAction.setOnClickListener(v -> confirmClear());
        findViewById(R.id.btnEmptyScan).setOnClickListener(v -> {
            startActivity(new Intent(this, CaptureActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<ScanRecord> records = repo.all();
        listContainer.removeAllViews();
        boolean empty = records.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        headerAction.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            Anim.fadeUp(emptyState, 80);
            return;
        }

        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT,
                getResources().getConfiguration().getLocales().get(0));
        List<View> animated = new ArrayList<>();
        for (ScanRecord r : records) {
            View row = getLayoutInflater().inflate(R.layout.item_history_row, listContainer, false);

            DiseaseInfo di = diseaseRepo.find(r.getRawLabel());
            String name = (di != null && !di.getName().isEmpty()) ? di.getName() : r.getDisplayName();
            String disease = r.isHealthy() ? getString(R.string.status_healthy) : name;
            ((TextView) row.findViewById(R.id.txtRowTitle))
                    .setText(Ui.cropLabel(this, r.getCrop()) + " \u00b7 " + disease);
            ((TextView) row.findViewById(R.id.txtRowDate)).setText(df.format(new Date(r.getId())));

            TextView chip = row.findViewById(R.id.txtRowChip);
            chip.setText(Math.round(r.getConfidence() * 100) + "%");
            chip.setBackground(Ui.pill(this, ContextCompat.getColor(this,
                    r.isHealthy() ? R.color.cd_healthy : R.color.cd_danger)));

            ImageView thumb = row.findViewById(R.id.imgThumb);
            if (!r.getImageFile().isEmpty()) {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inSampleSize = 2;
                Bitmap b = BitmapFactory.decodeFile(repo.imageFile(r).getAbsolutePath(), o);
                if (b != null) thumb.setImageBitmap(b);
            }

            row.setOnClickListener(v -> {
                if (r.isHealthy()) {
                    Toast.makeText(this, R.string.history_healthy_toast, Toast.LENGTH_SHORT).show();
                } else {
                    Intent i = new Intent(this, DiseaseDetailActivity.class);
                    i.putExtra(DiseaseDetailActivity.EXTRA_KEY, r.getRawLabel());
                    startActivity(i);
                }
            });
            Anim.pressable(row);
            listContainer.addView(row);
            if (animated.size() < 8) animated.add(row);
        }
        Anim.stagger(0, 60, animated.toArray(new View[0]));
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.history_clear_title)
                .setMessage(R.string.history_clear_message)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.history_clear_confirm, (d, w) -> {
                    repo.clear();
                    refresh();
                })
                .show();
    }
}
