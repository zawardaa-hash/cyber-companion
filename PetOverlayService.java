package com.example.cybercompanion;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.content.pm.ServiceInfo;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;

public class PetOverlayService extends Service {
    private WindowManager windowManager;
    private View petView;
    private WindowManager.LayoutParams params;
    private float downX, downY;
    private int startX, startY;
    private long downAt;
    private TextView bubble;
    private AnimatedPetView avatar;
    private final String[] lines = {
        "Эй! Ты здесь? ✨",
        "Хм, что тут у нас?",
        "Мне нравится это место.",
        "Не забудь сделать перерыв!",
        "О, ты снова здесь!"
    };
    private int lineIndex = 0;

    @Override public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Notification notification = new Notification.Builder(this, "pet_channel")
            .setContentTitle("Cyber Companion")
            .setContentText("Компаньон находится поверх экрана")
            .setSmallIcon(android.R.drawable.star_on)
            .setOngoing(true)
            .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(7, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(7, notification);
        }
        showPet();
    }

    private void showPet() {
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setPadding(8, 8, 8, 8);

        bubble = new TextView(this);
        bubble.setText("Привет! ✦");
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(12);
        bubble.setPadding(14, 8, 14, 8);
        GradientDrawable bubbleBg = new GradientDrawable();
        bubbleBg.setColor(Color.rgb(35, 44, 66));
        bubbleBg.setCornerRadius(24);
        bubble.setBackground(bubbleBg);
        container.addView(bubble);

        avatar = new AnimatedPetView(this);
        container.addView(avatar, new LinearLayout.LayoutParams(190, 230));
        petView = container;

        int overlayType = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 220;

        petView.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = params.x;
                    startY = params.y;
                    downAt = System.currentTimeMillis();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    params.x = startX + (int)(event.getRawX() - downX);
                    params.y = startY + (int)(event.getRawY() - downY);
                    windowManager.updateViewLayout(petView, params);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (System.currentTimeMillis() - downAt < 220
                        && Math.abs(event.getRawX() - downX) < 12
                        && Math.abs(event.getRawY() - downY) < 12) {
                        bubble.setText(lines[lineIndex++ % lines.length]);
                        if (avatar != null) avatar.reactToTap();
                    }
                    return true;
            }
            return false;
        });
        windowManager.addView(petView, params);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                "pet_channel", "Cyber Companion", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override public void onDestroy() {
        if (windowManager != null && petView != null) {
            try { windowManager.removeView(petView); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
