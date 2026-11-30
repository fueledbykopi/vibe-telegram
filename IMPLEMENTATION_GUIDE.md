# Vibe Telegram — Modular Patch Architecture & Implementation Guide

## 1. Architectural Philosophy

Rather than scattering hundreds of lines of custom logic across upstream Telegram files (which causes painful merge conflicts on every upstream bump), **Vibe Telegram** uses a **strict 2-layer modular overlay + surgical patch architecture**:

1. **Isolated Overlay Layer (`overlay/TMessagesProj/src/main/java/org/vibe/telegram/`)**
   - Contains **100% of business logic, SQLite storage, HTTP AI clients, biometric security, live theme palettes, and Settings UI**.
   - Zero extra third-party Maven dependencies — reuses libraries already bundled by Telegram-FOSS (`androidx.biometric`, `com.google.code.gson`, `java.net.HttpURLConnection`, Android `SQLiteOpenHelper`).
   - Protected from R8 stripping via `-keep class org.vibe.telegram.** { *; }` in `proguard-rules.pro`.

2. **Surgical Upstream Patch Layer (`patches/01_*.patch` – `patches/10_*.patch`)**
   - Each upstream Telegram file receives only minimal **1–10 line delegation hooks** into `VibeHooks`, `VibeConfig`, `AgyConfig`, `VibeThemeManager`, or `VibeAiService`.
   - Every single patch is validated via `git apply --check` against pinned upstream `Telegram-FOSS v10.14.3` (`10da5406ed92d30c6add3b25d40b2b3b6995d873`).

---

## 2. Core Modules Reference

| Class | Responsibility |
| :--- | :--- |
| `VibeConfig.java` | Thread-safe `SharedPreferences` config cache (`volatile` fields for zero-lock reads on UI/render threads) + `resetAllMods()` full rollback |
| `AgyConfig.java` | Dedicated local pinned-dialog store facade bypassing Telegram's 5-pin folder limit |
| `VibeDatabaseHelper.java` | Local SQLite DB (`vibe_local_archive.db`) with `ConcurrentHashMap` in-memory cache for O(1) deleted-message checks + `vibe_edit_history` archive |
| `VibeThemeManager.java` | Lock-free `SparseIntArray` live color override engine (`Vibe Signature` default + `GTA 6`, `Cyberpunk`, `Barbie`, `Sci-Fi`, `Batman`) + custom font resolver |
| `VibeSecurityManager.java` | Salted SHA-256 PIN storage, AndroidX `BiometricPrompt` integration, session unlock cache for Hidden Chats & Per-Chat Passcode |
| `VibeAiService.java` | Background `ExecutorService` HTTP client for Whisper/Gemini `.ogg` voice transcription & Google Free / LibreTranslate / OpenAI / Gemini translation |
| `VibeHooks.java` | Null-safe static integration facade invoked by upstream patches |
| `VibeSettingsActivity.java` | Native `BaseFragment` Settings UI (Privacy, Media, AI, UI/UX, Performance + Reset All Vibe Mods) |
| `VibeThemePickerActivity.java` | Visual live-preview card gallery for all 5 custom themes + Vibe Signature + Stock |
| `VibeEditHistorySheet.java` | Modal viewer displaying archived message edits with timestamps and tap-to-copy |

---

## 3. Upstream Integration Points (Exact Patch Map)

> **Note on Telegram's Settings screen (`SettingsActivity` vs `ProfileActivity`):**
> In modern Telegram Android (`v6+` through `v10.14.3`), the legacy `SettingsActivity.java` was merged into `ProfileActivity.java` (rendered when `myProfile == true`). Vibe Telegram injects the dedicated **Vibe Settings** row at the top of the Settings section inside `ProfileActivity.java` **and** adds a direct quick-launch item in the Navigation Drawer (`DrawerLayoutAdapter.java` / `LaunchActivity.java`).

### Patch 01 — Build, Branding & Initialization (`patches/01_build_and_branding.patch`)
- `gradle.properties`: Sets `APP_PACKAGE=com.vibe.telegram`.
- `TMessagesProj/src/main/res/values/strings.xml` & `AndroidManifest*.xml`: Sets app label to `Vibe Telegram` and installs the distinct Vibe adaptive vector icon (`vibe_icon_bg.xml` + `vibe_icon_fg.xml`).
- `TMessagesProj/build.gradle` & `TMessagesProj_App/build.gradle`: Sets `minSdkVersion 28` (Android 9–latest), adds fast `arm64` flavor, CI-safe `API_KEYS` env fallback, and release `signingConfigs`.
- `ApplicationLoader.java#onCreate()`: Calls `VibeConfig.ensureLoaded()` at cold boot so Vibe Signature theme & settings apply immediately on frame 1.

### Patch 02 — Multi-Account Limit Bypass (`patches/02_userconfig_accounts.patch`)
- `UserConfig.java`: Raises `MAX_ACCOUNT_DEFAULT_COUNT` and `MAX_ACCOUNT_COUNT` from `3/4` to `16`.
- `LaunchActivity.java` & `LogoutActivity.java`: Checks `VibeHooks.getAllowedAccountCount()` so toggling **Bypass 3-Account Limit** off (or Reset All Mods) cleanly restores the stock 3-account cap.

### Patch 03 — MessagesController Hooks (`patches/03_messages_controller.patch`)
- **Anti-Delete**: Intercepts `TL_updateDeleteMessages` and `TL_updateDeleteChannelMessages`, records IDs in `VibeDatabaseHelper`, and skips deletion.
- **Edit History Logger**: Intercepts `TL_updateEditMessage` and `TL_updateEditChannelMessage` right before storage update and archives the previous text via `VibeHooks.archiveEditedMessage(...)`.
- **Ghost Mode**: Suppresses `TL_account_updateStatus(offline=false)`, `completeReadTask` (`TL_messages_readHistory` / `TL_channels_readHistory`), and `sendTyping` (`TL_messages_setTyping`).
- **NoForwards Bypass**: Short-circuits `isChatNoForwards(TLRPC.Chat)` to `false` when enabled.
- **No Sponsored Messages**: Short-circuits `getSponsoredMessages(long)` to `null`.
- **Nicegram-Style Restriction Bypass**: Makes `getRestrictionReason(...)` toggleable via `VibeHooks.shouldBypassContentRestrictions()`.

### Patch 04 — MessagesStorage Anti-Delete (`patches/04_messages_storage.patch`)
- `MessagesStorage.java#markMessagesAsDeletedInternal(...)`: Skips local SQLite row deletion and records deleted markers when `mode == 0` and Anti-Delete is enabled.

### Patch 05 — Download Speed Booster (`patches/05_file_load_operation.patch`)
- `FileLoadOperation.java#updateParams()`: When `VibeConfig.downloadSpeedBoost` is enabled, elevates:
  - `downloadChunkSize = 128 KB` (up from 32 KB)
  - `downloadChunkSizeBig = 512 KB` (up from 128 KB)
  - `maxDownloadRequests = 16` & `maxDownloadRequestsBig = 16` (up from 4)
  - `maxDownloadRequestsAnimation = 8` (up from 4)

### Patch 06 — Settings UI, Phone Masking & ID/DC Info (`patches/06_profile_and_settings.patch`)
- `ProfileActivity.java`:
  - Inserts `vibeSettingsRow` at top of Settings section launching `VibeSettingsActivity`.
  - Masks phone numbers in `phoneRow` & `numberRow` via `VibeHooks.formatPhoneOrMask(...)`.
  - Adds `vibeIdDcRow` displaying `ID: <uid> • DC<1..5>` (tap to copy).

### Patch 07 — DialogsActivity (`patches/07_dialogs_activity.patch`)
- Completely hides `DialogStoriesCell` when `VibeConfig.disableStories` is enabled.
- Filters hidden chats and boosts `AgyConfig` locally pinned chats in `getDialogsArray(...)`.
- Attaches a secret long-press gesture on the main ActionBar to toggle the Hidden Chats Vault (`VibeSecurityManager`).
- Guards `didSelectResult(...)` behind PIN/Biometric authentication for locked dialogs.

### Patch 08 — ChatActivity, ChatMessageCell & MessageObject (`patches/08_chat_activity_and_cells.patch`)
- Adds **View Edit History** to the message context menu (`VibeEditHistorySheet`).
- Adds chat 3-dot menu actions: **Local Pin / Unpin**, **Hide / Unhide Chat**, **Lock / Unlock Chat**.
- Remaps `onDoubleTap(...)` to Reply, Copy, Forward, Save to Saved Messages, Disabled, or Default.
- Overrides `FlagSecureReason` so screenshots work in protected channels when Bypass Save/Forward is enabled.
- Decorates `ChatMessageCell` timestamps with `[Deleted]` and optional `#msgId`.
- Disables heavy animated emoji (`MessageObject.isAnimatedEmoji`) and reactions (`ChatMessageCell.drawReactionsLayout` & quick reactions bar) when performance mode is toggled on.

### Patch 09 — External AI Voice-to-Text & Real-Time Auto-Translate (`patches/09_ai_voice_and_translate.patch`)
- `TranscribeButton.java#transcribePressed(...)`: Routes `.ogg` voice messages through `VibeAiService.transcribeAudio(...)` (Whisper or Gemini) and saves results directly into Telegram's native transcription UI & SQLite cache.
- `TranslateController.java`: Unlocks `isFeatureAvailable()` without Premium and routes `pushToTranslate(...)` batches through `VibeAiService.translateBatch(...)`.
- `SendMessagesHelper.java#sendMessage(...)`: Optional outgoing auto-translation for active translated chats.

### Patch 10 — Confirm Before Call, Live Themes, Fonts, Icons & Drawer (`patches/10_voip_theme_and_drawer.patch`)
- `VoIPHelper.java`: Wraps `initiateCall(...)` in `VibeHooks.confirmBeforeCallIfNeeded(...)`.
- `Theme.java#getColor(...)`: Fast `VibeThemeManager.resolveColorOverride(key)` hook enabling instant switching between Vibe Signature, GTA 6, Cyberpunk, Barbie, Sci-Fi, Batman, and Stock.
- `AndroidUtilities.java#getTypeface(...)`: Applies custom system fonts cleanly.
- `LauncherIconController.java`: Unlocks all custom launcher icons without Premium.
- `DrawerProfileCell.java`, `DrawerLayoutAdapter.java`, `LaunchActivity.java`: Masks drawer phone number and adds a quick **Vibe Settings** drawer item.

---

## 4. Verification & Maintenance Workflow

To regenerate or verify all 10 patches against a fresh `Telegram-FOSS` checkout:
```bash
python3 scripts/generate_patches.py /path/to/Telegram-FOSS
```
To apply Vibe Telegram onto a clean `Telegram-FOSS` checkout:
```bash
python3 scripts/apply_vibe_patches.py /path/to/Telegram-FOSS
```
