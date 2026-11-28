package com.example.cybercompanion;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.AccelerateDecelerateInterpolator;

public class AnimatedPetView extends View {
    private final Bitmap sheet;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fadePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final int cellW, cellH;
    private float frameProgress = 0f;
    private float idlePhase = 0f;
    private float tapPulse = 0f;
    private ValueAnimator frameAnimator, idleAnimator, tapAnimator;

    public AnimatedPetView(Context context) {
        super(context);
        sheet = BitmapFactory.decodeResource(getResources(), R.drawable.pet_sheet);
        if (sheet == null) throw new IllegalStateException("pet_sheet.png не найден");
        cellW = sheet.getWidth() / 3;
        cellH = sheet.getHeight() / 3;
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        startAnimations();
    }

    private void startAnimations() {
        // Cross-fade between neighboring sprite cells instead of snapping every 850 ms.
        frameAnimator = ValueAnimator.ofFloat(0f, 9f);
        frameAnimator.setDuration(5400);
        frameAnimator.setRepeatCount(ValueAnimator.INFINITE);
        frameAnimator.setInterpolator(new LinearInterpolator());
        frameAnimator.addUpdateListener(a -> {
            frameProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        frameAnimator.start();

        // Subtle breathing/bobbing while idle.
        idleAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
        idleAnimator.setDuration(2600);
        idleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        idleAnimator.setInterpolator(new LinearInterpolator());
        idleAnimator.addUpdateListener(a -> {
            idlePhase = (float) a.getAnimatedValue();
            invalidate();
        });
        idleAnimator.start();
    }

    public void reactToTap() {
        if (tapAnimator != null) tapAnimator.cancel();
        tapAnimator = ValueAnimator.ofFloat(0f, 1f, 0f);
        tapAnimator.setDuration(420);
        tapAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        tapAnimator.addUpdateListener(a -> {
            tapPulse = (float) a.getAnimatedValue();
            invalidate();
        });
        tapAnimator.start();
    }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = (int) (180 * getResources().getDisplayMetrics().density + 0.5f);
        setMeasuredDimension(resolveSize(size, widthMeasureSpec), resolveSize(size, heightMeasureSpec));
    }

    private Rect cellRect(int frame) {
        int f = frame % 9;
        int col = f % 3, row = f / 3;
        return new Rect(col * cellW, row * cellH, (col + 1) * cellW, (row + 1) * cellH);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (sheet == null) return;

        int current = ((int) frameProgress) % 9;
        int next = (current + 1) % 9;
        float blend = frameProgress - (float) Math.floor(frameProgress);

        float bob = (float) Math.sin(idlePhase) * getResources().getDisplayMetrics().density * 2.2f;
        float breathe = 1f + (float) Math.sin(idlePhase) * 0.012f;
        float tapScale = 1f + tapPulse * 0.045f;
        float scale = breathe * tapScale;

        float w = getWidth() * scale;
        float h = getHeight() * scale;
        float left = (getWidth() - w) / 2f;
        float top = (getHeight() - h) / 2f + bob - tapPulse * getResources().getDisplayMetrics().density * 4f;
        RectF dst = new RectF(left, top, left + w, top + h);

        paint.setAlpha(255);
        canvas.drawBitmap(sheet, cellRect(current), dst, paint);
        if (blend > 0.02f) {
            fadePaint.setAlpha((int) (blend * 105)); // gentle, restrained cross-fade
            canvas.drawBitmap(sheet, cellRect(next), dst, fadePaint);
            fadePaint.setAlpha(255);
        }
    }

    @Override protected void onDetachedFromWindow() {
        if (frameAnimator != null) frameAnimator.cancel();
        if (idleAnimator != null) idleAnimator.cancel();
        if (tapAnimator != null) tapAnimator.cancel();
        super.onDetachedFromWindow();
    }
}
