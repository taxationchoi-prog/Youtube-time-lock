package com.gorokechoi.timelock;

import android.accessibilityservice.AccessibilityService;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;

public class BlockService extends AccessibilityService {
    private static final String YOUTUBE = "com.google.android.youtube";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long last;
    private boolean wasVisible;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            check();
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onServiceConnected() {
        last = SystemClock.elapsedRealtime();
        handler.removeCallbacks(tick);
        handler.post(tick);
    }

    private void check() {
        long now = SystemClock.elapsedRealtime();
        if (wasVisible) Usage.add(this, now - last);
        last = now;

        boolean visible = false;
        boolean fullWindow = false; // PIP가 아닌 유튜브 창
        if (getSystemService(PowerManager.class).isInteractive()) {
            for (AccessibilityWindowInfo w : getWindows()) {
                AccessibilityNodeInfo root = w.getRoot();
                if (root == null || root.getPackageName() == null) continue;
                if (!YOUTUBE.contentEquals(root.getPackageName())) continue;
                visible = true;
                if (!w.isInPictureInPictureMode()) fullWindow = true;
            }
        }
        wasVisible = visible;

        if (fullWindow && Usage.today(this) >= Usage.LIMIT_MS) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            Toast.makeText(this, "오늘 유튜브 30분을 다 썼어요", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        check(); // 유튜브를 여는 순간 바로 확인
    }

    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
