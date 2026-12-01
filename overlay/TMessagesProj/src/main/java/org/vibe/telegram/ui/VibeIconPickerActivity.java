package org.vibe.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.LauncherIconController;

/**
 * VibeIconPickerActivity - Clean WhatsApp iOS-styled visual launcher icon picker featuring
 * custom adaptive icons tailored to every Vibe theme (WhatsApp iOS, Vibe Signature, GTA 6,
 * Cyberpunk, Barbie, Sci-Fi, and Batman).
 */
public class VibeIconPickerActivity extends BaseFragment {

    private LinearLayout listContainer;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);
        actionBar.setTitle("App Icons");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        listContainer.setPadding(pad, pad, pad, pad);
        scroll.addView(listContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        renderIcons(context);
        fragmentView = scroll;
        return fragmentView;
    }

    private void renderIcons(Context context) {
        listContainer.removeAllViews();

        TextView header = new TextView(context);
        header.setText("THEME-MATCHED APP ICONS");
        header.setTextSize(12);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        header.setPadding(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(8), AndroidUtilities.dp(10));
        listContainer.addView(header);

        // Clean iOS grouped rounded card container
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        cardBg.setCornerRadius(AndroidUtilities.dp(16));
        card.setBackground(cardBg);

        LauncherIconController.LauncherIcon[] all = LauncherIconController.LauncherIcon.values();
        for (int i = 0; i < all.length; i++) {
            LauncherIconController.LauncherIcon icon = all[i];
            boolean enabled = LauncherIconController.isEnabled(icon);
            card.addView(buildIconRow(context, icon, enabled));
            if (i < all.length - 1) {
                View divider = new View(context);
                divider.setBackgroundColor(Theme.getColor(Theme.key_divider));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, AndroidUtilities.dp(0.6f)));
                dlp.leftMargin = AndroidUtilities.dp(76);
                card.addView(divider, dlp);
            }
        }
        listContainer.addView(card);

        TextView note = new TextView(context);
        note.setText("Your home screen launcher updates automatically within a few seconds after choosing an icon.");
        note.setTextSize(12.5f);
        note.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        note.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(12), AndroidUtilities.dp(10), AndroidUtilities.dp(16));
        listContainer.addView(note);
    }

    private View buildIconRow(Context context, LauncherIconController.LauncherIcon icon, boolean active) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = AndroidUtilities.dp(14);
        int vPad = AndroidUtilities.dp(11);
        row.setPadding(hPad, vPad, hPad, vPad);

        // Squircle iOS icon preview
        FrameLayout iconBox = new FrameLayout(context);
        int sz = AndroidUtilities.dp(48);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(sz, sz);
        iconLp.rightMargin = AndroidUtilities.dp(14);
        iconBox.setLayoutParams(iconLp);
        iconBox.setClipToOutline(true);
        iconBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), AndroidUtilities.dp(12));
            }
        });

        ImageView bgView = new ImageView(context);
        bgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try {
            bgView.setImageResource(icon.background);
        } catch (Throwable ignored) {
        }
        iconBox.addView(bgView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        ImageView fgView = new ImageView(context);
        fgView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        fgView.setScaleX(1.22f);
        fgView.setScaleY(1.22f);
        try {
            fgView.setImageResource(icon.foreground);
        } catch (Throwable ignored) {
        }
        iconBox.addView(fgView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        row.addView(iconBox);

        // Title + subtitle
        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(icon.title));
        title.setTextSize(16);
        title.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textCol.addView(title);

        TextView sub = new TextView(context);
        sub.setText(describeIcon(icon));
        sub.setTextSize(12.5f);
        sub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        textCol.addView(sub);

        row.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // iOS checkmark indicator
        TextView check = new TextView(context);
        check.setText(active ? "✓" : "");
        check.setTextSize(19);
        check.setTypeface(Typeface.DEFAULT_BOLD);
        check.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText));
        check.setPadding(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(4), 0);
        row.addView(check);

        row.setOnClickListener(v -> {
            try {
                LauncherIconController.setIcon(icon);
                renderIcons(context);
                Toast.makeText(context, "App icon changed to " + LocaleController.getString(icon.title), Toast.LENGTH_SHORT).show();
            } catch (Throwable t) {
                Toast.makeText(context, "Could not switch icon on this launcher", Toast.LENGTH_SHORT).show();
            }
        });
        return row;
    }

    private static String describeIcon(LauncherIconController.LauncherIcon icon) {
        switch (icon.name()) {
            case "VIBE_IOS": return "Latest WhatsApp iOS green bubble emblem";
            case "VIBE_GTA6": return "Vice City neon sunset gradient";
            case "VIBE_CYBERPUNK": return "Night City cyber yellow & hex frame";
            case "VIBE_BARBIE": return "Dreamhouse hot pink & pearl sparkle";
            case "VIBE_SCIFI": return "Quantum cyan orbital HUD ring";
            case "VIBE_BATMAN": return "Gotham noir obsidian & Bat-Signal gold";
            case "DEFAULT": return "Vibe Signature indigo & aqua wing";
            default: return "Classic Telegram icon";
        }
    }
}
