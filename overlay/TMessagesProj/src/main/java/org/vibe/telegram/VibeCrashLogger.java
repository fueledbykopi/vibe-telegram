package org.vibe.telegram;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * VibeCrashLogger - Lightweight, zero-overhead uncaught exception recorder for Vibe Tele.
 *
 * Persists the exact stack trace synchronously before process termination and presents a
 * copyable diagnostic dialog on the next launch if a crash occurred.
 */
public final class VibeCrashLogger {

    private static final String PREFS_NAME = "vibe_crash_log";
    private static final String KEY_LAST_CRASH = "last_crash";
    private static final String KEY_PENDING = "pending_dialog";
    private static final int MAX_LOG_CHARS = 12000;

    private static volatile boolean installed = false;
    private static volatile boolean dialogShownThisSession = false;

    private VibeCrashLogger() {
    }

    public static void install(Context context) {
        if (installed || context == null) {
            return;
        }
        synchronized (VibeCrashLogger.class) {
            if (installed) {
                return;
            }
            final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                try {
                    recordCrash(appCtx, thread, throwable);
                } catch (Throwable ignored) {
                }
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
            installed = true;
        }
    }

    private static void recordCrash(Context ctx, Thread thread, Throwable t) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder sb = new StringBuilder();
        sb.append("Vibe Tele Crash Report\n");
        sb.append("Time: ").append(time).append('\n');
        sb.append("Android SDK: ").append(Build.VERSION.SDK_INT).append(" (").append(Build.MODEL).append(")\n");
        sb.append("Thread: ").append(thread != null ? thread.getName() : "unknown").append('\n');
        sb.append("Theme: ").append(VibeConfig.activeThemePreset)
                .append(" | iOS UI: ").append(VibeConfig.whatsappIosUi).append("\n\n");
        sb.append(Log.getStackTraceString(t));

        String report = sb.toString();
        if (report.length() > MAX_LOG_CHARS) {
            report = report.substring(0, MAX_LOG_CHARS) + "\n...[truncated]";
        }

        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_LAST_CRASH, report)
                .putBoolean(KEY_PENDING, true)
                .commit();

        try {
            File dir = ctx.getExternalFilesDir(null);
            if (dir != null) {
                File out = new File(dir, "vibe_last_crash.txt");
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(report.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static String getLastCrashLog() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            return prefs.getString(KEY_LAST_CRASH, null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void clearLastCrashLog() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return;
        }
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .remove(KEY_LAST_CRASH)
                    .putBoolean(KEY_PENDING, false)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void showPendingCrashDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || dialogShownThisSession) {
            return;
        }
        try {
            SharedPreferences prefs = activity.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (!prefs.getBoolean(KEY_PENDING, false)) {
                return;
            }
            String report = prefs.getString(KEY_LAST_CRASH, null);
            prefs.edit().putBoolean(KEY_PENDING, false).apply();
            dialogShownThisSession = true;
            if (!TextUtils.isEmpty(report)) {
                AndroidUtilities.runOnUIThread(() -> showCrashDialog(activity, report), 400);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void showCrashDialog(Activity activity, String report) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        final String text = TextUtils.isEmpty(report) ? "No crash logs recorded." : report;
        try {
            ScrollView scroll = new ScrollView(activity);
            int pad = AndroidUtilities.dp(16);
            scroll.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));

            TextView tv = new TextView(activity);
            tv.setText(text);
            tv.setTextSize(11.5f);
            tv.setTypeface(Typeface.MONOSPACE);
            tv.setTextIsSelectable(true);
            tv.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            scroll.addView(tv);

            new AlertDialog.Builder(activity)
                    .setTitle("Vibe Tele Crash Report")
                    .setView(scroll)
                    .setPositiveButton("Copy Log", (d, w) -> {
                        try {
                            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                            if (cm != null) {
                                cm.setPrimaryClip(ClipData.newPlainText("Vibe Crash Log", text));
                                Toast.makeText(activity, "Crash log copied to clipboard!", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable ignored) {
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {
        }
    }
}
