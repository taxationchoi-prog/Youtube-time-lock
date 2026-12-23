package com.gorokechoi.timelock;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;

/** 오늘 사용 시간 저장. 날짜가 바뀌면 0부터 다시 센다. */
final class Usage {
    static final long LIMIT_MS = 30 * 60 * 1000L;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("usage", Context.MODE_PRIVATE);
    }

    static long today(Context c) {
        SharedPreferences p = prefs(c);
        return LocalDate.now().toString().equals(p.getString("date", "")) ? p.getLong("ms", 0) : 0;
    }

    static void add(Context c, long ms) {
        long total = today(c) + ms;
        prefs(c).edit().putString("date", LocalDate.now().toString()).putLong("ms", total).apply();
    }
}
