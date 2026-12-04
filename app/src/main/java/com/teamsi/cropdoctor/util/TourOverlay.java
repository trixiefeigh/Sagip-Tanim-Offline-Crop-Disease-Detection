package com.teamsi.cropdoctor.util;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.teamsi.cropdoctor.R;


public class TourOverlay extends FrameLayout {

    public static class Step {
        private final View target;
        private final int titleRes;
        private final int bodyRes;

        public Step(View target, int titleRes, int bodyRes) {
            this.target = target;
            this.titleRes = titleRes;
            this.bodyRes = bodyRes;
        }
    }

    private final Step[] steps;
    private final Paint dim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF hole = new RectF();
    private final LinearLayout card;
    private final TextView count, title, body, back, next;
    private int index = 0;

    private TourOverlay(Context c, Step[] steps) {
        super(c);
        this.steps = steps;
        setWillNotDraw(false);
        setClickable(true);
        dim.setColor(Color.argb(200, 0, 0, 0));

        card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(c, 20);
        card.setPadding(pad, pad, pad, pad);
        android.graphics.drawable.GradientDrawable bg = Ui.pill(c, Color.WHITE);
        bg.setCornerRadius(Ui.dp(c, 20));
        card.setBackground(bg);

        int forest = ContextCompat.getColor(c, R.color.cd_forest);
        count = text(c, 14, forest);
        title = text(c, 22, forest);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        body = text(c, 18, Color.DKGRAY);

        LinearLayout buttons = new LinearLayout(c);
        buttons.setGravity(Gravity.END);
        buttons.setPadding(0, Ui.dp(c, 16), 0, 0);
        TextView skip = button(c, forest);
        skip.setText(R.string.tour_skip);
        back = button(c, forest);
        back.setText(R.string.tour_back);
        next = button(c, Color.WHITE);
        next.setBackground(Ui.pill(c, forest));
        buttons.addView(skip);
        buttons.addView(back);
        buttons.addView(next);

        card.addView(count);
        card.addView(title);
        card.addView(body);
        card.addView(buttons);
        addView(card);

        skip.setOnClickListener(v -> close());
        back.setOnClickListener(v -> {
            index--;
            showStep();
        });
        next.setOnClickListener(v -> {
            if (index == steps.length - 1) {
                close();
            } else {
                index++;
                showStep();
            }
        });
    }

    public static void start(Activity activity, Step... steps) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        TourOverlay overlay = new TourOverlay(activity, steps);
        root.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.post(overlay::showStep);
    }

    private TextView text(Context c, int sp, int color) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setPadding(0, 0, 0, Ui.dp(c, 6));
        return t;
    }

    private TextView button(Context c, int color) {
        TextView t = new TextView(c);
        t.setTextSize(17);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(Ui.dp(c, 16), Ui.dp(c, 12), Ui.dp(c, 16), Ui.dp(c, 12));
        return t;
    }

    private void showStep() {
        Step step = steps[index];
        count.setText((index + 1) + " / " + steps.length);
        title.setText(step.titleRes);
        body.setText(step.bodyRes);
        back.setVisibility(index == 0 ? GONE : VISIBLE);
        next.setText(index == steps.length - 1 ? R.string.tour_done : R.string.tour_next);

        if (step.target != null) {
            step.target.requestRectangleOnScreen(
                    new Rect(0, 0, step.target.getWidth(), step.target.getHeight()), true);
        }
        post(() -> place(step.target));
    }

    private void place(View target) {
        int margin = Ui.dp(getContext(), 20);
        card.measure(
                MeasureSpec.makeMeasureSpec(getWidth() - margin * 2, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        int cardHeight = card.getMeasuredHeight();
        int top = (getHeight() - cardHeight) / 2;

        if (target == null) {
            hole.setEmpty();
        } else {
            int[] t = new int[2];
            int[] me = new int[2];
            target.getLocationInWindow(t);
            getLocationInWindow(me);
            float extra = Ui.dp(getContext(), 6);
            float left = t[0] - me[0];
            float y = t[1] - me[1];
            hole.set(left - extra, y - extra,
                    left + target.getWidth() + extra, y + target.getHeight() + extra);
            if (hole.bottom + margin + cardHeight < getHeight()) {
                top = (int) hole.bottom + margin;
            } else {
                top = Math.max(margin, (int) hole.top - margin - cardHeight);
            }
        }

        LayoutParams lp = new LayoutParams(getWidth() - margin * 2, LayoutParams.WRAP_CONTENT);
        lp.leftMargin = margin;
        lp.topMargin = top;
        card.setLayoutParams(lp);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        path.addRect(0, 0, getWidth(), getHeight(), Path.Direction.CW);
        if (!hole.isEmpty()) {
            float radius = Ui.dp(getContext(), 24);
            path.addRoundRect(hole, radius, radius, Path.Direction.CW);
        }
        canvas.drawPath(path, dim);
    }

    private void close() {
        ViewGroup parent = (ViewGroup) getParent();
        if (parent != null) parent.removeView(this);
    }
}
