package org.vibe.telegram;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.SharedConfig;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * VibeConfig - Centralized, thread-safe SharedPreferences configuration store for Vibe Tele.
 *
 * All mod features are toggleable at runtime and can be cleanly restored to defaults via
 * {@link #resetAllMods()}.
 */
public final class VibeConfig {

    private static final String PREFS_NAME = "vibe_telegram_config";

    // Double-tap action constants
    public static final int DOUBLE_TAP_DEFAULT = 0;
    public static final int DOUBLE_TAP_REPLY = 1;
    public static final int DOUBLE_TAP_COPY = 2;
    public static final int DOUBLE_TAP_FORWARD = 3;
    public static final int DOUBLE_TAP_SAVE = 4;
    public static final int DOUBLE_TAP_NONE = 5;

    // AI Voice Provider constants
    public static final int VOICE_PROVIDER_WHISPER = 0;
    public static final int VOICE_PROVIDER_GEMINI = 1;

    // AI Translate Provider constants
    public static final int TRANSLATE_PROVIDER_GOOGLE_FREE = 0;
    public static final int TRANSLATE_PROVIDER_LIBRE = 1;
    public static final int TRANSLATE_PROVIDER_OPENAI = 2;
    public static final int TRANSLATE_PROVIDER_GEMINI = 3;

    // Custom font style constants
    public static final int FONT_SYSTEM_DEFAULT = 0;
    public static final int FONT_SANS_LIGHT = 1;
    public static final int FONT_MONOSPACE = 2;
    public static final int FONT_SERIF = 3;
    public static final int FONT_CONDENSED = 4;

    // Theme preset IDs
    public static final String THEME_STOCK = "stock";
    public static final String THEME_WHATSAPP_IOS_DARK = "whatsapp_ios_dark";
    public static final String THEME_WHATSAPP_IOS_LIGHT = "whatsapp_ios_light";
    public static final String THEME_VIBE_DEFAULT = "vibe_default";
    public static final String THEME_GTA6 = "gta6";
    public static final String THEME_CYBERPUNK = "cyberpunk";
    public static final String THEME_BARBIE = "barbie";
    public static final String THEME_SCIFI = "scifi";
    public static final String THEME_BATMAN = "batman";

    // Account limit constant (bypasses stock 3-account limit; synced with native tgnet Defines.h)
    public static final int MAX_VIBE_ACCOUNTS = 16;

    // ---------------- Privacy & Anti-Delete ----------------
    public static volatile boolean antiDeleteMessages = true;
    public static volatile boolean editHistoryLogger = true;
    public static volatile boolean ghostMode = false;
    public static volatile boolean ghostHideOnline = true;
    public static volatile boolean ghostHideReadReceipts = true;
    public static volatile boolean ghostHideTyping = true;
    public static volatile boolean disableStories = false;
    public static volatile boolean hidePhoneNumber = false;
    public static volatile boolean hiddenChatsEnabled = true;
    public static volatile boolean perChatPasscodeEnabled = true;
    public static volatile boolean bypassContentRestrictions = true;

    // ---------------- Media, Performance & Restrictions ----------------
    public static volatile boolean downloadSpeedBoost = true;
    public static volatile boolean bypassNoForwards = true;
    public static volatile boolean noSponsoredMessages = true;
    public static volatile boolean disableReactionsAndAnimEmoji = false;

    // ---------------- AI & Power-User Utilities ----------------
    public static volatile boolean aiVoiceTranscription = true;
    public static volatile int aiVoiceProvider = VOICE_PROVIDER_WHISPER;
    public static volatile String aiVoiceEndpoint = "https://api.openai.com/v1/audio/transcriptions";
    public static volatile String aiVoiceApiKey = "";
    public static volatile String aiVoiceModel = "whisper-1";

    public static volatile boolean aiAutoTranslate = true;
    public static volatile boolean aiTranslateOutgoing = false;
    public static volatile int aiTranslateProvider = TRANSLATE_PROVIDER_GOOGLE_FREE;
    public static volatile String aiTranslateEndpoint = "https://libretranslate.com/translate";
    public static volatile String aiTranslateApiKey = "";
    public static volatile String aiTranslateTargetLang = "en";

    public static volatile boolean unlimitedLocalPins = true;
    public static volatile boolean confirmBeforeCall = true;
    public static volatile int doubleTapAction = DOUBLE_TAP_REPLY;
    public static volatile boolean showIdAndDcInfo = true;
    public static volatile boolean unlimitedAccounts = true;

    // ---------------- UI/UX, WhatsApp iOS Style & Themes ----------------
    public static volatile boolean whatsappIosUi = true;
    public static volatile boolean autoMatchThemeIcon = false;
    public static volatile boolean unlockCustomThemes = true;
    public static volatile String activeThemePreset = THEME_WHATSAPP_IOS_DARK;
    public static volatile int customFontStyle = FONT_SYSTEM_DEFAULT;
    public static volatile int customBubbleRadius = 18;
    public static volatile int customBlurAlpha = 90; // 55-100%
    public static volatile int customAccentColor = 0; // 0 = use theme accent

    // ---------------- Runtime Session State (not persisted) ----------------
    public static volatile boolean showingHiddenChats = false;

    private static volatile boolean loaded = false;
    private static final Object LOCK = new Object();

    private VibeConfig() {
    }

    public static SharedPreferences getPrefs() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void ensureLoaded() {
        if (loaded) {
            return;
        }
        synchronized (LOCK) {
            if (loaded) {
                return;
            }
            try {
                SharedPreferences prefs = getPrefs();
                if (prefs == null) {
                    return;
                }
                // Privacy & Anti-Delete
                antiDeleteMessages = prefs.getBoolean("antiDeleteMessages", true);
                editHistoryLogger = prefs.getBoolean("editHistoryLogger", true);
                ghostMode = prefs.getBoolean("ghostMode", false);
                ghostHideOnline = prefs.getBoolean("ghostHideOnline", true);
                ghostHideReadReceipts = prefs.getBoolean("ghostHideReadReceipts", true);
                ghostHideTyping = prefs.getBoolean("ghostHideTyping", true);
                disableStories = prefs.getBoolean("disableStories", false);
                hidePhoneNumber = prefs.getBoolean("hidePhoneNumber", false);
                hiddenChatsEnabled = prefs.getBoolean("hiddenChatsEnabled", true);
                perChatPasscodeEnabled = prefs.getBoolean("perChatPasscodeEnabled", true);
                bypassContentRestrictions = prefs.getBoolean("bypassContentRestrictions", true);

                // Media & Performance
                downloadSpeedBoost = prefs.getBoolean("downloadSpeedBoost", true);
                bypassNoForwards = prefs.getBoolean("bypassNoForwards", true);
                noSponsoredMessages = prefs.getBoolean("noSponsoredMessages", true);
                disableReactionsAndAnimEmoji = prefs.getBoolean("disableReactionsAndAnimEmoji", false);

                // AI & Power-User
                aiVoiceTranscription = prefs.getBoolean("aiVoiceTranscription", true);
                aiVoiceProvider = prefs.getInt("aiVoiceProvider", VOICE_PROVIDER_WHISPER);
                aiVoiceEndpoint = prefs.getString("aiVoiceEndpoint", "https://api.openai.com/v1/audio/transcriptions");
                aiVoiceApiKey = prefs.getString("aiVoiceApiKey", "");
                aiVoiceModel = prefs.getString("aiVoiceModel", "whisper-1");

                aiAutoTranslate = prefs.getBoolean("aiAutoTranslate", true);
                aiTranslateOutgoing = prefs.getBoolean("aiTranslateOutgoing", false);
                aiTranslateProvider = prefs.getInt("aiTranslateProvider", TRANSLATE_PROVIDER_GOOGLE_FREE);
                aiTranslateEndpoint = prefs.getString("aiTranslateEndpoint", "https://libretranslate.com/translate");
                aiTranslateApiKey = prefs.getString("aiTranslateApiKey", "");
                aiTranslateTargetLang = prefs.getString("aiTranslateTargetLang", "en");

                unlimitedLocalPins = prefs.getBoolean("unlimitedLocalPins", true);
                confirmBeforeCall = prefs.getBoolean("confirmBeforeCall", true);
                doubleTapAction = prefs.getInt("doubleTapAction", DOUBLE_TAP_REPLY);
                showIdAndDcInfo = prefs.getBoolean("showIdAndDcInfo", true);
                unlimitedAccounts = prefs.getBoolean("unlimitedAccounts", true);

                // UI/UX & Themes
                whatsappIosUi = prefs.getBoolean("whatsappIosUi", true);
                autoMatchThemeIcon = prefs.getBoolean("autoMatchThemeIcon", false);
                unlockCustomThemes = prefs.getBoolean("unlockCustomThemes", true);
                activeThemePreset = prefs.getString("activeThemePreset", THEME_WHATSAPP_IOS_DARK);
                customFontStyle = prefs.getInt("customFontStyle", FONT_SYSTEM_DEFAULT);
                customBubbleRadius = prefs.getInt("customBubbleRadius", 18);
                customBlurAlpha = prefs.getInt("customBlurAlpha", 90);
                customAccentColor = prefs.getInt("customAccentColor", 0);

                VibeThemeManager.markDirty();
                loaded = true;
            } catch (Throwable ignored) {
                // Keep safe defaults if called during very early bootstrap
            }
        }
    }

    /**
     * Called safely from ApplicationLoader.postInitApplication() AFTER SharedConfig.loadConfig()
     * and NativeLoader.initNativeLibs() have completed.
     */
    public static void applyStartupOverrides() {
        ensureLoaded();
        try {
            if (unlockCustomThemes && customBubbleRadius >= 0) {
                SharedConfig.bubbleRadius = customBubbleRadius;
            }
            VibeThemeManager.markDirty();
        } catch (Throwable ignored) {
        }
    }

    public static void setBoolean(String key, boolean value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
        switch (key) {
            case "antiDeleteMessages": antiDeleteMessages = value; break;
            case "editHistoryLogger": editHistoryLogger = value; break;
            case "ghostMode": ghostMode = value; break;
            case "ghostHideOnline": ghostHideOnline = value; break;
            case "ghostHideReadReceipts": ghostHideReadReceipts = value; break;
            case "ghostHideTyping": ghostHideTyping = value; break;
            case "disableStories": disableStories = value; break;
            case "hidePhoneNumber": hidePhoneNumber = value; break;
            case "hiddenChatsEnabled": hiddenChatsEnabled = value; break;
            case "perChatPasscodeEnabled": perChatPasscodeEnabled = value; break;
            case "bypassContentRestrictions": bypassContentRestrictions = value; break;
            case "downloadSpeedBoost": downloadSpeedBoost = value; break;
            case "bypassNoForwards": bypassNoForwards = value; break;
            case "noSponsoredMessages": noSponsoredMessages = value; break;
            case "disableReactionsAndAnimEmoji": disableReactionsAndAnimEmoji = value; break;
            case "aiVoiceTranscription": aiVoiceTranscription = value; break;
            case "aiAutoTranslate": aiAutoTranslate = value; break;
            case "aiTranslateOutgoing": aiTranslateOutgoing = value; break;
            case "unlimitedLocalPins": unlimitedLocalPins = value; break;
            case "confirmBeforeCall": confirmBeforeCall = value; break;
            case "showIdAndDcInfo": showIdAndDcInfo = value; break;
            case "unlimitedAccounts": unlimitedAccounts = value; break;
            case "whatsappIosUi": whatsappIosUi = value; break;
            case "autoMatchThemeIcon": autoMatchThemeIcon = value; break;
            case "unlockCustomThemes":
                unlockCustomThemes = value;
                VibeThemeManager.markDirty();
                break;
            default: break;
        }
    }

    public static void setInt(String key, int value) {
        ensureLoaded();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putInt(key, value).apply();
        }
        switch (key) {
            case "aiVoiceProvider": aiVoiceProvider = value; break;
            case "aiTranslateProvider": aiTranslateProvider = value; break;
            case "doubleTapAction": doubleTapAction = value; break;
            case "customFontStyle": customFontStyle = value; break;
            case "customBubbleRadius":
                customBubbleRadius = Math.max(0, Math.min(24, value));
                SharedConfig.bubbleRadius = customBubbleRadius;
                break;
            case "customBlurAlpha":
                customBlurAlpha = Math.max(55, Math.min(100, value));
                VibeThemeManager.markDirty();
                break;
            case "customAccentColor":
                customAccentColor = value;
                VibeThemeManager.markDirty();
                break;
            default: break;
        }
    }

    public static void setString(String key, String value) {
        ensureLoaded();
        String safe = value == null ? "" : value.trim();
        SharedPreferences prefs = getPrefs();
        if (prefs != null) {
            prefs.edit().putString(key, safe).apply();
        }
        switch (key) {
            case "aiVoiceEndpoint": aiVoiceEndpoint = safe; break;
            case "aiVoiceApiKey": aiVoiceApiKey = safe; break;
            case "aiVoiceModel": aiVoiceModel = safe; break;
            case "aiTranslateEndpoint": aiTranslateEndpoint = safe; break;
            case "aiTranslateApiKey": aiTranslateApiKey = safe; break;
            case "aiTranslateTargetLang": aiTranslateTargetLang = safe.isEmpty() ? "en" : safe; break;
            case "activeThemePreset":
                activeThemePreset = safe.isEmpty() ? THEME_WHATSAPP_IOS_DARK : safe;
                VibeThemeManager.markDirty();
                break;
            default: break;
        }
    }

    // ---------------- Per-Chat Auto-Translate Set ----------------

    public static Set<Long> getAutoTranslateChats() {
        return readLongSet("auto_translate_chats");
    }

    public static boolean isAutoTranslateChat(long dialogId) {
        ensureLoaded();
        if (!aiAutoTranslate) {
            return false;
        }
        return getAutoTranslateChats().contains(dialogId);
    }

    public static void setAutoTranslateChat(long dialogId, boolean enabled) {
        Set<Long> set = new LinkedHashSet<>(getAutoTranslateChats());
        if (enabled) {
            set.add(dialogId);
        } else {
            set.remove(dialogId);
        }
        writeLongSet("auto_translate_chats", set);
    }

    // ---------------- Local Pinned Dialogs (also exposed via AgyConfig) ----------------

    public static Set<Long> getLocalPinnedDialogs(int account) {
        ensureLoaded();
        if (!unlimitedLocalPins) {
            return Collections.emptySet();
        }
        return readLongSet("local_pins_acc_" + account);
    }

    public static boolean isLocallyPinned(int account, long dialogId) {
        return getLocalPinnedDialogs(account).contains(dialogId);
    }

    public static void toggleLocalPin(int account, long dialogId) {
        Set<Long> pins = new LinkedHashSet<>(readLongSet("local_pins_acc_" + account));
        if (pins.contains(dialogId)) {
            pins.remove(dialogId);
        } else {
            pins.add(dialogId);
        }
        writeLongSet("local_pins_acc_" + account, pins);
    }

    // ---------------- Hidden Chats & Locked Chats ----------------

    public static Set<Long> getHiddenDialogs(int account) {
        ensureLoaded();
        if (!hiddenChatsEnabled) {
            return Collections.emptySet();
        }
        return readLongSet("hidden_dialogs_acc_" + account);
    }

    public static boolean isDialogHidden(int account, long dialogId) {
        return getHiddenDialogs(account).contains(dialogId);
    }

    public static void setDialogHidden(int account, long dialogId, boolean hidden) {
        Set<Long> set = new LinkedHashSet<>(readLongSet("hidden_dialogs_acc_" + account));
        if (hidden) {
            set.add(dialogId);
        } else {
            set.remove(dialogId);
        }
        writeLongSet("hidden_dialogs_acc_" + account, set);
    }

    public static Set<Long> getLockedDialogs(int account) {
        ensureLoaded();
        if (!perChatPasscodeEnabled) {
            return Collections.emptySet();
        }
        return readLongSet("locked_dialogs_acc_" + account);
    }

    public static boolean isDialogLocked(int account, long dialogId) {
        return getLockedDialogs(account).contains(dialogId);
    }

    public static void setDialogLocked(int account, long dialogId, boolean locked) {
        Set<Long> set = new LinkedHashSet<>(readLongSet("locked_dialogs_acc_" + account));
        if (locked) {
            set.add(dialogId);
        } else {
            set.remove(dialogId);
        }
        writeLongSet("locked_dialogs_acc_" + account, set);
    }

    // ---------------- Reset All Vibe Mods ----------------

    public static void resetAllMods() {
        synchronized (LOCK) {
            SharedPreferences prefs = getPrefs();
            if (prefs != null) {
                prefs.edit().clear().commit();
            }

            antiDeleteMessages = false;
            editHistoryLogger = false;
            ghostMode = false;
            ghostHideOnline = false;
            ghostHideReadReceipts = false;
            ghostHideTyping = false;
            disableStories = false;
            hidePhoneNumber = false;
            hiddenChatsEnabled = false;
            perChatPasscodeEnabled = false;
            bypassContentRestrictions = false;

            downloadSpeedBoost = false;
            bypassNoForwards = false;
            noSponsoredMessages = false;
            disableReactionsAndAnimEmoji = false;

            aiVoiceTranscription = false;
            aiVoiceProvider = VOICE_PROVIDER_WHISPER;
            aiVoiceEndpoint = "https://api.openai.com/v1/audio/transcriptions";
            aiVoiceApiKey = "";
            aiVoiceModel = "whisper-1";

            aiAutoTranslate = false;
            aiTranslateOutgoing = false;
            aiTranslateProvider = TRANSLATE_PROVIDER_GOOGLE_FREE;
            aiTranslateEndpoint = "https://libretranslate.com/translate";
            aiTranslateApiKey = "";
            aiTranslateTargetLang = "en";

            unlimitedLocalPins = false;
            confirmBeforeCall = false;
            doubleTapAction = DOUBLE_TAP_DEFAULT;
            showIdAndDcInfo = false;
            unlimitedAccounts = false;

            whatsappIosUi = false;
            autoMatchThemeIcon = false;
            unlockCustomThemes = false;
            activeThemePreset = THEME_STOCK;
            customFontStyle = FONT_SYSTEM_DEFAULT;
            customBubbleRadius = 17;
            customBlurAlpha = 100;
            customAccentColor = 0;
            showingHiddenChats = false;

            SharedConfig.bubbleRadius = 17;

            if (prefs != null) {
                prefs.edit()
                        .putBoolean("antiDeleteMessages", false)
                        .putBoolean("editHistoryLogger", false)
                        .putBoolean("ghostMode", false)
                        .putBoolean("disableStories", false)
                        .putBoolean("hidePhoneNumber", false)
                        .putBoolean("hiddenChatsEnabled", false)
                        .putBoolean("perChatPasscodeEnabled", false)
                        .putBoolean("bypassContentRestrictions", false)
                        .putBoolean("downloadSpeedBoost", false)
                        .putBoolean("bypassNoForwards", false)
                        .putBoolean("noSponsoredMessages", false)
                        .putBoolean("disableReactionsAndAnimEmoji", false)
                        .putBoolean("aiVoiceTranscription", false)
                        .putBoolean("aiAutoTranslate", false)
                        .putBoolean("aiTranslateOutgoing", false)
                        .putBoolean("unlimitedLocalPins", false)
                        .putBoolean("confirmBeforeCall", false)
                        .putInt("doubleTapAction", DOUBLE_TAP_DEFAULT)
                        .putBoolean("showIdAndDcInfo", false)
                        .putBoolean("unlimitedAccounts", false)
                        .putBoolean("whatsappIosUi", false)
                        .putBoolean("autoMatchThemeIcon", false)
                        .putBoolean("unlockCustomThemes", false)
                        .putString("activeThemePreset", THEME_STOCK)
                        .putInt("customFontStyle", FONT_SYSTEM_DEFAULT)
                        .putInt("customBubbleRadius", 17)
                        .putInt("customBlurAlpha", 100)
                        .putInt("customAccentColor", 0)
                        .apply();
            }

            VibeSecurityManager.clearSessionUnlocks();
            VibeThemeManager.markDirty();
            loaded = true;
        }
    }

    // ---------------- Helper Serialization ----------------

    public static Set<Long> readLongSet(String key) {
        SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return Collections.emptySet();
        }
        String raw = prefs.getString(key, "");
        if (TextUtils.isEmpty(raw)) {
            return Collections.emptySet();
        }
        Set<Long> out = new LinkedHashSet<>();
        String[] parts = raw.split(",");
        for (String p : parts) {
            if (!TextUtils.isEmpty(p)) {
                try {
                    out.add(Long.parseLong(p.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return out;
    }

    public static void writeLongSet(String key, Set<Long> values) {
        SharedPreferences prefs = getPrefs();
        if (prefs == null) {
            return;
        }
        if (values == null || values.isEmpty()) {
            prefs.edit().remove(key).apply();
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : values) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        prefs.edit().putString(key, sb.toString()).apply();
    }

    public static String getDoubleTapActionLabel(int action) {
        switch (action) {
            case DOUBLE_TAP_REPLY: return "Reply";
            case DOUBLE_TAP_COPY: return "Copy Text";
            case DOUBLE_TAP_FORWARD: return "Forward";
            case DOUBLE_TAP_SAVE: return "Save to Saved Messages";
            case DOUBLE_TAP_NONE: return "Disabled";
            case DOUBLE_TAP_DEFAULT:
            default: return "Default (Quick Reaction)";
        }
    }

    public static String getFontStyleLabel(int style) {
        switch (style) {
            case FONT_SANS_LIGHT: return "Clean Light Sans";
            case FONT_MONOSPACE: return "Developer Monospace";
            case FONT_SERIF: return "Editorial Serif";
            case FONT_CONDENSED: return "Compact Condensed";
            case FONT_SYSTEM_DEFAULT:
            default: return "System Default";
        }
    }
}
