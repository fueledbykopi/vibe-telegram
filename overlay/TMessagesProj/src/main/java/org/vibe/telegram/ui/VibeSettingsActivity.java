package org.vibe.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.ShadowSectionCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.LauncherIconController;
import org.vibe.telegram.VibeConfig;
import org.vibe.telegram.VibeCrashLogger;
import org.vibe.telegram.VibeDatabaseHelper;
import org.vibe.telegram.VibeSecurityManager;
import org.vibe.telegram.VibeThemeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * VibeSettingsActivity - Native Telegram BaseFragment Settings screen for Vibe Telegram.
 *
 * Organized into 5 clean categories + Reset All Mods:
 *  1. Privacy (Anti-Delete, Edit History, Ghost Mode & sub-toggles, Stories, Phone Mask, Hidden Chats, Per-Chat PIN/Bio, Content Restrictions)
 *  2. Media (Download Speed Booster, Bypass Save & Forward / Screenshots, No Sponsored Ads)
 *  3. AI (Whisper/Gemini Voice-to-Text, Real-Time Auto-Translate Chat, Outgoing Translate, API Endpoints/Keys)
 *  4. UI/UX (5 Custom Themes: GTA6, Cyberpunk, Barbie, Sci-Fi, Batman + Vibe Signature, Font Style, Bubble Radius, Blur Alpha, Accent Color, Launcher Icons, Double-Tap, Confirm Before Call, ID & DC Info, Local Pins, 16 Accounts)
 *  5. Performance (Disable Reactions & Animated Emoji, Clear Local Archive)
 *  6. Reset All Vibe Mods (clean one-tap undo of all customizations)
 */
public class VibeSettingsActivity extends BaseFragment {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_CHECK = 1;
    private static final int TYPE_SETTING = 2;
    private static final int TYPE_SHADOW = 3;
    private static final int TYPE_INFO = 4;

    private static final class RowItem {
        final int type;
        final int id;
        final String title;
        final String subtitle;

        RowItem(int type, int id, String title, String subtitle) {
            this.type = type;
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    // Row IDs
    private static final int ROW_ANTI_DELETE = 101;
    private static final int ROW_EDIT_HISTORY = 102;
    private static final int ROW_GHOST_MODE = 103;
    private static final int ROW_GHOST_ONLINE = 104;
    private static final int ROW_GHOST_READ = 105;
    private static final int ROW_GHOST_TYPING = 106;
    private static final int ROW_DISABLE_STORIES = 107;
    private static final int ROW_HIDE_PHONE = 108;
    private static final int ROW_HIDDEN_CHATS = 109;
    private static final int ROW_PER_CHAT_LOCK = 110;
    private static final int ROW_CONFIGURE_PIN = 111;
    private static final int ROW_BIOMETRIC_TOGGLE = 112;
    private static final int ROW_BYPASS_CONTENT = 113;

    private static final int ROW_SPEED_BOOST = 201;
    private static final int ROW_BYPASS_NOFORWARDS = 202;
    private static final int ROW_NO_SPONSORED = 203;

    private static final int ROW_AI_VOICE = 301;
    private static final int ROW_AI_VOICE_PROVIDER = 302;
    private static final int ROW_AI_VOICE_ENDPOINT = 303;
    private static final int ROW_AI_VOICE_KEY = 304;
    private static final int ROW_AI_VOICE_MODEL = 305;
    private static final int ROW_AI_TRANSLATE = 306;
    private static final int ROW_AI_TRANSLATE_OUTGOING = 307;
    private static final int ROW_AI_TRANSLATE_PROVIDER = 308;
    private static final int ROW_AI_TRANSLATE_LANG = 309;
    private static final int ROW_AI_TRANSLATE_ENDPOINT = 310;
    private static final int ROW_AI_TRANSLATE_KEY = 311;

    private static final int ROW_THEME_GALLERY = 401;
    private static final int ROW_WHATSAPP_IOS_UI = 413;
    private static final int ROW_AUTO_MATCH_ICON = 414;
    private static final int ROW_UNLOCK_THEMES = 402;
    private static final int ROW_FONT_STYLE = 403;
    private static final int ROW_BUBBLE_RADIUS = 404;
    private static final int ROW_BLUR_ALPHA = 405;
    private static final int ROW_ACCENT_COLOR = 406;
    private static final int ROW_LAUNCHER_ICON = 407;
    private static final int ROW_DOUBLE_TAP = 408;
    private static final int ROW_CONFIRM_CALL = 409;
    private static final int ROW_SHOW_ID_DC = 410;
    private static final int ROW_UNLIMITED_PINS = 411;
    private static final int ROW_UNLIMITED_ACCOUNTS = 412;

    private static final int ROW_DISABLE_REACTIONS_ANIM = 501;
    private static final int ROW_CLEAR_ARCHIVE = 502;
    private static final int ROW_VIEW_CRASH_LOG = 503;
    private static final int ROW_RESET_ALL = 601;

    private RecyclerListView listView;
    private ListAdapter listAdapter;
    private final List<RowItem> rows = new ArrayList<>();
    private boolean firstResume = true;

    @Override
    public boolean onFragmentCreate() {
        VibeConfig.ensureLoaded();
        buildRows();
        return super.onFragmentCreate();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (firstResume) {
            firstResume = false;
        } else {
            refreshList();
        }
    }

    private void buildRows() {
        rows.clear();

        // 1. PRIVACY & ANTI-DELETE
        rows.add(new RowItem(TYPE_HEADER, 0, "Privacy & Anti-Delete", null));
        rows.add(new RowItem(TYPE_CHECK, ROW_ANTI_DELETE, "Anti-Revoke (View Deleted Messages)", "Keep remotely deleted messages with [Deleted] tag"));
        rows.add(new RowItem(TYPE_CHECK, ROW_EDIT_HISTORY, "Edit History Logger", "Archive previous message versions locally"));
        rows.add(new RowItem(TYPE_CHECK, ROW_GHOST_MODE, "Invisible / Ghost Mode", "Master switch for stealth presence"));
        if (VibeConfig.ghostMode) {
            rows.add(new RowItem(TYPE_CHECK, ROW_GHOST_ONLINE, "Suppress Online Status", "Block outgoing online heartbeats"));
            rows.add(new RowItem(TYPE_CHECK, ROW_GHOST_READ, "Suppress Read Receipts", "Prevent sending double-check read states"));
            rows.add(new RowItem(TYPE_CHECK, ROW_GHOST_TYPING, "Suppress Typing Indicators", "Hide typing & recording status"));
        }
        rows.add(new RowItem(TYPE_CHECK, ROW_DISABLE_STORIES, "Disable Stories Bar", "Completely hide Stories from main chat list"));
        rows.add(new RowItem(TYPE_CHECK, ROW_HIDE_PHONE, "Hide Phone Number", "Mask phone number in Drawer & Profile"));
        rows.add(new RowItem(TYPE_CHECK, ROW_HIDDEN_CHATS, "Hidden Chats Vault", "Long-press 'Vibe' header in chat list to toggle"));
        rows.add(new RowItem(TYPE_CHECK, ROW_PER_CHAT_LOCK, "Per-Chat Passcode Lock", "Protect selected chats with PIN or Biometrics"));
        rows.add(new RowItem(TYPE_SETTING, ROW_CONFIGURE_PIN, "Set / Change Chat PIN", VibeSecurityManager.hasPinConfigured() ? "Configured" : "Not Set"));
        rows.add(new RowItem(TYPE_CHECK, ROW_BIOMETRIC_TOGGLE, "Use Biometric Unlock", "Allow fingerprint / face unlock for locked chats"));
        rows.add(new RowItem(TYPE_CHECK, ROW_BYPASS_CONTENT, "Bypass Content Restrictions (Nicegram Style)", "Ignore client-side restriction_reason flags where permitted"));
        rows.add(new RowItem(TYPE_SHADOW, 0, null, null));

        // 2. MEDIA & RESTRICTIONS
        rows.add(new RowItem(TYPE_HEADER, 0, "Media & Restrictions", null));
        rows.add(new RowItem(TYPE_CHECK, ROW_SPEED_BOOST, "Download Speed Booster", "Parallel 16x chunks & 512KB buffers on free accounts"));
        rows.add(new RowItem(TYPE_CHECK, ROW_BYPASS_NOFORWARDS, "Bypass Save & Forward Restrictions", "Allow copy, forward, save media & screenshots"));
        rows.add(new RowItem(TYPE_CHECK, ROW_NO_SPONSORED, "No Sponsored Messages", "Hide official ad cells in public channels"));
        rows.add(new RowItem(TYPE_SHADOW, 0, null, null));

        // 3. AI UTILITIES
        rows.add(new RowItem(TYPE_HEADER, 0, "AI & Translation", null));
        rows.add(new RowItem(TYPE_CHECK, ROW_AI_VOICE, "External AI Voice-to-Text", "Unlimited voice note transcription via Whisper / Gemini"));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_VOICE_PROVIDER, "Voice AI Provider",
                VibeConfig.aiVoiceProvider == VibeConfig.VOICE_PROVIDER_GEMINI ? "Google Gemini" : "Whisper / OpenAI-Compatible"));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_VOICE_ENDPOINT, "Voice API Endpoint", ellipsize(VibeConfig.aiVoiceEndpoint)));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_VOICE_MODEL, "Voice AI Model", VibeConfig.aiVoiceModel));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_VOICE_KEY, "Voice API Key", TextUtils.isEmpty(VibeConfig.aiVoiceApiKey) ? "Not Set" : "••••••••"));

        rows.add(new RowItem(TYPE_CHECK, ROW_AI_TRANSLATE, "Real-Time Auto-Translate Chat", "Unlock per-chat live translation bar"));
        rows.add(new RowItem(TYPE_CHECK, ROW_AI_TRANSLATE_OUTGOING, "Auto-Translate Outgoing Messages", "Translate sent text in auto-translated chats"));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_TRANSLATE_PROVIDER, "Translate Provider", translateProviderLabel(VibeConfig.aiTranslateProvider)));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_TRANSLATE_LANG, "Target Language Code", VibeConfig.aiTranslateTargetLang));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_TRANSLATE_ENDPOINT, "Translate Endpoint", ellipsize(VibeConfig.aiTranslateEndpoint)));
        rows.add(new RowItem(TYPE_SETTING, ROW_AI_TRANSLATE_KEY, "Translate API Key", TextUtils.isEmpty(VibeConfig.aiTranslateApiKey) ? "Optional / Not Set" : "••••••••"));
        rows.add(new RowItem(TYPE_SHADOW, 0, null, null));

        // 4. UI/UX & POWER-USER
        rows.add(new RowItem(TYPE_HEADER, 0, "UI/UX, WhatsApp iOS & Themes", null));
        rows.add(new RowItem(TYPE_CHECK, ROW_WHATSAPP_IOS_UI, "WhatsApp iOS Style UI", "Clean iOS bottom tab bar, borderless header & rounded style"));
        rows.add(new RowItem(TYPE_SETTING, ROW_THEME_GALLERY, "Vibe Custom Themes", VibeThemeManager.getActiveThemeDisplayName()));
        rows.add(new RowItem(TYPE_SETTING, ROW_LAUNCHER_ICON, "Custom App Icon (Theme-Matched)", getActiveIconLabel()));
        rows.add(new RowItem(TYPE_CHECK, ROW_AUTO_MATCH_ICON, "Auto-Match App Icon with Theme", "Switch launcher icon automatically when changing theme"));
        rows.add(new RowItem(TYPE_CHECK, ROW_UNLOCK_THEMES, "Enable Custom UI Engine", "Apply Vibe themes, fonts, blur & accent overrides"));
        rows.add(new RowItem(TYPE_SETTING, ROW_FONT_STYLE, "Custom System Font", VibeConfig.getFontStyleLabel(VibeConfig.customFontStyle)));
        rows.add(new RowItem(TYPE_SETTING, ROW_BUBBLE_RADIUS, "Chat Bubble Radius", VibeConfig.customBubbleRadius + " dp"));
        rows.add(new RowItem(TYPE_SETTING, ROW_BLUR_ALPHA, "Panel Blur Transparency", VibeConfig.customBlurAlpha + "%"));
        rows.add(new RowItem(TYPE_SETTING, ROW_ACCENT_COLOR, "Custom Accent Color",
                VibeConfig.customAccentColor == 0 ? "Theme Default" : String.format("#%06X", (0xFFFFFF & VibeConfig.customAccentColor))));
        rows.add(new RowItem(TYPE_SETTING, ROW_DOUBLE_TAP, "Custom Double-Tap Action", VibeConfig.getDoubleTapActionLabel(VibeConfig.doubleTapAction)));
        rows.add(new RowItem(TYPE_CHECK, ROW_CONFIRM_CALL, "Confirm Before Call", "Show confirmation prompt before voice/video calls"));
        rows.add(new RowItem(TYPE_CHECK, ROW_SHOW_ID_DC, "Show Message/User ID & DC Info", "Display numeric IDs and DC1-DC5 in headers"));
        rows.add(new RowItem(TYPE_CHECK, ROW_UNLIMITED_PINS, "Unlimited Local Pinned Chats", "Store extra pins locally in AgyConfig (bypasses 5-chat limit)"));
        rows.add(new RowItem(TYPE_CHECK, ROW_UNLIMITED_ACCOUNTS, "Bypass 3-Account Limit", "Allow up to " + VibeConfig.MAX_VIBE_ACCOUNTS + " simultaneous accounts"));
        rows.add(new RowItem(TYPE_SHADOW, 0, null, null));

        // 5. PERFORMANCE & MAINTENANCE
        rows.add(new RowItem(TYPE_HEADER, 0, "Performance & Maintenance", null));
        rows.add(new RowItem(TYPE_CHECK, ROW_DISABLE_REACTIONS_ANIM, "Disable Reactions & Animated Emoji", "Smooth 60/120Hz scrolling on lightweight devices"));
        rows.add(new RowItem(TYPE_SETTING, ROW_CLEAR_ARCHIVE, "Clear Local Deleted/Edit Archive", "Free SQLite storage"));
        rows.add(new RowItem(TYPE_SETTING, ROW_VIEW_CRASH_LOG, "View Last Crash Log",
                TextUtils.isEmpty(VibeCrashLogger.getLastCrashLog()) ? "None" : "Tap to Copy"));
        rows.add(new RowItem(TYPE_SETTING, ROW_RESET_ALL, "Reset All Vibe Mods", "Restore Stock"));
        rows.add(new RowItem(TYPE_INFO, 0, "Vibe Tele — Clean, modular open-source Telegram fork. Reset All Vibe Mods immediately reverts every tweak back to stock defaults.", null));
    }

    @Override
    public View createView(Context context) {
        VibeConfig.ensureLoaded();
        if (rows.isEmpty()) {
            buildRows();
        }
        if (actionBar != null) {
            actionBar.setBackButtonImage(R.drawable.ic_ab_back);
            actionBar.setAllowOverlayTitle(true);
            actionBar.setCastShadows(false);
            actionBar.setTitle("Vibe Settings");
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });
        }

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        listView.setVerticalScrollBarEnabled(false);
        listView.setLayoutAnimation(null);
        listView.setItemAnimator(null);
        listAdapter = new ListAdapter(context);
        listView.setAdapter(listAdapter);
        listView.setOnItemClickListener((view, position) -> {
            if (position < 0 || position >= rows.size()) {
                return;
            }
            handleRowClick(rows.get(position), view);
        });

        root.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        fragmentView = root;
        return fragmentView;
    }

    private void refreshList() {
        buildRows();
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private void handleRowClick(RowItem item, View view) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        switch (item.id) {
            case ROW_ANTI_DELETE:
                toggleBool("antiDeleteMessages", !VibeConfig.antiDeleteMessages, view);
                break;
            case ROW_EDIT_HISTORY:
                toggleBool("editHistoryLogger", !VibeConfig.editHistoryLogger, view);
                break;
            case ROW_GHOST_MODE:
                VibeConfig.setBoolean("ghostMode", !VibeConfig.ghostMode);
                refreshList();
                break;
            case ROW_GHOST_ONLINE:
                toggleBool("ghostHideOnline", !VibeConfig.ghostHideOnline, view);
                break;
            case ROW_GHOST_READ:
                toggleBool("ghostHideReadReceipts", !VibeConfig.ghostHideReadReceipts, view);
                break;
            case ROW_GHOST_TYPING:
                toggleBool("ghostHideTyping", !VibeConfig.ghostHideTyping, view);
                break;
            case ROW_DISABLE_STORIES:
                toggleBool("disableStories", !VibeConfig.disableStories, view);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.storiesUpdated);
                break;
            case ROW_HIDE_PHONE:
                toggleBool("hidePhoneNumber", !VibeConfig.hidePhoneNumber, view);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                break;
            case ROW_HIDDEN_CHATS:
                toggleBool("hiddenChatsEnabled", !VibeConfig.hiddenChatsEnabled, view);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ROW_PER_CHAT_LOCK:
                toggleBool("perChatPasscodeEnabled", !VibeConfig.perChatPasscodeEnabled, view);
                break;
            case ROW_CONFIGURE_PIN:
                VibeSecurityManager.showSetPinDialog(activity, this::refreshList);
                break;
            case ROW_BIOMETRIC_TOGGLE: {
                boolean next = !VibeSecurityManager.isBiometricPreferred();
                VibeSecurityManager.setBiometricPreferred(next);
                if (view instanceof TextCheckCell) {
                    ((TextCheckCell) view).setChecked(next);
                }
                break;
            }
            case ROW_BYPASS_CONTENT:
                toggleBool("bypassContentRestrictions", !VibeConfig.bypassContentRestrictions, view);
                break;
            case ROW_SPEED_BOOST:
                toggleBool("downloadSpeedBoost", !VibeConfig.downloadSpeedBoost, view);
                break;
            case ROW_BYPASS_NOFORWARDS:
                toggleBool("bypassNoForwards", !VibeConfig.bypassNoForwards, view);
                break;
            case ROW_NO_SPONSORED:
                toggleBool("noSponsoredMessages", !VibeConfig.noSponsoredMessages, view);
                break;
            case ROW_AI_VOICE:
                toggleBool("aiVoiceTranscription", !VibeConfig.aiVoiceTranscription, view);
                break;
            case ROW_AI_VOICE_PROVIDER:
                showSingleChoiceDialog("Voice AI Provider",
                        new String[]{"Whisper / OpenAI-Compatible", "Google Gemini"},
                        VibeConfig.aiVoiceProvider,
                        idx -> {
                            VibeConfig.setInt("aiVoiceProvider", idx);
                            refreshList();
                        });
                break;
            case ROW_AI_VOICE_ENDPOINT:
                showTextInputDialog("Voice API Endpoint", VibeConfig.aiVoiceEndpoint, false, val -> {
                    VibeConfig.setString("aiVoiceEndpoint", val);
                    refreshList();
                });
                break;
            case ROW_AI_VOICE_MODEL:
                showTextInputDialog("Voice AI Model", VibeConfig.aiVoiceModel, false, val -> {
                    VibeConfig.setString("aiVoiceModel", val);
                    refreshList();
                });
                break;
            case ROW_AI_VOICE_KEY:
                showTextInputDialog("Voice API Key", VibeConfig.aiVoiceApiKey, true, val -> {
                    VibeConfig.setString("aiVoiceApiKey", val);
                    refreshList();
                });
                break;
            case ROW_AI_TRANSLATE:
                toggleBool("aiAutoTranslate", !VibeConfig.aiAutoTranslate, view);
                break;
            case ROW_AI_TRANSLATE_OUTGOING:
                toggleBool("aiTranslateOutgoing", !VibeConfig.aiTranslateOutgoing, view);
                break;
            case ROW_AI_TRANSLATE_PROVIDER:
                showSingleChoiceDialog("Translate Provider",
                        new String[]{"Google Translate (Free, No Key)", "LibreTranslate", "OpenAI-Compatible", "Google Gemini"},
                        VibeConfig.aiTranslateProvider,
                        idx -> {
                            VibeConfig.setInt("aiTranslateProvider", idx);
                            refreshList();
                        });
                break;
            case ROW_AI_TRANSLATE_LANG:
                showTextInputDialog("Target Language Code (e.g. en, id, es, ja)", VibeConfig.aiTranslateTargetLang, false, val -> {
                    VibeConfig.setString("aiTranslateTargetLang", val);
                    refreshList();
                });
                break;
            case ROW_AI_TRANSLATE_ENDPOINT:
                showTextInputDialog("Translate API Endpoint", VibeConfig.aiTranslateEndpoint, false, val -> {
                    VibeConfig.setString("aiTranslateEndpoint", val);
                    refreshList();
                });
                break;
            case ROW_AI_TRANSLATE_KEY:
                showTextInputDialog("Translate API Key", VibeConfig.aiTranslateApiKey, true, val -> {
                    VibeConfig.setString("aiTranslateApiKey", val);
                    refreshList();
                });
                break;
            case ROW_WHATSAPP_IOS_UI:
                toggleBool("whatsappIosUi", !VibeConfig.whatsappIosUi, view);
                if (parentLayout != null) {
                    parentLayout.rebuildAllFragmentViews(true, true);
                }
                break;
            case ROW_AUTO_MATCH_ICON:
                toggleBool("autoMatchThemeIcon", !VibeConfig.autoMatchThemeIcon, view);
                break;
            case ROW_THEME_GALLERY:
                presentFragment(new VibeThemePickerActivity());
                break;
            case ROW_UNLOCK_THEMES:
                VibeConfig.setBoolean("unlockCustomThemes", !VibeConfig.unlockCustomThemes);
                VibeThemeManager.notifyThemeChanged(parentLayout);
                refreshList();
                break;
            case ROW_FONT_STYLE:
                showSingleChoiceDialog("Custom System Font",
                        new String[]{"System Default", "Clean Light Sans", "Developer Monospace", "Editorial Serif", "Compact Condensed"},
                        VibeConfig.customFontStyle,
                        idx -> {
                            VibeConfig.setInt("customFontStyle", idx);
                            if (parentLayout != null) {
                                parentLayout.rebuildAllFragmentViews(true, true);
                            }
                            Toast.makeText(activity, "Font applied", Toast.LENGTH_SHORT).show();
                            refreshList();
                        });
                break;
            case ROW_BUBBLE_RADIUS:
                showSliderDialog("Chat Bubble Radius", VibeConfig.customBubbleRadius, 0, 24, " dp", val -> {
                    VibeConfig.setInt("customBubbleRadius", val);
                    if (parentLayout != null) {
                        parentLayout.rebuildAllFragmentViews(true, true);
                    }
                    refreshList();
                });
                break;
            case ROW_BLUR_ALPHA:
                showSliderDialog("Panel Blur Transparency", VibeConfig.customBlurAlpha, 55, 100, "%", val -> {
                    VibeConfig.setInt("customBlurAlpha", val);
                    VibeThemeManager.notifyThemeChanged(parentLayout);
                    refreshList();
                });
                break;
            case ROW_ACCENT_COLOR:
                showAccentColorPicker();
                break;
            case ROW_LAUNCHER_ICON:
                presentFragment(new VibeIconPickerActivity());
                break;
            case ROW_DOUBLE_TAP:
                showSingleChoiceDialog("Double-Tap Message Action",
                        new String[]{"Default (Quick Reaction)", "Reply", "Copy Text", "Forward", "Save to Saved Messages", "Disabled"},
                        VibeConfig.doubleTapAction,
                        idx -> {
                            VibeConfig.setInt("doubleTapAction", idx);
                            refreshList();
                        });
                break;
            case ROW_CONFIRM_CALL:
                toggleBool("confirmBeforeCall", !VibeConfig.confirmBeforeCall, view);
                break;
            case ROW_SHOW_ID_DC:
                toggleBool("showIdAndDcInfo", !VibeConfig.showIdAndDcInfo, view);
                break;
            case ROW_UNLIMITED_PINS:
                toggleBool("unlimitedLocalPins", !VibeConfig.unlimitedLocalPins, view);
                NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                break;
            case ROW_UNLIMITED_ACCOUNTS:
                toggleBool("unlimitedAccounts", !VibeConfig.unlimitedAccounts, view);
                break;
            case ROW_DISABLE_REACTIONS_ANIM:
                toggleBool("disableReactionsAndAnimEmoji", !VibeConfig.disableReactionsAndAnimEmoji, view);
                break;
            case ROW_CLEAR_ARCHIVE:
                new AlertDialog.Builder(activity)
                        .setTitle("Clear Local Archive")
                        .setMessage("Delete all locally saved edit history versions and deleted-message markers?")
                        .setPositiveButton("Clear", (d, w) -> {
                            VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
                            if (db != null) {
                                db.clearAll();
                            }
                            Toast.makeText(activity, "Vibe local archive cleared", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                break;
            case ROW_VIEW_CRASH_LOG:
                VibeCrashLogger.showCrashDialog(activity, VibeCrashLogger.getLastCrashLog());
                break;
            case ROW_RESET_ALL:
                new AlertDialog.Builder(activity)
                        .setTitle("Reset All Vibe Mods?")
                        .setMessage("This will turn off every Vibe modification, clear custom themes, local pins, hidden/locked chat lists, and restore stock Telegram behavior.")
                        .setPositiveButton("Reset Everything", (d, w) -> {
                            VibeConfig.resetAllMods();
                            VibeThemeManager.notifyThemeChanged(parentLayout);
                            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.mainUserInfoChanged);
                            refreshList();
                            Toast.makeText(activity, "All Vibe mods have been reset to stock defaults", Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                break;
            default:
                break;
        }
    }

    private void toggleBool(String key, boolean newValue, View view) {
        VibeConfig.setBoolean(key, newValue);
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(newValue);
        }
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private interface StringConsumer {
        void accept(String value);
    }

    private void showSingleChoiceDialog(String title, String[] options, int selected, IntConsumer onSelect) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setItems(options, (dialog, which) -> onSelect.accept(which))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showTextInputDialog(String title, String currentVal, boolean isSecret, StringConsumer onSave) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = AndroidUtilities.dp(20);
        box.setPadding(p, AndroidUtilities.dp(8), p, AndroidUtilities.dp(4));

        EditText input = new EditText(activity);
        input.setText(currentVal != null ? currentVal : "");
        input.setSingleLine(true);
        if (isSecret) {
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }
        box.addView(input);

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("Save", (d, w) -> onSave.accept(input.getText() != null ? input.getText().toString() : ""))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showSliderDialog(String title, int current, int min, int max, String suffix, IntConsumer onSave) {
        Activity activity = getParentActivity();
        if (activity == null) {
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = AndroidUtilities.dp(20);
        box.setPadding(p, AndroidUtilities.dp(12), p, AndroidUtilities.dp(8));

        TextView label = new TextView(activity);
        label.setTextSize(16);
        label.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        label.setText(current + suffix);
        box.addView(label);

        SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax(max - min);
        seekBar.setProgress(Math.max(0, Math.min(max - min, current - min)));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                label.setText((min + progress) + suffix);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });
        box.addView(seekBar);

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(box)
                .setPositiveButton("Apply", (d, w) -> onSave.accept(min + seekBar.getProgress()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAccentColorPicker() {
        String[] labels = {"Theme Default", "WhatsApp Green (#25D366)", "iOS Blue (#007AFF)", "Vibe Indigo (#6C7CFF)", "Vice Magenta (#FF2E93)", "Cyber Yellow (#FCEE0A)", "Barbie Pink (#FF3B9A)", "Quantum Cyan (#38BDF8)", "Gotham Gold (#F5B700)"};
        int[] colors = {0, 0xFF25D366, 0xFF007AFF, 0xFF6C7CFF, 0xFFFF2E93, 0xFFFCEE0A, 0xFFFF3B9A, 0xFF38BDF8, 0xFFF5B700};
        showSingleChoiceDialog("Custom Accent Color", labels, 0, idx -> {
            VibeConfig.setInt("customAccentColor", colors[idx]);
            VibeThemeManager.notifyThemeChanged(parentLayout);
            refreshList();
        });
    }

    private static String getActiveIconLabel() {
        try {
            for (LauncherIconController.LauncherIcon icon : LauncherIconController.LauncherIcon.values()) {
                if (LauncherIconController.isEnabled(icon)) {
                    return org.telegram.messenger.LocaleController.getString(icon.title);
                }
            }
        } catch (Throwable ignored) {
        }
        return "Vibe Signature";
    }

    private boolean isCheckedForRow(int id) {
        switch (id) {
            case ROW_ANTI_DELETE: return VibeConfig.antiDeleteMessages;
            case ROW_EDIT_HISTORY: return VibeConfig.editHistoryLogger;
            case ROW_GHOST_MODE: return VibeConfig.ghostMode;
            case ROW_GHOST_ONLINE: return VibeConfig.ghostHideOnline;
            case ROW_GHOST_READ: return VibeConfig.ghostHideReadReceipts;
            case ROW_GHOST_TYPING: return VibeConfig.ghostHideTyping;
            case ROW_DISABLE_STORIES: return VibeConfig.disableStories;
            case ROW_HIDE_PHONE: return VibeConfig.hidePhoneNumber;
            case ROW_HIDDEN_CHATS: return VibeConfig.hiddenChatsEnabled;
            case ROW_PER_CHAT_LOCK: return VibeConfig.perChatPasscodeEnabled;
            case ROW_BIOMETRIC_TOGGLE: return VibeSecurityManager.isBiometricPreferred();
            case ROW_BYPASS_CONTENT: return VibeConfig.bypassContentRestrictions;
            case ROW_SPEED_BOOST: return VibeConfig.downloadSpeedBoost;
            case ROW_BYPASS_NOFORWARDS: return VibeConfig.bypassNoForwards;
            case ROW_NO_SPONSORED: return VibeConfig.noSponsoredMessages;
            case ROW_AI_VOICE: return VibeConfig.aiVoiceTranscription;
            case ROW_AI_TRANSLATE: return VibeConfig.aiAutoTranslate;
            case ROW_AI_TRANSLATE_OUTGOING: return VibeConfig.aiTranslateOutgoing;
            case ROW_WHATSAPP_IOS_UI: return VibeConfig.whatsappIosUi;
            case ROW_AUTO_MATCH_ICON: return VibeConfig.autoMatchThemeIcon;
            case ROW_UNLOCK_THEMES: return VibeConfig.unlockCustomThemes;
            case ROW_CONFIRM_CALL: return VibeConfig.confirmBeforeCall;
            case ROW_SHOW_ID_DC: return VibeConfig.showIdAndDcInfo;
            case ROW_UNLIMITED_PINS: return VibeConfig.unlimitedLocalPins;
            case ROW_UNLIMITED_ACCOUNTS: return VibeConfig.unlimitedAccounts;
            case ROW_DISABLE_REACTIONS_ANIM: return VibeConfig.disableReactionsAndAnimEmoji;
            default: return false;
        }
    }

    private static String translateProviderLabel(int provider) {
        switch (provider) {
            case VibeConfig.TRANSLATE_PROVIDER_LIBRE: return "LibreTranslate";
            case VibeConfig.TRANSLATE_PROVIDER_OPENAI: return "OpenAI-Compatible";
            case VibeConfig.TRANSLATE_PROVIDER_GEMINI: return "Google Gemini";
            case VibeConfig.TRANSLATE_PROVIDER_GOOGLE_FREE:
            default: return "Google Free";
        }
    }

    private static String ellipsize(String s) {
        if (TextUtils.isEmpty(s)) {
            return "Default";
        }
        return s.length() > 24 ? s.substring(0, 22) + "…" : s;
    }

    private class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;

        ListAdapter(Context context) {
            this.context = context;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == TYPE_CHECK || type == TYPE_SETTING;
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).type;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            switch (viewType) {
                case TYPE_HEADER:
                    view = new HeaderCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_CHECK:
                    view = new TextCheckCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_SETTING:
                    view = new TextSettingsCell(context);
                    view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                    break;
                case TYPE_INFO:
                    view = new TextInfoPrivacyCell(context);
                    break;
                case TYPE_SHADOW:
                default:
                    view = new ShadowSectionCell(context);
                    break;
            }
            view.setLayoutParams(new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT));
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            RowItem item = rows.get(position);
            boolean divider = (position + 1 < rows.size())
                    && rows.get(position + 1).type != TYPE_SHADOW
                    && rows.get(position + 1).type != TYPE_INFO;

            switch (item.type) {
                case TYPE_HEADER:
                    ((HeaderCell) holder.itemView).setText(item.title);
                    break;
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    boolean checked = isCheckedForRow(item.id);
                    if (!TextUtils.isEmpty(item.subtitle)) {
                        cell.setTextAndValueAndCheck(item.title, item.subtitle, checked, true, divider);
                    } else {
                        cell.setTextAndCheck(item.title, checked, divider);
                    }
                    break;
                }
                case TYPE_SETTING: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (!TextUtils.isEmpty(item.subtitle)) {
                        cell.setTextAndValue(item.title, item.subtitle, divider);
                    } else {
                        cell.setText(item.title, divider);
                    }
                    if (item.id == ROW_RESET_ALL) {
                        cell.setTextColor(Theme.getColor(Theme.key_text_RedRegular));
                    } else {
                        cell.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                    }
                    break;
                }
                case TYPE_INFO:
                    ((TextInfoPrivacyCell) holder.itemView).setText(item.title);
                    break;
                default:
                    break;
            }
        }
    }
}
