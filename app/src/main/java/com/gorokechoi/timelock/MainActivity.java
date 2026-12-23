package com.gorokechoi.timelock;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private Button enable;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        status = new TextView(this);
        status.setTextSize(20);
        status.setGravity(Gravity.CENTER);
        layout.addView(status);

        enable = new Button(this);
        enable.setText("접근성 권한 켜기");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(enable);
        setContentView(layout);
    }

    @Override protected void onResume() {
        super.onResume();
        String on = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        boolean enabled = on != null && on.contains(getPackageName() + "/");
        long min = Usage.today(this) / 60000;
        status.setText((enabled ? "차단 작동 중" : "아직 차단이 꺼져 있어요")
                + "\n오늘 사용: " + min + "분 / 60분");
        enable.setVisibility(enabled ? View.GONE : View.VISIBLE);
    }
}
