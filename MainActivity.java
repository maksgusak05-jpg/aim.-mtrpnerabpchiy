package com.panda.matreshka;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1); root.setPadding(dp(22),dp(26),dp(22),dp(22));
        root.setBackgroundColor(0xFF101522);
        TextView title = new TextView(this);
        title.setText("PANDA  /  MATRESHKA ASSIST");
        title.setTextColor(-1); title.setTextSize(21); title.setGravity(Gravity.CENTER);
        root.addView(title,new LinearLayout.LayoutParams(-1,dp(70)));
        TextView about = new TextView(this);
        about.setText("Собственный companion-overlay для Android 16.\\n\\nПоказывает настраиваемый визуальный круг и центральную метку поверх игры. Не читает память игры, не распознаёт игроков и не двигает прицел.");
        about.setTextColor(0xFFD1D5DB); about.setTextSize(15);
        about.setPadding(0,dp(14),0,dp(24)); root.addView(about);
        Button start = new Button(this); start.setText("Разрешить оверлей / Запустить");
        root.addView(start,new LinearLayout.LayoutParams(-1,dp(54)));
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName())));
            } else startService(new Intent(this,OverlayService.class));
        });
        Button stop = new Button(this); stop.setText("Остановить оверлей");
        root.addView(stop,new LinearLayout.LayoutParams(-1,dp(50)));
        stop.setOnClickListener(v -> stopService(new Intent(this,OverlayService.class)));
        setContentView(root);
    }
}
