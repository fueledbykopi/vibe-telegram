package org.vibe.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.vibe.telegram.VibeConfig;
import org.vibe.telegram.VibeThemeManager;

/**
 * VibeThemePickerActivity - WhatsApp iOS-styled live visual theme gallery showcasing
 * WhatsApp iOS Dark & Light, Vibe Signature, and all 5 custom themes:
 *   GTA 6, Cyberpunk, Barbie, Sci-Fi, and Batman (plus Telegram Stock).
 *
 * Applies themes INSTANTLY across the entire app via {@link VibeThemeManager#applyPreset}
 * with full Paint, Drawable, Bubble, Wallpaper, and Fragment rebuild!
 */
public class VibeThemePickerActivity extends BaseFragment {

    private ScrollView scrollView;
    private LinearLayout cardsContainer;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setCastShadows(false);
        actionBar.setTitle("Vibe Themes");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        scrollView = new ScrollView(context);
        scrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        cardsContainer = new LinearLayout(context);
        cardsContainer.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        cardsContainer.setPadding(pad, pad, pad, pad);
        scrollView.addView(cardsContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        renderCards(context);
        fragmentView = scrollView;
        return fragmentView;
    }

    private void renderCards(Context context) {
        if (scrollView != null) {
            scrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        }
        cardsContainer.removeAllViews();
        String activeId = VibeConfig.unlockCustomThemes ? VibeConfig.activeThemePreset : VibeConfig.THEME_STOCK;

        for (VibeThemeManager.VibeThemePreset preset : VibeThemeManager.PRESETS) {
            cardsContainer.addView(buildPresetCard(context, preset, preset.id.equals(activeId)));
        }

        cardsContainer.addView(buildStockCard(context, VibeConfig.THEME_STOCK.equals(activeId)));
    }

    private View buildPresetCard(Context context, VibeThemeManager.VibeThemePreset preset, boolean selected) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{preset.wallpaperTop, preset.actionBarBg});
        bg.setCornerRadius(AndroidUtilities.dp(18));
        bg.setStroke(AndroidUtilities.dp(selected ? 2.5f : 1f), selected ? preset.accentColor : preset.dividerColor);
        card.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AndroidUtilities.dp(14);
        card.setLayoutParams(lp);

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(context);
        title.setText(preset.title + (selected ? "  ✓" : ""));
        title.setTextSize(17.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(preset.textPrimary);
        topRow.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        topRow.addView(makeDot(context, preset.accentColor));
        topRow.addView(makeDot(context, preset.accentSecondary));
        topRow.addView(makeDot(context, preset.bubbleOut));
        card.addView(topRow);

        TextView sub = new TextView(context);
        sub.setText(preset.subtitle);
        sub.setTextSize(13);
        sub.setTextColor(preset.textSecondary);
        sub.setPadding(0, AndroidUtilities.dp(4), 0, AndroidUtilities.dp(12));
        card.addView(sub);

        // Mini chat bubble preview
        LinearLayout previewRow = new LinearLayout(context);
        previewRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView inBubble = new TextView(context);
        inBubble.setText("Clean iOS vibe ✨");
        inBubble.setTextSize(12);
        inBubble.setTextColor(preset.textPrimary);
        inBubble.setPadding(AndroidUtilities.dp(11), AndroidUtilities.dp(6), AndroidUtilities.dp(11), AndroidUtilities.dp(6));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(preset.bubbleIn);
        inBg.setCornerRadius(AndroidUtilities.dp(14));
        inBubble.setBackground(inBg);
        previewRow.addView(inBubble);

        View spacer = new View(context);
        previewRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView outBubble = new TextView(context);
        outBubble.setText("Instant live theme ⚡");
        outBubble.setTextSize(12);
        outBubble.setTextColor(preset.bubbleOutText);
        outBubble.setPadding(AndroidUtilities.dp(11), AndroidUtilities.dp(6), AndroidUtilities.dp(11), AndroidUtilities.dp(6));
        GradientDrawable outBg = new GradientDrawable();
        outBg.setColor(preset.bubbleOut);
        outBg.setCornerRadius(AndroidUtilities.dp(14));
        outBubble.setBackground(outBg);
        previewRow.addView(outBubble);

        card.addView(previewRow);

        card.setOnClickListener(v -> {
            VibeConfig.setInt("customAccentColor", 0);
            VibeThemeManager.applyPreset(preset.id, parentLayout);
            Toast.makeText(context, "Applied " + preset.title + " theme", Toast.LENGTH_SHORT).show();
        });

        return card;
    }

    private View buildStockCard(Context context, boolean selected) {
        FrameLayout card = new FrameLayout(context);
        int pad = AndroidUtilities.dp(16);
        card.setPadding(pad, pad, pad, pad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        bg.setCornerRadius(AndroidUtilities.dp(16));
        bg.setStroke(AndroidUtilities.dp(selected ? 2 : 1), Theme.getColor(Theme.key_divider));
        card.setBackground(bg);

        TextView label = new TextView(context);
        label.setText("Telegram Stock Theme" + (selected ? "  ✓" : ""));
        label.setTextSize(15);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        card.addView(label);

        card.setOnClickListener(v -> {
            VibeThemeManager.applyPreset(VibeConfig.THEME_STOCK, parentLayout);
            Toast.makeText(context, "Restored Stock Telegram Theme", Toast.LENGTH_SHORT).show();
        });
        return card;
    }

    private View makeDot(Context context, int color) {
        View dot = new View(context);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(AndroidUtilities.dp(1), Color.argb(60, 255, 255, 255));
        dot.setBackground(d);
        int sz = AndroidUtilities.dp(16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(sz, sz);
        lp.leftMargin = AndroidUtilities.dp(6);
        dot.setLayoutParams(lp);
        return dot;
    }
}
