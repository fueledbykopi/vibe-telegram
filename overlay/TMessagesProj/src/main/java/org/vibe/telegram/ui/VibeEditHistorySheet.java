package org.vibe.telegram.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessageObject;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.vibe.telegram.VibeDatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * VibeEditHistorySheet - Clean modal viewer for archived message edit history versions.
 */
public final class VibeEditHistorySheet {

    private VibeEditHistorySheet() {
    }

    public static void show(Activity activity, MessageObject messageObject) {
        if (activity == null || messageObject == null || messageObject.messageOwner == null) {
            return;
        }
        VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
        List<VibeDatabaseHelper.EditRecord> history = db != null
                ? db.getEditHistory(messageObject.currentAccount, messageObject.getDialogId(), messageObject.getId())
                : null;

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(18);
        container.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(8));
        scroll.addView(container);

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        // Show current live version at top
        addEntry(activity, container, "Current Version",
                messageObject.messageOwner.message != null ? messageObject.messageOwner.message : "");

        if (history == null || history.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText("No previous edited versions archived yet for this message.");
            empty.setTextSize(14);
            empty.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            empty.setPadding(0, AndroidUtilities.dp(8), 0, AndroidUtilities.dp(8));
            container.addView(empty);
        } else {
            for (int i = 0; i < history.size(); i++) {
                VibeDatabaseHelper.EditRecord rec = history.get(i);
                String stamp = "Previous Version #" + (history.size() - i) + "  •  " + fmt.format(new Date(rec.editedAtMillis));
                addEntry(activity, container, stamp, rec.previousText);
            }
        }

        new AlertDialog.Builder(activity)
                .setTitle("Edit History  (#" + messageObject.getId() + ")")
                .setView(scroll)
                .setPositiveButton("Close", null)
                .show();
    }

    private static void addEntry(Activity activity, LinearLayout parent, String header, String body) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10));
        card.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(10);
        card.setLayoutParams(lp);

        TextView titleView = new TextView(activity);
        titleView.setText(header);
        titleView.setTextSize(12);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        card.addView(titleView);

        TextView textView = new TextView(activity);
        textView.setText(TextUtils.isEmpty(body) ? "(empty)" : body);
        textView.setTextSize(15);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setPadding(0, AndroidUtilities.dp(4), 0, 0);
        card.addView(textView);

        card.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && !TextUtils.isEmpty(body)) {
                cm.setPrimaryClip(ClipData.newPlainText("Vibe Edit History", body));
                Toast.makeText(activity, "Copied archived text", Toast.LENGTH_SHORT).show();
            }
        });

        parent.addView(card);
    }
}
