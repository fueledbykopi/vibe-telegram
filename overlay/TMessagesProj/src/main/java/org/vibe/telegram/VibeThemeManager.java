package org.vibe.telegram;

import android.graphics.Color;
import android.graphics.Typeface;
import android.util.SparseIntArray;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.ui.ActionBar.Theme;

import java.util.Arrays;
import java.util.List;

/**
 * VibeThemeManager - High-performance, lock-free live theme engine for Vibe Telegram.
 *
 * Provides:
 *  - Clean, distinct "Vibe Default" appearance out of the box
 *  - 5 curated custom themes: GTA 6, Cyberpunk, Barbie, Sci-Fi, Batman
 *  - Custom accent color override, blur transparency alpha, bubble radius, and custom system fonts
 */
public final class VibeThemeManager {

    public static final class VibeThemePreset {
        public final String id;
        public final String title;
        public final String subtitle;
        public final boolean isDark;
        public final int primaryBg;
        public final int secondaryBg;
        public final int actionBarBg;
        public final int accentColor;
        public final int accentSecondary;
        public final int textPrimary;
        public final int textSecondary;
        public final int bubbleIn;
        public final int bubbleOut;
        public final int bubbleOutText;
        public final int wallpaperTop;
        public final int wallpaperBottom;
        public final int dividerColor;

        public VibeThemePreset(
                String id, String title, String subtitle, boolean isDark,
                int primaryBg, int secondaryBg, int actionBarBg,
                int accentColor, int accentSecondary,
                int textPrimary, int textSecondary,
                int bubbleIn, int bubbleOut, int bubbleOutText,
                int wallpaperTop, int wallpaperBottom, int dividerColor) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.isDark = isDark;
            this.primaryBg = primaryBg;
            this.secondaryBg = secondaryBg;
            this.actionBarBg = actionBarBg;
            this.accentColor = accentColor;
            this.accentSecondary = accentSecondary;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.bubbleIn = bubbleIn;
            this.bubbleOut = bubbleOut;
            this.bubbleOutText = bubbleOutText;
            this.wallpaperTop = wallpaperTop;
            this.wallpaperBottom = wallpaperBottom;
            this.dividerColor = dividerColor;
        }
    }

    public static final List<VibeThemePreset> PRESETS = Arrays.asList(
            // Clean & distinct Vibe default look (deep sleek slate-indigo + electric mint/indigo)
            new VibeThemePreset(
                    VibeConfig.THEME_VIBE_DEFAULT,
                    "Vibe Signature",
                    "Clean obsidian slate with electric indigo & aqua accents",
                    true,
                    0xFF10131C, 0xFF0A0C12, 0xFF151926,
                    0xFF6C7CFF, 0xFF00D4AA,
                    0xFFF3F6FF, 0xFF8C96B0,
                    0xFF1B2030, 0xFF4755E6, 0xFFFFFFFF,
                    0xFF0C101B, 0xFF151C30, 0xFF1E2436
            ),
            // 1. GTA 6 - Vice City Neon Sunset
            new VibeThemePreset(
                    VibeConfig.THEME_GTA6,
                    "GTA 6",
                    "Vice City sunset magenta, tropical cyan & palm twilight",
                    true,
                    0xFF140B21, 0xFF0D0717, 0xFF1D0F30,
                    0xFFFF2E93, 0xFF00F0FF,
                    0xFFFFF2FA, 0xFFC59AD4,
                    0xFF231338, 0xFFC81E78, 0xFFFFFFFF,
                    0xFF1A092B, 0xFF2B123D, 0xFF311A4D
            ),
            // 2. Cyberpunk - Night City 2077
            new VibeThemePreset(
                    VibeConfig.THEME_CYBERPUNK,
                    "Cyberpunk",
                    "Night City neon yellow, cyber cyan & carbon black",
                    true,
                    0xFF0B0D13, 0xFF06070B, 0xFF121622,
                    0xFFFCEE0A, 0xFF00F0FF,
                    0xFFF5F7FA, 0xFF8A99B8,
                    0xFF161B29, 0xFF1F2B3E, 0xFFFCEE0A,
                    0xFF090B12, 0xFF12192B, 0xFF222A3F
            ),
            // 3. Barbie - Dreamhouse Pink Luxe
            new VibeThemePreset(
                    VibeConfig.THEME_BARBIE,
                    "Barbie",
                    "Dreamhouse hot pink, pearl blush & rose-gold",
                    false,
                    0xFFFFF5FA, 0xFFFFE5F2, 0xFFFF3B9A,
                    0xFFE0218A, 0xFFFF6EB4,
                    0xFF2D1022, 0xFF8F5A78,
                    0xFFFFFFFF, 0xFFFFD1E8, 0xFF2D1022,
                    0xFFFFE3F1, 0xFFFFC2E2, 0xFFF5C8DF
            ),
            // 4. Sci-Fi - Quantum Orbital HUD
            new VibeThemePreset(
                    VibeConfig.THEME_SCIFI,
                    "Sci-Fi",
                    "Holographic quantum cyan, deep orbital navy & plasma teal",
                    true,
                    0xFF060E1D, 0xFF030812, 0xFF0B182E,
                    0xFF38BDF8, 0xFF10B981,
                    0xFFE6F6FF, 0xFF7CA4C4,
                    0xFF0E203B, 0xFF0B4F7A, 0xFFE6F9FF,
                    0xFF040A17, 0xFF0B2240, 0xFF122C4F
            ),
            // 5. Batman - Gotham Noir
            new VibeThemePreset(
                    VibeConfig.THEME_BATMAN,
                    "Batman",
                    "Gotham obsidian black, tactical charcoal & Bat-Signal gold",
                    true,
                    0xFF0A0B0E, 0xFF050608, 0xFF12141A,
                    0xFFF5B700, 0xFFD49B00,
                    0xFFECEFF4, 0xFF8A909E,
                    0xFF171A22, 0xFF282414, 0xFFF5D061,
                    0xFF08090C, 0xFF14161E, 0xFF1E212B
            )
    );

    private static volatile SparseIntArray colorCache = new SparseIntArray();
    private static volatile boolean cacheDirty = true;
    private static volatile boolean buildingCache = false;

    private VibeThemeManager() {
    }

    public static void markDirty() {
        cacheDirty = true;
    }

    public static VibeThemePreset findPreset(String id) {
        if (id == null || VibeConfig.THEME_STOCK.equals(id)) {
            return null;
        }
        for (VibeThemePreset p : PRESETS) {
            if (p.id.equals(id)) {
                return p;
            }
        }
        return PRESETS.get(0);
    }

    public static String getActiveThemeDisplayName() {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.unlockCustomThemes || VibeConfig.THEME_STOCK.equals(VibeConfig.activeThemePreset)) {
            return "Telegram Stock";
        }
        VibeThemePreset preset = findPreset(VibeConfig.activeThemePreset);
        return preset != null ? preset.title : "Vibe Signature";
    }

    public static void applyPreset(String presetId) {
        VibeConfig.setBoolean("unlockCustomThemes", !VibeConfig.THEME_STOCK.equals(presetId));
        VibeConfig.setString("activeThemePreset", presetId);
        rebuildCache();
        notifyThemeChanged();
    }

    public static void notifyThemeChanged() {
        AndroidUtilities.runOnUIThread(() -> {
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.didSetNewTheme, false);
        });
    }

    /**
     * Rebuilds the primitive {@link SparseIntArray} lookup table for O(log N), zero-GC color lookup
     * inside {@link Theme#getColor(int, boolean[], boolean)}.
     */
    public static void rebuildCache() {
        SparseIntArray map = new SparseIntArray(64);
        if (!VibeConfig.unlockCustomThemes || VibeConfig.THEME_STOCK.equals(VibeConfig.activeThemePreset)) {
            colorCache = map;
            return;
        }
        VibeThemePreset p = findPreset(VibeConfig.activeThemePreset);
        if (p == null) {
            colorCache = map;
            return;
        }

        final int accent = VibeConfig.customAccentColor != 0 ? (0xFF000000 | VibeConfig.customAccentColor) : p.accentColor;
        final int accentPressed = darken(accent, 0.85f);
        final int onActionBar = isColorLight(p.actionBarBg) ? 0xFF111111 : 0xFFFFFFFF;
        final int onAccent = isColorLight(accent) ? 0xFF111111 : 0xFFFFFFFF;

        // Apply optional blur/translucency alpha for floating/panel surfaces
        int panelAlpha = (int) (255 * (Math.max(55, Math.min(100, VibeConfig.customBlurAlpha)) / 100f));
        int panelBg = (p.actionBarBg & 0x00FFFFFF) | (panelAlpha << 24);

        // ActionBar
        map.put(Theme.key_actionBarDefault, p.actionBarBg);
        map.put(Theme.key_actionBarDefaultIcon, onActionBar);
        map.put(Theme.key_actionBarDefaultTitle, onActionBar);
        map.put(Theme.key_actionBarDefaultSubtitle, adjustAlpha(onActionBar, 0.72f));
        map.put(Theme.key_actionBarDefaultSelector, adjustAlpha(accent, 0.22f));

        // Window & Surfaces
        map.put(Theme.key_windowBackgroundWhite, p.primaryBg);
        map.put(Theme.key_windowBackgroundGray, p.secondaryBg);
        map.put(Theme.key_dialogBackground, p.primaryBg);
        map.put(Theme.key_divider, p.dividerColor);
        map.put(Theme.key_listSelector, adjustAlpha(accent, 0.14f));

        // Typography
        map.put(Theme.key_windowBackgroundWhiteBlackText, p.textPrimary);
        map.put(Theme.key_dialogTextBlack, p.textPrimary);
        map.put(Theme.key_windowBackgroundWhiteGrayText, p.textSecondary);
        map.put(Theme.key_windowBackgroundWhiteGrayText2, p.textSecondary);
        map.put(Theme.key_windowBackgroundWhiteGrayText3, p.textSecondary);
        map.put(Theme.key_windowBackgroundWhiteBlueText, accent);
        map.put(Theme.key_windowBackgroundWhiteBlueText2, accent);
        map.put(Theme.key_windowBackgroundWhiteBlueText4, accent);
        map.put(Theme.key_windowBackgroundWhiteBlueHeader, accent);
        map.put(Theme.key_windowBackgroundWhiteValueText, accent);
        map.put(Theme.key_windowBackgroundWhiteBlueIcon, accent);
        map.put(Theme.key_dialogTextBlue2, accent);
        map.put(Theme.key_dialogButton, accent);

        // Dialogs list & FAB
        map.put(Theme.key_chats_actionBackground, accent);
        map.put(Theme.key_chats_actionPressedBackground, accentPressed);
        map.put(Theme.key_chats_actionIcon, onAccent);
        map.put(Theme.key_chats_name, p.textPrimary);
        map.put(Theme.key_chats_message, p.textSecondary);
        map.put(Theme.key_chats_date, p.textSecondary);
        map.put(Theme.key_chats_unreadCounter, accent);
        map.put(Theme.key_chats_unreadCounterText, onAccent);
        map.put(Theme.key_chats_pinnedIcon, p.accentSecondary);
        map.put(Theme.key_chats_pinnedOverlay, adjustAlpha(accent, 0.08f));
        map.put(Theme.key_chats_sentCheck, p.accentSecondary);
        map.put(Theme.key_chats_sentReadCheck, p.accentSecondary);

        // Navigation Drawer
        map.put(Theme.key_chats_menuBackground, p.primaryBg);
        map.put(Theme.key_chats_menuItemText, p.textPrimary);
        map.put(Theme.key_chats_menuItemIcon, accent);
        map.put(Theme.key_chats_menuTopBackground, p.actionBarBg);
        map.put(Theme.key_chats_menuTopBackgroundCats, p.actionBarBg);
        map.put(Theme.key_chats_menuName, onActionBar);
        map.put(Theme.key_chats_menuPhone, adjustAlpha(onActionBar, 0.78f));
        map.put(Theme.key_chats_menuPhoneCats, adjustAlpha(onActionBar, 0.78f));

        // Chat Screen & Bubbles
        map.put(Theme.key_chat_inBubble, p.bubbleIn);
        map.put(Theme.key_chat_inBubbleSelected, blend(p.bubbleIn, accent, 0.25f));
        map.put(Theme.key_chat_outBubble, p.bubbleOut);
        map.put(Theme.key_chat_outBubbleSelected, blend(p.bubbleOut, accent, 0.30f));
        map.put(Theme.key_chat_messageTextIn, p.textPrimary);
        map.put(Theme.key_chat_messageTextOut, p.bubbleOutText);
        map.put(Theme.key_chat_inTimeText, p.textSecondary);
        map.put(Theme.key_chat_outTimeText, adjustAlpha(p.bubbleOutText, 0.75f));
        map.put(Theme.key_chat_inReplyLine, accent);
        map.put(Theme.key_chat_outReplyLine, p.accentSecondary);
        map.put(Theme.key_chat_inReplyNameText, accent);
        map.put(Theme.key_chat_outReplyNameText, p.accentSecondary);
        map.put(Theme.key_chat_messagePanelBackground, panelBg);
        map.put(Theme.key_chat_messagePanelText, p.textPrimary);
        map.put(Theme.key_chat_messagePanelHint, p.textSecondary);
        map.put(Theme.key_chat_messagePanelIcons, p.textSecondary);
        map.put(Theme.key_chat_messagePanelSend, accent);
        map.put(Theme.key_chat_topPanelBackground, panelBg);
        map.put(Theme.key_chat_topPanelClose, p.textSecondary);
        map.put(Theme.key_chat_topPanelLine, accent);
        map.put(Theme.key_chat_topPanelTitle, accent);
        map.put(Theme.key_chat_topPanelMessage, p.textPrimary);

        // Chat Wallpaper Gradients
        map.put(Theme.key_chat_wallpaper, p.wallpaperTop);
        map.put(Theme.key_chat_wallpaper_gradient_to1, p.wallpaperBottom);
        map.put(Theme.key_chat_wallpaper_gradient_to2, p.wallpaperTop);
        map.put(Theme.key_chat_wallpaper_gradient_to3, p.wallpaperBottom);

        // Switches & Controls
        map.put(Theme.key_switchTrack, adjustAlpha(p.textSecondary, 0.45f));
        map.put(Theme.key_switchTrackChecked, adjustAlpha(accent, 0.55f));
        map.put(Theme.key_switch2Track, adjustAlpha(p.textSecondary, 0.45f));
        map.put(Theme.key_switch2TrackChecked, accent);
        map.put(Theme.key_featuredStickers_addButton, accent);
        map.put(Theme.key_featuredStickers_addButtonPressed, accentPressed);
        map.put(Theme.key_featuredStickers_buttonText, onAccent);
        map.put(Theme.key_avatar_backgroundActionBarBlue, p.actionBarBg);
        map.put(Theme.key_profile_actionBackground, accent);
        map.put(Theme.key_profile_actionIcon, onAccent);

        colorCache = map;
        cacheDirty = false;
    }

    /**
     * Ultra-fast color lookup called at the top of {@link Theme#getColor(int, boolean[], boolean)}.
     * Lazily builds the color table after Theme.<clinit> has completed.
     * Returns 0 if no Vibe override applies to {@code key}.
     */
    public static int resolveColorOverride(int key) {
        if (buildingCache) {
            return 0;
        }
        try {
            if (cacheDirty) {
                synchronized (VibeThemeManager.class) {
                    if (cacheDirty && !buildingCache) {
                        buildingCache = true;
                        try {
                            VibeConfig.ensureLoaded();
                            rebuildCache();
                        } finally {
                            buildingCache = false;
                        }
                    }
                }
            }
            SparseIntArray cache = colorCache;
            if (cache == null || cache.size() == 0) {
                return 0;
            }
            return cache.get(key, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Resolves optional custom system font override when called from {@link AndroidUtilities#getTypeface(String)}.
     * Returns null to keep stock Roboto/asset font.
     */
    public static Typeface resolveTypefaceOverride(String assetPath) {
        try {
            if (!VibeConfig.unlockCustomThemes || VibeConfig.customFontStyle == VibeConfig.FONT_SYSTEM_DEFAULT) {
                return null;
            }
            boolean isBold = assetPath != null && (assetPath.contains("medium") || assetPath.contains("bold"));
            boolean isItalic = assetPath != null && assetPath.contains("italic");
            int style = (isBold && isItalic) ? Typeface.BOLD_ITALIC
                    : (isBold ? Typeface.BOLD : (isItalic ? Typeface.ITALIC : Typeface.NORMAL));

            switch (VibeConfig.customFontStyle) {
                case VibeConfig.FONT_SANS_LIGHT:
                    return Typeface.create("sans-serif-light", style);
                case VibeConfig.FONT_MONOSPACE:
                    return Typeface.create(Typeface.MONOSPACE, style);
                case VibeConfig.FONT_SERIF:
                    return Typeface.create(Typeface.SERIF, style);
                case VibeConfig.FONT_CONDENSED:
                    return Typeface.create("sans-serif-condensed", style);
                default:
                    return null;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isColorLight(int color) {
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.62;
    }

    private static int adjustAlpha(int color, float factor) {
        int alpha = Math.round(Color.alpha(color) * factor);
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int darken(int color, float factor) {
        return Color.argb(
                Color.alpha(color),
                Math.max(0, Math.round(Color.red(color) * factor)),
                Math.max(0, Math.round(Color.green(color) * factor)),
                Math.max(0, Math.round(Color.blue(color) * factor)));
    }

    private static int blend(int c1, int c2, float ratio) {
        float inv = 1f - ratio;
        return Color.argb(
                255,
                Math.round(Color.red(c1) * inv + Color.red(c2) * ratio),
                Math.round(Color.green(c1) * inv + Color.green(c2) * ratio),
                Math.round(Color.blue(c1) * inv + Color.blue(c2) * ratio));
    }
}
