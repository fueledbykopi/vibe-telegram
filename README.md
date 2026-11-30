# Vibe Telegram

A clean, fast, modular open-source Telegram fork built on **Telegram-FOSS (`v10.14.3` / DrKLO/Telegram)** for **Android 9 – latest** (`minSdkVersion 28`), featuring a distinct signature default appearance, zero proprietary Google Play Services bloat, 5 curated custom themes, external AI voice & translation tools, privacy/anti-delete safeguards, and an automated GitHub Actions Release APK build pipeline.

---

## Distinct Default Look & 5 Custom Themes

Out of the box, Vibe Telegram ships with a clean, distinct **Vibe Signature** visual identity (deep obsidian-slate surfaces, electric indigo `#6C7CFF` & aqua `#00D4AA` accents, 15dp chat bubbles, and a custom adaptive vector icon) — plus **5 one-tap custom themes** in **Vibe Settings → Vibe Custom Themes**:

| Theme Preset | Palette & Aesthetic |
| :--- | :--- |
| **Vibe Signature** *(default)* | Clean obsidian slate with electric indigo & aqua accents |
| **GTA 6** | Vice City sunset magenta `#FF2E93`, tropical cyan `#00F0FF`, palm twilight |
| **Cyberpunk** | Night City cyber yellow `#FCEE0A`, electric cyan `#00F0FF`, carbon black |
| **Barbie** | Dreamhouse hot pink `#FF3B9A`, pearl blush `#FFF5FA`, rose-gold accents |
| **Sci-Fi** | Holographic quantum cyan `#38BDF8`, deep orbital navy `#060E1D`, plasma teal |
| **Batman** | Gotham obsidian black `#0A0B0E`, tactical charcoal, Bat-Signal gold `#F5B700` |

Plus custom system fonts, chat bubble radius (0–24dp), panel blur transparency, custom accent colors, and all launcher icons unlocked.

---

## Feature Matrix (All Toggleable in Vibe Settings)

Open **Settings → Vibe Settings** (or directly from the Navigation Drawer). Every single modification can be toggled live or cleanly reverted with **Reset All Vibe Mods**.

### 1. Privacy & Anti-Delete
- **Anti-Revoke / View Deleted Messages**: Intercepts `TL_updateDeleteMessages` / `TL_updateDeleteChannelMessages` and `MessagesStorage.markMessagesAsDeletedInternal` to preserve deleted messages locally and display a subtle `[Deleted]` tag beside the timestamp.
- **Edit History Logger**: Intercepts `TL_updateEditMessage` / `TL_updateEditChannelMessage` to archive previous message versions into a local SQLite table and adds **View Edit History** to the message context menu.
- **Invisible / Ghost Mode**: Master switch + granular toggles to suppress outgoing `TL_account_updateStatus(online)`, `TL_messages_readHistory` / `TL_channels_readHistory`, and `TL_messages_setTyping`.
- **Disable Stories & Hide Phone Number**: Completely hides the Stories bar in `DialogsActivity` and masks phone numbers (`+•• ••• ••••`) in the Navigation Drawer and Profile screens.
- **Hidden Chats Vault & Per-Chat Passcode**: Hide or lock any chat from the chat's 3-dot menu. Reveal hidden chats via secret gesture (**long-press the "Vibe Telegram" ActionBar title** in the main chat list), protected by a salted SHA-256 PIN or AndroidX `BiometricPrompt`.
- **Bypass Content Restrictions (Nicegram Style)**: Toggleable client-side bypass for `restriction_reason` flags where permitted by the API.

### 2. Media, Performance & Restrictions
- **Download Speed Booster**: Optimizes `FileLoadOperation` with 16 parallel requests and 512KB big chunks (`128KB` small chunks) to maximize throughput on free accounts.
- **Bypass Save & Forward Restrictions**: Overrides `isChatNoForwards`, `MessageObject.canForwardMessage`, and `FlagSecureReason` so copying text, forwarding, saving media, and screenshots remain enabled.
- **No Sponsored Messages**: Filters out official ad cells at the bottom of public channels.
- **Disable Reactions & Animated Emoji**: Disables heavy animated emoji playback and quick-reaction overlays for smooth scrolling on lightweight devices.

### 3. AI & Power-User Utilities
- **Voice-to-Text via External AI**: Hooks `TranscribeButton` to transcribe `.ogg` voice notes via user-configured **Whisper (OpenAI / Groq / self-hosted)** or **Google Gemini** endpoints with no paywall.
- **Real-Time Auto-Translate Chat**: Unlocks per-chat live translation bar & optional outgoing translation via **Google Translate (free, zero key)**, **LibreTranslate**, **OpenAI**, or **Gemini**.
- **Unlimited Local Pinned Chats**: Stores extra pinned dialog IDs locally in `AgyConfig` / `VibeConfig` to bypass the 5-chat pin limit.
- **Confirm Before Call & Custom Double-Tap**: Confirmation alert before voice/video calls (`VoIPHelper`) and customizable double-tap action (**Reply, Copy, Forward, Save to Saved Messages, Disabled, or Default**).
- **Show Message/User ID & DC Info**: Displays numeric User/Channel IDs + Data Center (`DC1–DC5`) in Profile headers and optional `#msgId` beside message timestamps.
- **Bypass 3-Account Limit**: Raises `UserConfig` capacity up to **16 simultaneous accounts**.
- **Reset All Vibe Mods**: One-tap full reset restoring stock Telegram defaults.

---

## Repository Structure

```text
vibe-telegram/
├── .github/workflows/build.yml        # Automated GitHub Actions Release APK compiler
├── overlay/TMessagesProj/src/main/
│   ├── java/org/vibe/telegram/        # Zero-bloat modular Java packages
│   │   ├── VibeConfig.java            # Thread-safe SharedPreferences & Reset All Mods
│   │   ├── AgyConfig.java             # Local unlimited pinned-dialog store facade
│   │   ├── VibeDatabaseHelper.java    # Local SQLite for Anti-Delete & Edit History
│   │   ├── VibeHooks.java             # Clean integration facade called by patches
│   │   ├── VibeAiService.java         # Whisper/Gemini Voice-to-Text & Auto-Translate
│   │   ├── VibeThemeManager.java      # Lock-free live theme engine (Vibe + 5 custom themes)
│   │   ├── VibeSecurityManager.java   # Hidden Chats & Per-Chat PIN / BiometricPrompt
│   │   └── ui/
│   │       ├── VibeSettingsActivity.java
│   │       ├── VibeThemePickerActivity.java
│   │       └── VibeEditHistorySheet.java
│   └── res/                           # Distinct Vibe adaptive icon, settings icon & strings
├── patches/                           # 10 verified, conflict-free unified git diffs
│   ├── 01_build_and_branding.patch
│   ├── 02_userconfig_accounts.patch
│   ├── 03_messages_controller.patch
│   ├── 04_messages_storage.patch
│   ├── 05_file_load_operation.patch
│   ├── 06_profile_and_settings.patch
│   ├── 07_dialogs_activity.patch
│   ├── 08_chat_activity_and_cells.patch
│   ├── 09_ai_voice_and_translate.patch
│   └── 10_voip_theme_and_drawer.patch
├── scripts/
│   ├── apply_vibe_patches.py          # Deterministic overlay + patch applier
│   └── generate_patches.py            # Patch generator & verifier against upstream
└── IMPLEMENTATION_GUIDE.md            # Full developer architecture & patch guide
```

---

## Building the Release APK

### Option 1: GitHub Actions (Recommended)
1. Push to `main` or trigger **Actions → Build Vibe Telegram Release APK → Run workflow**.
2. Choose `arm64` *(recommended, fast build for Android 9+ 64-bit devices)* or `afat` *(universal multi-ABI APK)*.
3. Download the signed `vibe-telegram-arm64-release.apk` from the workflow **Artifacts** section.

Optional GitHub Repository Secrets:
- `TG_APP_ID` / `TG_APP_HASH`: Your personal Telegram API credentials from https://my.telegram.org
- `VIBE_KEYSTORE_BASE64`, `VIBE_KEYSTORE_PASSWORD`, `VIBE_KEY_ALIAS`, `VIBE_KEY_PASSWORD`: Custom release signing keystore (if omitted, CI generates a signing keystore automatically).

### Option 2: Local Linux Build
```bash
git clone --depth 1 --branch v10.14.3 --recursive https://github.com/Telegram-FOSS-Team/Telegram-FOSS.git upstream
python3 scripts/apply_vibe_patches.py upstream
cd upstream/TMessagesProj/jni
export NDK=/path/to/android-ndk-r21e
export NINJA_PATH=$(which ninja)
./patch_boringssl.sh
./build_libvpx_clang.sh arm64
./build_ffmpeg_clang.sh arm64
./patch_ffmpeg.sh
./build_boringssl.sh arm64
cd ../..
./gradlew :TMessagesProj_App:assembleArm64Release
```

See [IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md) for deep technical details of every module and upstream hook.
