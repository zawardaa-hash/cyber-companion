package com.example.cybercompanion;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQUEST = 1001;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 48, 32, 32);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setBackgroundColor(Color.rgb(13, 17, 30));

        TextView title = new TextView(this);
        title.setText("CYBER COMPANION");
        title.setTextColor(Color.rgb(92, 245, 220));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView desc = new TextView(this);
        desc.setText("Твой маленький компаньон будет жить поверх экрана. Разреши отображение поверх других приложений, чтобы включить его.");
        desc.setTextColor(Color.WHITE);
        desc.setTextSize(16);
        desc.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.setMargins(0, 28, 0, 28);
        layout.addView(desc, dp);

        Button start = new Button(this);
        start.setText("ВКЛЮЧИТЬ ПЕРСОНАЖА");
        layout.addView(start, new LinearLayout.LayoutParams(-1, -2));

        Button stop = new Button(this);
        stop.setText("ВЫКЛЮЧИТЬ ПЕРСОНАЖА");
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 14, 0, 0);
        layout.addView(stop, sp);

        TextView note = new TextView(this);
        note.setText("Первая сборка: персонаж-плейсхолдер. В следующей версии можно добавить собственные спрайты и полноценные анимации.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(13);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.setMargins(0, 32, 0, 0);
        layout.addView(note, np);

        setContentView(layout);

        start.setOnClickListener(v -> enablePet());
        stop.setOnClickListener(v -> stopService(new Intent(this, PetOverlayService.class)));
    }

    private void enablePet() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, OVERLAY_REQUEST);
            return;
        }
        startPetService();
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_REQUEST && Settings.canDrawOverlays(this)) startPetService();
    }

    private void startPetService() {
        Intent service = new Intent(this, PetOverlayService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(service);
        else startService(service);
    }
}
