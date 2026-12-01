#!/usr/bin/env python3
"""
generate_patches.py - Generates and verifies the 10 atomic unified .patch files
against a clean Telegram-FOSS v10.14.3 checkout.
"""

import os
import subprocess
import sys
from pathlib import Path

REF_ROOT = Path(sys.argv[1] if len(sys.argv) > 1 else "/data/data/com.termux/files/home/.cache/tg-foss-ref").resolve()
OUT_DIR = Path(__file__).resolve().parent.parent / "patches"


def git(*args, check=True):
    res = subprocess.run(["git", *args], cwd=str(REF_ROOT), capture_output=True, text=True)
    if check and res.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} failed:\n{res.stderr}")
    return res.stdout


def replace_once(rel_path: str, old: str, new: str):
    p = REF_ROOT / rel_path
    content = p.read_text(encoding="utf-8")
    count = content.count(old)
    if count != 1:
        raise RuntimeError(f"Expected 1 occurrence in {rel_path}, found {count} for snippet:\n{old[:180]}")
    p.write_text(content.replace(old, new, 1), encoding="utf-8")


def emit_patch(filename: str, files: list):
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    diff = git("diff", "--", *files)
    if not diff.strip():
        raise RuntimeError(f"Empty diff for {filename}")
    (OUT_DIR / filename).write_text(diff, encoding="utf-8")
    print(f"  Generated {filename} ({len(diff.splitlines())} lines)")
    git("checkout", "--", *files)


def build_01_build_and_branding():
    files = [
        "gradle.properties",
        "TMessagesProj/build.gradle",
        "TMessagesProj/proguard-rules.pro",
        "TMessagesProj/src/main/AndroidManifest.xml",
        "TMessagesProj/src/main/res/values/strings.xml",
        "TMessagesProj/config/release/AndroidManifest.xml",
        "TMessagesProj/config/release/AndroidManifest_SDK23.xml",
        "TMessagesProj/config/debug/AndroidManifest.xml",
        "TMessagesProj/config/debug/AndroidManifest_SDK23.xml",
        "TMessagesProj_App/build.gradle",
        "TMessagesProj/src/main/java/org/telegram/messenger/ApplicationLoader.java",
    ]

    replace_once(
        "TMessagesProj/src/main/AndroidManifest.xml",
        """            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VintageIcon\"""",
        """            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeIosIcon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_ios"
            android:roundIcon="@mipmap/vibe_launcher_ios_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeGta6Icon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_gta6"
            android:roundIcon="@mipmap/vibe_launcher_gta6_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeCyberpunkIcon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_cyberpunk"
            android:roundIcon="@mipmap/vibe_launcher_cyberpunk_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeBarbieIcon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_barbie"
            android:roundIcon="@mipmap/vibe_launcher_barbie_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeScifiIcon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_scifi"
            android:roundIcon="@mipmap/vibe_launcher_scifi_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VibeBatmanIcon"
            android:targetActivity="org.telegram.ui.LaunchActivity"
            android:icon="@mipmap/vibe_launcher_batman"
            android:roundIcon="@mipmap/vibe_launcher_batman_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
                <category android:name="android.intent.category.MULTIWINDOW_LAUNCHER" />
            </intent-filter>
            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />
        </activity-alias>

        <activity-alias
            android:enabled="false"
            android:name="org.telegram.messenger.VintageIcon\"""",
    )

    replace_once("gradle.properties", "APP_PACKAGE=org.telegram.messenger", "APP_PACKAGE=com.vibe.telegram")

    replace_once(
        "TMessagesProj/src/main/res/values/strings.xml",
        '    <string name="AppName">Telegram</string>\n    <string name="AppNameBeta">Telegram Beta</string>',
        '    <string name="AppName">Vibe Tele</string>\n    <string name="AppNameBeta">Vibe Tele Beta</string>',
    )

    for mf in [
        "TMessagesProj/config/release/AndroidManifest.xml",
        "TMessagesProj/config/release/AndroidManifest_SDK23.xml",
    ]:
        replace_once(mf, 'android:label="Telegram FOSS"', 'android:label="Vibe Tele"')

    for mf in [
        "TMessagesProj/config/debug/AndroidManifest.xml",
        "TMessagesProj/config/debug/AndroidManifest_SDK23.xml",
    ]:
        replace_once(mf, 'android:label="Telegram FOSS Beta"', 'android:label="Vibe Tele Beta"')

    replace_once(
        "TMessagesProj/proguard-rules.pro",
        "# Osmdroid\n-dontwarn org.osmdroid.**",
        "# Osmdroid\n-dontwarn org.osmdroid.**\n\n# Vibe Telegram modular packages\n-keep class org.vibe.telegram.** { *; }\n-dontwarn org.vibe.telegram.**",
    )

    # TMessagesProj/build.gradle: safe API_KEYS resolution + minSdkVersion 28 (Android 9+)
    replace_once(
        "TMessagesProj/build.gradle",
        """//return an api key from a properties file.
def getAppId(){
    Properties properties = new Properties()
    properties.load(new FileInputStream("./API_KEYS"))
    return properties.get("APP_ID")
}
def getAppHash(){
    Properties properties = new Properties()
    properties.load(new FileInputStream("./API_KEYS"))
    return "\\"" + properties.get("APP_HASH") + "\\""
}""",
        """//return an api key from a properties file or environment variables (CI-safe).
def getAppId(){
    def envId = System.getenv("TG_APP_ID")
    if (envId != null && !envId.trim().isEmpty()) {
        return envId.trim()
    }
    def keyFile = file("../API_KEYS").exists() ? file("../API_KEYS") : file("./API_KEYS")
    if (keyFile.exists()) {
        Properties properties = new Properties()
        properties.load(new FileInputStream(keyFile))
        return properties.get("APP_ID")
    }
    return "4"
}
def getAppHash(){
    def envHash = System.getenv("TG_APP_HASH")
    if (envHash != null && !envHash.trim().isEmpty()) {
        return "\\"" + envHash.trim() + "\\""
    }
    def keyFile = file("../API_KEYS").exists() ? file("../API_KEYS") : file("./API_KEYS")
    if (keyFile.exists()) {
        Properties properties = new Properties()
        properties.load(new FileInputStream(keyFile))
        return "\\"" + properties.get("APP_HASH") + "\\""
    }
    return "\\"014b35b6184100b085b0d0572f9b5103\\""
}""",
    )

    replace_once(
        "TMessagesProj/build.gradle",
        "        minSdkVersion 19\n        targetSdkVersion 33",
        """        minSdkVersion 28
        targetSdkVersion 33
        ndk {
            def abiFilterProp = project.findProperty("vibeAbiFilter")
            if (abiFilterProp != null && !abiFilterProp.toString().trim().isEmpty()) {
                abiFilters abiFilterProp.toString().split(",")
            }
        }""",
    )

    # TMessagesProj_App/build.gradle: add signingConfigs + arm64 flavor + Android 9 minSdkVersion
    replace_once(
        "TMessagesProj_App/build.gradle",
        """    buildTypes {
        debug {""",
        """    signingConfigs {
        release {
            def ksPath = System.getenv("VIBE_KEYSTORE_PATH")
            if (ksPath != null && file(ksPath).exists()) {
                storeFile file(ksPath)
                storePassword System.getenv("VIBE_KEYSTORE_PASSWORD") ?: "vibetelegram"
                keyAlias System.getenv("VIBE_KEY_ALIAS") ?: "vibe"
                keyPassword System.getenv("VIBE_KEY_PASSWORD") ?: "vibetelegram"
            }
        }
    }

    buildTypes {
        debug {""",
    )

    replace_once(
        "TMessagesProj_App/build.gradle",
        """        release {
            debuggable false
            jniDebuggable false
            minifyEnabled true
            shrinkResources false
            multiDexEnabled true
            proguardFiles getDefaultProguardFile('proguard-android.txt'), '../TMessagesProj/proguard-rules.pro'
            ndk.debugSymbolLevel = 'FULL'
        }""",
        """        release {
            debuggable false
            jniDebuggable false
            minifyEnabled true
            shrinkResources false
            multiDexEnabled true
            proguardFiles getDefaultProguardFile('proguard-android.txt'), '../TMessagesProj/proguard-rules.pro'
            ndk.debugSymbolLevel = 'FULL'
            def ksPath = System.getenv("VIBE_KEYSTORE_PATH")
            if (ksPath != null && file(ksPath).exists()) {
                signingConfig signingConfigs.release
            }
        }""",
    )

    replace_once(
        "TMessagesProj_App/build.gradle",
        """        afat {
            ndk {
                abiFilters "armeabi-v7a", "arm64-v8a", "x86", "x86_64"
            }""",
        """        arm64 {
            ndk {
                abiFilters "arm64-v8a"
            }
            sourceSets.debug {
                manifest.srcFile '../TMessagesProj/config/debug/AndroidManifest_SDK23.xml'
            }
            sourceSets.release {
                manifest.srcFile '../TMessagesProj/config/release/AndroidManifest_SDK23.xml'
            }
            minSdkVersion 28
            ext {
                abiVersionCode = 5
            }
        }
        afat {
            ndk {
                abiFilters "armeabi-v7a", "arm64-v8a", "x86", "x86_64"
            }""",
    )

    replace_once(
        "TMessagesProj_App/build.gradle",
        "        minSdkVersion 19\n        targetSdkVersion 33",
        "        minSdkVersion 28\n        targetSdkVersion 33",
    )

    replace_once(
        "TMessagesProj/src/main/java/org/telegram/messenger/ApplicationLoader.java",
        """        super.onCreate();""",
        """        super.onCreate();
        org.vibe.telegram.VibeCrashLogger.install(this);""",
    )

    replace_once(
        "TMessagesProj/src/main/java/org/telegram/messenger/ApplicationLoader.java",
        """        SharedConfig.loadConfig();
        SharedPrefsHelper.init(applicationContext);""",
        """        SharedConfig.loadConfig();
        org.vibe.telegram.VibeConfig.applyStartupOverrides();
        SharedPrefsHelper.init(applicationContext);""",
    )

    replace_once(
        "TMessagesProj/src/main/java/org/telegram/messenger/ApplicationLoader.java",
        """        return new File("/data/data/org.telegram.messenger/files");""",
        """        return new File("/data/data/com.vibe.telegram/files");""",
    )

    emit_patch("01_build_and_branding.patch", files)


def build_02_userconfig_accounts():
    files = [
        "TMessagesProj/src/main/java/org/telegram/messenger/UserConfig.java",
        "TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java",
        "TMessagesProj/src/main/java/org/telegram/ui/LogoutActivity.java",
        "TMessagesProj/jni/tgnet/Defines.h",
        "TMessagesProj/jni/tgnet/ConnectionsManager.cpp",
    ]
    replace_once(
        files[0],
        "    public final static int MAX_ACCOUNT_DEFAULT_COUNT = 3;\n    public final static int MAX_ACCOUNT_COUNT = 4;",
        "    public final static int MAX_ACCOUNT_DEFAULT_COUNT = 16;\n    public final static int MAX_ACCOUNT_COUNT = 16;",
    )
    replace_once(
        files[1],
        """                if (!UserConfig.hasPremiumOnAccounts()) {
                    freeAccounts -= (UserConfig.MAX_ACCOUNT_COUNT - UserConfig.MAX_ACCOUNT_DEFAULT_COUNT);
                }""",
        """                int vibeAllowed = org.vibe.telegram.VibeHooks.getAllowedAccountCount();
                if (!UserConfig.hasPremiumOnAccounts() && UserConfig.getActivatedAccountsCount() >= vibeAllowed) {
                    freeAccounts = 0;
                }""",
    )
    replace_once(
        files[2],
        """                if (!UserConfig.hasPremiumOnAccounts()) {
                    freeAccounts -= (UserConfig.MAX_ACCOUNT_COUNT - UserConfig.MAX_ACCOUNT_DEFAULT_COUNT);
                }""",
        """                int vibeAllowed = org.vibe.telegram.VibeHooks.getAllowedAccountCount();
                if (!UserConfig.hasPremiumOnAccounts() && UserConfig.getActivatedAccountsCount() >= vibeAllowed) {
                    freeAccounts = 0;
                }""",
    )
    replace_once(
        files[3],
        "#define MAX_ACCOUNT_COUNT 5",
        "#define MAX_ACCOUNT_COUNT 16",
    )
    replace_once(
        files[4],
        """ConnectionsManager& ConnectionsManager::getInstance(int32_t instanceNum) {
    switch (instanceNum) {
        case 0:
            static ConnectionsManager instance0(0);
            return instance0;
        case 1:
            static ConnectionsManager instance1(1);
            return instance1;
        case 2:
            static ConnectionsManager instance2(2);
            return instance2;
        case 3:
            static ConnectionsManager instance3(3);
            return instance3;
        case 4:
        default:
            static ConnectionsManager instance4(4);
            return instance4;
    }
}""",
        """ConnectionsManager& ConnectionsManager::getInstance(int32_t instanceNum) {
    switch (instanceNum) {
        case 0:  { static ConnectionsManager instance0(0);   return instance0; }
        case 1:  { static ConnectionsManager instance1(1);   return instance1; }
        case 2:  { static ConnectionsManager instance2(2);   return instance2; }
        case 3:  { static ConnectionsManager instance3(3);   return instance3; }
        case 4:  { static ConnectionsManager instance4(4);   return instance4; }
        case 5:  { static ConnectionsManager instance5(5);   return instance5; }
        case 6:  { static ConnectionsManager instance6(6);   return instance6; }
        case 7:  { static ConnectionsManager instance7(7);   return instance7; }
        case 8:  { static ConnectionsManager instance8(8);   return instance8; }
        case 9:  { static ConnectionsManager instance9(9);   return instance9; }
        case 10: { static ConnectionsManager instance10(10); return instance10; }
        case 11: { static ConnectionsManager instance11(11); return instance11; }
        case 12: { static ConnectionsManager instance12(12); return instance12; }
        case 13: { static ConnectionsManager instance13(13); return instance13; }
        case 14: { static ConnectionsManager instance14(14); return instance14; }
        case 15:
        default: { static ConnectionsManager instance15(15); return instance15; }
    }
}""",
    )
    emit_patch("02_userconfig_accounts.patch", files)


def build_03_messages_controller():
    f = "TMessagesProj/src/main/java/org/telegram/messenger/MessagesController.java"
    # 1. Bypass noforwards
    replace_once(
        f,
        """    public boolean isChatNoForwards(TLRPC.Chat chat) {
        if (chat == null) {
            return false;
        }""",
        """    public boolean isChatNoForwards(TLRPC.Chat chat) {
        if (org.vibe.telegram.VibeHooks.shouldBypassNoForwards()) {
            return false;
        }
        if (chat == null) {
            return false;
        }""",
    )
    # 2. Ghost Mode: Suppress online status
    replace_once(
        f,
        """            if (!ignoreSetOnline && getConnectionsManager().getPauseTime() == 0 && ApplicationLoader.isScreenOn && !ApplicationLoader.mainInterfacePausedStageQueue) {""",
        """            if (!org.vibe.telegram.VibeHooks.shouldSuppressOnlineStatus() && !ignoreSetOnline && getConnectionsManager().getPauseTime() == 0 && ApplicationLoader.isScreenOn && !ApplicationLoader.mainInterfacePausedStageQueue) {""",
    )
    # 3. Ghost Mode: Suppress typing
    replace_once(
        f,
        """        if (!DialogObject.isEncryptedDialog(dialogId)) {
            TLRPC.TL_messages_setTyping req = new TLRPC.TL_messages_setTyping();""",
        """        if (org.vibe.telegram.VibeHooks.shouldSuppressTyping()) {
            return false;
        }
        if (!DialogObject.isEncryptedDialog(dialogId)) {
            TLRPC.TL_messages_setTyping req = new TLRPC.TL_messages_setTyping();""",
    )
    # 4. Ghost Mode: Suppress read receipts
    replace_once(
        f,
        """    private void completeReadTask(ReadTask task) {
        if (task.replyId != 0) {""",
        """    private void completeReadTask(ReadTask task) {
        if (org.vibe.telegram.VibeHooks.shouldSuppressReadReceipt()) {
            return;
        }
        if (task.replyId != 0) {""",
    )
    # 5. Anti-Revoke: TL_updateDeleteMessages
    replace_once(
        f,
        """            } else if (baseUpdate instanceof TLRPC.TL_updateDeleteMessages) {
                TLRPC.TL_updateDeleteMessages update = (TLRPC.TL_updateDeleteMessages) baseUpdate;
                if (deletedMessages == null) {""",
        """            } else if (baseUpdate instanceof TLRPC.TL_updateDeleteMessages) {
                TLRPC.TL_updateDeleteMessages update = (TLRPC.TL_updateDeleteMessages) baseUpdate;
                if (org.vibe.telegram.VibeHooks.onIncomingDeleteMessages(currentAccount, 0L, update.messages)) {
                    continue;
                }
                if (deletedMessages == null) {""",
    )
    # 6. Anti-Revoke: TL_updateDeleteChannelMessages
    replace_once(
        f,
        """            } else if (baseUpdate instanceof TLRPC.TL_updateDeleteChannelMessages) {
                TLRPC.TL_updateDeleteChannelMessages update = (TLRPC.TL_updateDeleteChannelMessages) baseUpdate;
                if (BuildVars.LOGS_ENABLED) {""",
        """            } else if (baseUpdate instanceof TLRPC.TL_updateDeleteChannelMessages) {
                TLRPC.TL_updateDeleteChannelMessages update = (TLRPC.TL_updateDeleteChannelMessages) baseUpdate;
                if (org.vibe.telegram.VibeHooks.onIncomingDeleteMessages(currentAccount, -update.channel_id, update.messages)) {
                    continue;
                }
                if (BuildVars.LOGS_ENABLED) {""",
    )
    # 7. Edit History Logger: TL_updateEditMessage & TL_updateEditChannelMessage
    replace_once(
        f,
        """                MessageObject.getDialogId(message);

                ConcurrentHashMap<Long, Integer> read_max = message.out ? dialogs_read_outbox_max : dialogs_read_inbox_max;""",
        """                MessageObject.getDialogId(message);
                org.vibe.telegram.VibeHooks.archiveEditedMessage(currentAccount, message, this);

                ConcurrentHashMap<Long, Integer> read_max = message.out ? dialogs_read_outbox_max : dialogs_read_inbox_max;""",
    )
    # 8. No Sponsored Messages
    replace_once(
        f,
        """    public SponsoredMessagesInfo getSponsoredMessages(long dialogId) {
        SponsoredMessagesInfo info = sponsoredMessages.get(dialogId);""",
        """    public SponsoredMessagesInfo getSponsoredMessages(long dialogId) {
        if (org.vibe.telegram.VibeHooks.shouldBlockSponsoredMessages()) {
            return null;
        }
        SponsoredMessagesInfo info = sponsoredMessages.get(dialogId);""",
    )
    # 9. Nicegram-style toggleable content restriction bypass
    replace_once(
        f,
        """    public static String getRestrictionReason(ArrayList<TLRPC.TL_restrictionReason> reasons) {
        if (reasons.isEmpty()) {
            return null;
        }
        /*for (int a = 0, N = reasons.size(); a < N; a++) {
            TLRPC.TL_restrictionReason reason = reasons.get(a);
            if ("all".equals(reason.platform) || !ApplicationLoader.isStandaloneBuild() && !BuildVars.isBetaApp() && "android".equals(reason.platform)) {
                return reason.text;
            }
        }*/
        return null;
    }""",
        """    public static String getRestrictionReason(ArrayList<TLRPC.TL_restrictionReason> reasons) {
        if (reasons == null || reasons.isEmpty() || org.vibe.telegram.VibeHooks.shouldBypassContentRestrictions()) {
            return null;
        }
        for (int a = 0, N = reasons.size(); a < N; a++) {
            TLRPC.TL_restrictionReason reason = reasons.get(a);
            if ("all".equals(reason.platform) || !ApplicationLoader.isStandaloneBuild() && !BuildVars.isBetaApp() && "android".equals(reason.platform)) {
                return reason.text;
            }
        }
        return null;
    }""",
    )
    emit_patch("03_messages_controller.patch", [f])


def build_04_messages_storage():
    f = "TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java"
    replace_once(
        f,
        """    private ArrayList<Long> markMessagesAsDeletedInternal(long dialogId, ArrayList<Integer> messages, boolean deleteFiles, int mode, int threadMessageId) {
        SQLiteCursor cursor = null;
        SQLitePreparedStatement state = null;""",
        """    private ArrayList<Long> markMessagesAsDeletedInternal(long dialogId, ArrayList<Integer> messages, boolean deleteFiles, int mode, int threadMessageId) {
        if (mode == 0 && org.vibe.telegram.VibeHooks.shouldSkipLocalDeletion(currentAccount, dialogId, messages)) {
            return new ArrayList<>();
        }
        SQLiteCursor cursor = null;
        SQLitePreparedStatement state = null;""",
    )
    emit_patch("04_messages_storage.patch", [f])


def build_05_file_load_operation():
    f = "TMessagesProj/src/main/java/org/telegram/messenger/FileLoadOperation.java"
    replace_once(
        f,
        """    private void updateParams() {
        if ((preloadPrefixSize > 0 || MessagesController.getInstance(currentAccount).getfileExperimentalParams) && !forceSmallChunk) {
            downloadChunkSizeBig = 1024 * 512;
            maxDownloadRequests = 8;
            maxDownloadRequestsBig = 8;
        } else {
            downloadChunkSizeBig = 1024 * 128;
            maxDownloadRequests = 4;
            maxDownloadRequestsBig = 4;
        }
        maxCdnParts = (int) (FileLoader.DEFAULT_MAX_FILE_SIZE / downloadChunkSizeBig);
    }""",
        """    private void updateParams() {
        org.vibe.telegram.VibeConfig.ensureLoaded();
        if (org.vibe.telegram.VibeConfig.downloadSpeedBoost && !forceSmallChunk) {
            downloadChunkSize = 1024 * 128;
            downloadChunkSizeBig = 1024 * 512;
            downloadChunkSizeAnimation = 1024 * 256;
            maxDownloadRequests = 16;
            maxDownloadRequestsBig = 16;
            maxDownloadRequestsAnimation = 8;
        } else if ((preloadPrefixSize > 0 || MessagesController.getInstance(currentAccount).getfileExperimentalParams) && !forceSmallChunk) {
            downloadChunkSize = 1024 * 32;
            downloadChunkSizeBig = 1024 * 512;
            maxDownloadRequests = 8;
            maxDownloadRequestsBig = 8;
        } else {
            downloadChunkSize = 1024 * 32;
            downloadChunkSizeBig = 1024 * 128;
            maxDownloadRequests = 4;
            maxDownloadRequestsBig = 4;
        }
        maxCdnParts = (int) (FileLoader.DEFAULT_MAX_FILE_SIZE / downloadChunkSizeBig);
    }""",
    )
    emit_patch("05_file_load_operation.patch", [f])


def build_06_profile_and_settings():
    f = "TMessagesProj/src/main/java/org/telegram/ui/ProfileActivity.java"
    # Defensive null-guard on arguments so ProfileActivity can never NPE when opened without args
    replace_once(
        f,
        """    @Override
    public boolean onFragmentCreate() {
        userId = arguments.getLong("user_id", 0);""",
        """    @Override
    public boolean onFragmentCreate() {
        if (arguments == null) {
            arguments = new Bundle();
            arguments.putLong("user_id", UserConfig.getInstance(currentAccount).getClientUserId());
        }
        userId = arguments.getLong("user_id", 0);""",
    )
    # Add vibeSettingsRow & vibeIdDcRow fields
    replace_once(
        f,
        """    private int settingsSectionRow;
    private int settingsSectionRow2;""",
        """    private int settingsSectionRow;
    private int settingsSectionRow2;
    private int vibeSettingsRow;
    private int vibeIdDcRow;""",
    )
    # Click handlers
    replace_once(
        f,
        """            } else if (position == chatRow) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));""",
        """            } else if (position == vibeSettingsRow) {
                presentFragment(new org.vibe.telegram.ui.VibeSettingsActivity());
            } else if (position == vibeIdDcRow) {
                TLRPC.User u = userId != 0 ? getMessagesController().getUser(userId) : null;
                TLRPC.Chat c = chatId != 0 ? getMessagesController().getChat(chatId) : null;
                String idLabel = org.vibe.telegram.VibeHooks.buildIdAndDcLabel(u, c);
                if (idLabel != null) {
                    AndroidUtilities.addToClipboard(idLabel);
                    BulletinFactory.of(ProfileActivity.this).createCopyBulletin("Copied " + idLabel).show();
                }
            } else if (position == chatRow) {
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));""",
    )
    # Reset row indices
    replace_once(
        f,
        """        privacyRow = -1;""",
        """        vibeSettingsRow = -1;
        vibeIdDcRow = -1;
        privacyRow = -1;""",
    )
    # Assign vibeSettingsRow right at top of Settings section
    replace_once(
        f,
        """                settingsSectionRow2 = rowCount++;
                chatRow = rowCount++;""",
        """                settingsSectionRow2 = rowCount++;
                vibeSettingsRow = rowCount++;
                chatRow = rowCount++;""",
    )
    # Assign vibeIdDcRow in user info section
    replace_once(
        f,
        """                if (user != null && username != null) {
                    usernameRow = rowCount++;
                }""",
        """                if (user != null && username != null) {
                    usernameRow = rowCount++;
                }
                if (org.vibe.telegram.VibeConfig.showIdAndDcInfo && (userId != 0 || chatId != 0)) {
                    vibeIdDcRow = rowCount++;
                }""",
    )
    # Mask phone in phoneRow
    replace_once(
        f,
        """                        detailCell.setTextAndValue(text, LocaleController.getString(isFragmentPhoneNumber ? R.string.AnonymousNumber : R.string.PhoneMobile), false);""",
        """                        detailCell.setTextAndValue(org.vibe.telegram.VibeHooks.formatPhoneOrMask(text), LocaleController.getString(isFragmentPhoneNumber ? R.string.AnonymousNumber : R.string.PhoneMobile), false);""",
    )
    # Bind vibeIdDcRow & mask numberRow (preserve setContentDescriptionValueFirst on numberRow)
    replace_once(
        f,
        """                        detailCell.setTextAndValue(value, LocaleController.getString("TapToChangePhone", R.string.TapToChangePhone), true);
                        detailCell.setContentDescriptionValueFirst(false);""",
        """                        detailCell.setTextAndValue(org.vibe.telegram.VibeHooks.formatPhoneOrMask(value), LocaleController.getString("TapToChangePhone", R.string.TapToChangePhone), true);
                        detailCell.setContentDescriptionValueFirst(false);
                    } else if (position == vibeIdDcRow) {
                        TLRPC.User u = userId != 0 ? getMessagesController().getUser(userId) : null;
                        TLRPC.Chat c = chatId != 0 ? getMessagesController().getChat(chatId) : null;
                        String label = org.vibe.telegram.VibeHooks.buildIdAndDcLabel(u, c);
                        detailCell.setTextAndValue(label != null ? label : "", "Vibe ID & Data Center", true);""",
    )
    # Bind vibeSettingsRow icon & text
    replace_once(
        f,
        """                    } else if (position == chatRow) {
                        textCell.setTextAndIcon(LocaleController.getString("ChatSettings", R.string.ChatSettings), R.drawable.msg2_discussion, true);""",
        """                    } else if (position == vibeSettingsRow) {
                        textCell.setTextAndIcon(LocaleController.getString("VibeSettings", R.string.VibeSettings), R.drawable.ic_vibe_settings, true);
                    } else if (position == chatRow) {
                        textCell.setTextAndIcon(LocaleController.getString("ChatSettings", R.string.ChatSettings), R.drawable.msg2_discussion, true);""",
    )
    # isEnabled & getItemViewType
    replace_once(
        f,
        """                return position == notificationRow || position == numberRow || position == privacyRow ||""",
        """                return position == vibeSettingsRow || position == vibeIdDcRow || position == notificationRow || position == numberRow || position == privacyRow ||""",
    )
    replace_once(
        f,
        """            } else if (position == phoneRow || position == locationRow || position == numberRow || position == birthdayRow) {""",
        """            } else if (position == phoneRow || position == locationRow || position == numberRow || position == birthdayRow || position == vibeIdDcRow) {""",
    )
    replace_once(
        f,
        """                    position == sendMessageRow || position == notificationRow || position == privacyRow ||""",
        """                    position == vibeSettingsRow || position == sendMessageRow || position == notificationRow || position == privacyRow ||""",
    )
    replace_once(
        f,
        """            put(++pointer, privacyRow, sparseIntArray);""",
        """            put(++pointer, vibeSettingsRow, sparseIntArray);
            put(++pointer, vibeIdDcRow, sparseIntArray);
            put(++pointer, privacyRow, sparseIntArray);""",
    )
    emit_patch("06_profile_and_settings.patch", [f])


def build_07_dialogs_activity():
    f = "TMessagesProj/src/main/java/org/telegram/ui/DialogsActivity.java"
    # 1. Secret long-press gesture on ActionBar title to open/close Hidden Chats vault
    replace_once(
        f,
        """            if (folderId == 0) {
                actionBar.setSupportsHolidayImage(true);
            }""",
        """            if (folderId == 0) {
                actionBar.setSupportsHolidayImage(true);
                actionBar.setOnLongClickListener(v -> {
                    org.vibe.telegram.VibeHooks.onDialogsHeaderSecretLongPress(getParentActivity(), currentAccount, () -> {
                        if (getActionBar() != null) {
                            getActionBar().setTitle(org.vibe.telegram.VibeConfig.showingHiddenChats
                                    ? "Hidden Chats"
                                    : (org.vibe.telegram.VibeConfig.whatsappIosUi ? "Chats" : LocaleController.getString("AppName", R.string.AppName)));
                        }
                        updateVisibleRows(0);
                        NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                    });
                    return true;
                });
            }""",
    )
    # 2. Filter hidden chats & boost AgyConfig local pinned dialogs
    replace_once(
        f,
        """        if (dialogsType == DIALOGS_TYPE_DEFAULT) {
            return messagesController.getDialogs(folderId);
        }""",
        """        if (dialogsType == DIALOGS_TYPE_DEFAULT) {
            return org.vibe.telegram.VibeHooks.filterAndSortDialogs(currentAccount, messagesController.getDialogs(folderId));
        }""",
    )
    # 3. Per-chat PIN / Biometric lock interception
    replace_once(
        f,
        """    public void didSelectResult(final long dialogId, int topicId, boolean useAlert, final boolean param, TopicsFragment topicsFragment) {
        if (!checkCanWrite(dialogId)) {""",
        """    public void didSelectResult(final long dialogId, int topicId, boolean useAlert, final boolean param, TopicsFragment topicsFragment) {
        if (org.vibe.telegram.VibeHooks.interceptLockedDialogOpen(getParentActivity(), currentAccount, dialogId,
                () -> didSelectResult(dialogId, topicId, useAlert, param, topicsFragment))) {
            return;
        }
        if (!checkCanWrite(dialogId)) {""",
    )
    # 4. Completely hide Stories bar when disabled (keep newVisibility effectively final)
    replace_once(
        f,
        """        boolean onlySelfStories = !isArchive() && getStoriesController().hasOnlySelfStories();
        boolean newVisibility;
        if (isArchive()) {
            newVisibility = !getStoriesController().getHiddenList().isEmpty();
        } else {
            newVisibility = !onlySelfStories && getStoriesController().hasStories();
            onlySelfStories = getStoriesController().hasOnlySelfStories();
        }""",
        """        boolean vibeHideStories = org.vibe.telegram.VibeHooks.shouldHideStories();
        boolean onlySelfStories = !vibeHideStories && !isArchive() && getStoriesController().hasOnlySelfStories();
        boolean newVisibility;
        if (vibeHideStories) {
            newVisibility = false;
        } else if (isArchive()) {
            newVisibility = !getStoriesController().getHiddenList().isEmpty();
        } else {
            newVisibility = !onlySelfStories && getStoriesController().hasStories();
            onlySelfStories = getStoriesController().hasOnlySelfStories();
        }""",
    )
    # 5. WhatsApp iOS Style Bottom Tab Bar & clean spacing in DialogsActivity
    replace_once(
        f,
        """        contentView.addView(dialogStoriesCell, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, DialogStoriesCell.HEIGHT_IN_DP));
        updateStoriesVisibility(false);
        return fragmentView;""",
        """        contentView.addView(dialogStoriesCell, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, DialogStoriesCell.HEIGHT_IN_DP));
        updateStoriesVisibility(false);
        org.vibe.telegram.VibeConfig.ensureLoaded();
        if (org.vibe.telegram.VibeConfig.whatsappIosUi && !onlySelect && folderId == 0 && initialDialogsType == DIALOGS_TYPE_DEFAULT) {
            actionBar.setCastShadows(false);
            if (!org.vibe.telegram.VibeConfig.showingHiddenChats) {
                actionBar.setTitle("Chats");
            }
            if (floatingButtonContainer != null && floatingButtonContainer.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams fabLp = (FrameLayout.LayoutParams) floatingButtonContainer.getLayoutParams();
                fabLp.bottomMargin = AndroidUtilities.dp(org.vibe.telegram.ui.VibeIosBottomBar.BAR_HEIGHT_DP + 16);
                floatingButtonContainer.setLayoutParams(fabLp);
            }
            if (viewPages != null && viewPages.length > 0 && viewPages[0] != null && viewPages[0].listView != null) {
                viewPages[0].listView.setClipToPadding(false);
                viewPages[0].listView.setPadding(
                        viewPages[0].listView.getPaddingLeft(),
                        viewPages[0].listView.getPaddingTop(),
                        viewPages[0].listView.getPaddingRight(),
                        AndroidUtilities.dp(org.vibe.telegram.ui.VibeIosBottomBar.BAR_HEIGHT_DP + 12));
            }
            org.vibe.telegram.ui.VibeIosBottomBar iosBottomBar = new org.vibe.telegram.ui.VibeIosBottomBar(context);
            iosBottomBar.setTabClickListener(tabIndex -> {
                if (getParentActivity() == null || isFinishing()) {
                    return;
                }
                if (tabIndex == org.vibe.telegram.ui.VibeIosBottomBar.TAB_CHATS) {
                    if (viewPages != null && viewPages.length > 0 && viewPages[0] != null && viewPages[0].listView != null) {
                        viewPages[0].listView.smoothScrollToPosition(0);
                    }
                } else if (tabIndex == org.vibe.telegram.ui.VibeIosBottomBar.TAB_CALLS) {
                    presentFragment(new org.telegram.ui.CallLogActivity());
                } else if (tabIndex == org.vibe.telegram.ui.VibeIosBottomBar.TAB_VIBE_SETTINGS) {
                    presentFragment(new org.vibe.telegram.ui.VibeSettingsActivity());
                } else if (tabIndex == org.vibe.telegram.ui.VibeIosBottomBar.TAB_PROFILE) {
                    android.os.Bundle profileArgs = new android.os.Bundle();
                    profileArgs.putLong("user_id", UserConfig.getInstance(currentAccount).getClientUserId());
                    presentFragment(new org.telegram.ui.ProfileActivity(profileArgs));
                }
            });
            contentView.addView(iosBottomBar, LayoutHelper.createFrame(
                    LayoutHelper.MATCH_PARENT,
                    org.vibe.telegram.ui.VibeIosBottomBar.BAR_HEIGHT_DP + 1,
                    Gravity.BOTTOM));
        }
        return fragmentView;""",
    )
    # 6. Show pending VibeCrashLogger report dialog on resume if a previous crash occurred
    replace_once(
        f,
        """    @Override
    public void onResume() {
        super.onResume();
        if (dialogStoriesCell != null) {""",
        """    @Override
    public void onResume() {
        super.onResume();
        org.vibe.telegram.VibeCrashLogger.showPendingCrashDialog(getParentActivity());
        if (dialogStoriesCell != null) {""",
    )
    emit_patch("07_dialogs_activity.patch", [f])


def build_08_chat_activity_and_cells():
    files = [
        "TMessagesProj/src/main/java/org/telegram/ui/ChatActivity.java",
        "TMessagesProj/src/main/java/org/telegram/ui/Cells/ChatMessageCell.java",
        "TMessagesProj/src/main/java/org/telegram/messenger/MessageObject.java",
    ]
    ca = files[0]
    # 1. Option & menu ID constants
    replace_once(
        ca,
        """    private final static int OPTION_REMOVE_ADS = 35;""",
        """    private final static int OPTION_REMOVE_ADS = 35;
    private final static int OPTION_VIBE_EDIT_HISTORY = 190;""",
    )
    replace_once(
        ca,
        """    private final static int clear_history = 15;""",
        """    private final static int clear_history = 15;
    private final static int vibe_local_pin = 191;
    private final static int vibe_hide_chat = 192;
    private final static int vibe_lock_chat = 193;""",
    )
    # 2. Custom Double-Tap action remapping
    replace_once(
        ca,
        """            ReactionsEffectOverlay.removeCurrent(false);
            String reactionString = getMediaDataController().getDoubleTapReaction();""",
        """            org.vibe.telegram.VibeConfig.ensureLoaded();
            int vibeDoubleTap = org.vibe.telegram.VibeConfig.doubleTapAction;
            if (vibeDoubleTap == org.vibe.telegram.VibeConfig.DOUBLE_TAP_NONE) {
                return;
            } else if (vibeDoubleTap == org.vibe.telegram.VibeConfig.DOUBLE_TAP_REPLY) {
                showFieldPanelForReply(primaryMessage);
                return;
            } else if (vibeDoubleTap == org.vibe.telegram.VibeConfig.DOUBLE_TAP_COPY) {
                CharSequence txt = primaryMessage.caption != null ? primaryMessage.caption : primaryMessage.messageText;
                if (!TextUtils.isEmpty(txt)) {
                    AndroidUtilities.addToClipboard(txt);
                    BulletinFactory.of(ChatActivity.this).createCopyBulletin(LocaleController.getString("TextCopied", R.string.TextCopied)).show();
                }
                return;
            } else if (vibeDoubleTap == org.vibe.telegram.VibeConfig.DOUBLE_TAP_FORWARD) {
                selectedObject = primaryMessage;
                processSelectedOption(OPTION_FORWARD);
                return;
            } else if (vibeDoubleTap == org.vibe.telegram.VibeConfig.DOUBLE_TAP_SAVE) {
                ArrayList<MessageObject> fwd = new ArrayList<>();
                fwd.add(primaryMessage);
                getSendMessagesHelper().sendMessage(fwd, getUserConfig().getClientUserId(), false, false, true, 0);
                BulletinFactory.of(ChatActivity.this).createSimpleBulletin(R.raw.saved_messages, "Saved to Saved Messages").show();
                return;
            }
            if (org.vibe.telegram.VibeHooks.shouldDisableReactionsAndAnimEmoji()) {
                return;
            }
            ReactionsEffectOverlay.removeCurrent(false);
            String reactionString = getMediaDataController().getDoubleTapReaction();""",
    )
    # 3. Chat 3-dot header menu items (Local Pin, Hide Chat, Lock Chat)
    replace_once(
        ca,
        """            translateItem = headerItem.lazilyAddSubItem(translate, R.drawable.msg_translate, LocaleController.getString("TranslateMessage", R.string.TranslateMessage));
            updateTranslateItemVisibility();""",
        """            translateItem = headerItem.lazilyAddSubItem(translate, R.drawable.msg_translate, LocaleController.getString("TranslateMessage", R.string.TranslateMessage));
            updateTranslateItemVisibility();
            headerItem.lazilyAddSubItem(vibe_local_pin, R.drawable.msg_pin, LocaleController.getString("VibeToggleLocalPin", R.string.VibeToggleLocalPin));
            headerItem.lazilyAddSubItem(vibe_hide_chat, R.drawable.msg_secret, LocaleController.getString("VibeToggleHidden", R.string.VibeToggleHidden));
            headerItem.lazilyAddSubItem(vibe_lock_chat, R.drawable.msg_pin_code, LocaleController.getString("VibeToggleLock", R.string.VibeToggleLock));""",
    )
    replace_once(
        ca,
        """                } else if (id == translate) {
                    getMessagesController().getTranslateController().setHideTranslateDialog(getDialogId(), false, true);
                    if (!getMessagesController().getTranslateController().toggleTranslatingDialog(getDialogId(), true)) {
                        updateTopPanel(true);
                    }""",
        """                } else if (id == vibe_local_pin) {
                    org.vibe.telegram.AgyConfig.toggleLocalPin(currentAccount, dialog_id);
                    boolean pinnedNow = org.vibe.telegram.AgyConfig.isLocallyPinned(currentAccount, dialog_id);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                    if (getParentActivity() != null) {
                        android.widget.Toast.makeText(getParentActivity(), pinnedNow ? "Pinned locally (AgyConfig)" : "Removed local pin", android.widget.Toast.LENGTH_SHORT).show();
                    }
                } else if (id == vibe_hide_chat) {
                    boolean nextHide = !org.vibe.telegram.VibeConfig.isDialogHidden(currentAccount, dialog_id);
                    org.vibe.telegram.VibeConfig.setDialogHidden(currentAccount, dialog_id, nextHide);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.dialogsNeedReload);
                    if (getParentActivity() != null) {
                        android.widget.Toast.makeText(getParentActivity(), nextHide ? "Chat moved to Hidden Vault (long-press header to reveal)" : "Chat restored to main list", android.widget.Toast.LENGTH_SHORT).show();
                    }
                } else if (id == vibe_lock_chat) {
                    boolean nextLock = !org.vibe.telegram.VibeConfig.isDialogLocked(currentAccount, dialog_id);
                    org.vibe.telegram.VibeConfig.setDialogLocked(currentAccount, dialog_id, nextLock);
                    if (getParentActivity() != null) {
                        if (nextLock && !org.vibe.telegram.VibeSecurityManager.hasPinConfigured()) {
                            org.vibe.telegram.VibeSecurityManager.showSetPinDialog(getParentActivity(), null);
                        } else {
                            android.widget.Toast.makeText(getParentActivity(), nextLock ? "Per-chat passcode enabled" : "Per-chat passcode removed", android.widget.Toast.LENGTH_SHORT).show();
                        }
                    }
                } else if (id == translate) {
                    getMessagesController().getTranslateController().setHideTranslateDialog(getDialogId(), false, true);
                    if (!getMessagesController().getTranslateController().toggleTranslatingDialog(getDialogId(), true)) {
                        updateTopPanel(true);
                    }""",
    )
    # 4. Bypass FLAG_SECURE screenshots on protected chats
    replace_once(
        ca,
        """        flagSecure = new FlagSecureReason(getParentActivity().getWindow(), () -> currentEncryptedChat != null || getMessagesController().isChatNoForwards(currentChat));""",
        """        flagSecure = new FlagSecureReason(getParentActivity().getWindow(), () -> !org.vibe.telegram.VibeHooks.shouldBypassNoForwards() && (currentEncryptedChat != null || getMessagesController().isChatNoForwards(currentChat)));""",
    )
    # 5. Add "View Edit History" in message context menu
    replace_once(
        ca,
        """            if (options.isEmpty() && optionsView == null) {
                return false;
            }""",
        """            if (selectedObject != null && org.vibe.telegram.VibeHooks.hasEditHistory(selectedObject)) {
                items.add(LocaleController.getString("VibeViewEditHistory", R.string.VibeViewEditHistory));
                options.add(OPTION_VIBE_EDIT_HISTORY);
                icons.add(R.drawable.msg_edit);
            }
            if (options.isEmpty() && optionsView == null) {
                return false;
            }""",
    )
    # 6. Disable quick reactions overlay when disabled
    replace_once(
        ca,
        """            final boolean isReactionsAvailableFinal = isReactionsAvailable;""",
        """            final boolean isReactionsAvailableFinal = isReactionsAvailable && !org.vibe.telegram.VibeHooks.shouldDisableReactionsAndAnimEmoji();""",
    )
    # 7. Handle OPTION_VIBE_EDIT_HISTORY in processSelectedOption
    replace_once(
        ca,
        """        switch (option) {
            case OPTION_RETRY: {""",
        """        switch (option) {
            case OPTION_VIBE_EDIT_HISTORY: {
                org.vibe.telegram.ui.VibeEditHistorySheet.show(getParentActivity(), selectedObject);
                break;
            }
            case OPTION_RETRY: {""",
    )

    # ChatMessageCell: [Deleted] + #msgId timestamp decoration & disable reactions draw
    cmc = files[1]
    replace_once(
        cmc,
        """        timeTextWidth = timeWidth = (int) Math.ceil(Theme.chat_timePaint.measureText(currentTimeString, 0, currentTimeString == null ? 0 : currentTimeString.length()));""",
        """        currentTimeString = org.vibe.telegram.VibeHooks.decorateTimestamp(messageObject, currentTimeString);
        timeTextWidth = timeWidth = (int) Math.ceil(Theme.chat_timePaint.measureText(currentTimeString, 0, currentTimeString == null ? 0 : currentTimeString.length()));""",
    )
    replace_once(
        cmc,
        """    public void drawReactionsLayout(Canvas canvas, float alpha) {""",
        """    public void drawReactionsLayout(Canvas canvas, float alpha) {
        if (org.vibe.telegram.VibeHooks.shouldDisableReactionsAndAnimEmoji()) {
            return;
        }""",
    )

    # MessageObject: disable animated emoji + bypass noforwards
    mo = files[2]
    replace_once(
        mo,
        """    public boolean isAnimatedEmoji() {
        return emojiAnimatedSticker != null || emojiAnimatedStickerId != null;
    }""",
        """    public boolean isAnimatedEmoji() {
        if (org.vibe.telegram.VibeHooks.shouldDisableReactionsAndAnimEmoji()) {
            return false;
        }
        return emojiAnimatedSticker != null || emojiAnimatedStickerId != null;
    }""",
    )
    replace_once(
        mo,
        """        return !(messageOwner instanceof TLRPC.TL_message_secret) && !needDrawBluredPreview() && !isLiveLocation() && type != MessageObject.TYPE_PHONE_CALL && !isSponsored() && !messageOwner.noforwards;""",
        """        return !(messageOwner instanceof TLRPC.TL_message_secret) && !needDrawBluredPreview() && !isLiveLocation() && type != MessageObject.TYPE_PHONE_CALL && !isSponsored() && (org.vibe.telegram.VibeHooks.shouldBypassNoForwards() || !messageOwner.noforwards);""",
    )

    emit_patch("08_chat_activity_and_cells.patch", files)


def build_09_ai_voice_and_translate():
    files = [
        "TMessagesProj/src/main/java/org/telegram/ui/Components/TranscribeButton.java",
        "TMessagesProj/src/main/java/org/telegram/messenger/TranslateController.java",
        "TMessagesProj/src/main/java/org/telegram/messenger/SendMessagesHelper.java",
    ]
    # 1. Voice-to-Text via External AI (Whisper / Gemini)
    replace_once(
        files[0],
        """                if (BuildVars.LOGS_ENABLED) {
                    FileLog.d("sending Transcription request, msg_id=" + messageId + " dialog_id=" + dialogId);
                }""",
        """                if (org.vibe.telegram.VibeHooks.handleExternalVoiceTranscription(messageObject)) {
                    return;
                }
                if (BuildVars.LOGS_ENABLED) {
                    FileLog.d("sending Transcription request, msg_id=" + messageId + " dialog_id=" + dialogId);
                }""",
    )
    # 2. Unlock Real-Time Auto-Translate Chat without Premium & route through VibeAiService
    replace_once(
        files[1],
        """    public boolean isFeatureAvailable() {
        return isChatTranslateEnabled() && UserConfig.getInstance(currentAccount).isPremium();
    }""",
        """    public boolean isFeatureAvailable() {
        org.vibe.telegram.VibeConfig.ensureLoaded();
        if (org.vibe.telegram.VibeConfig.aiAutoTranslate) {
            return true;
        }
        return isChatTranslateEnabled() && UserConfig.getInstance(currentAccount).isPremium();
    }""",
    )
    replace_once(
        files[1],
        """                TLRPC.TL_messages_translateText req = new TLRPC.TL_messages_translateText();
                req.flags |= 1;
                req.peer = getMessagesController().getInputPeer(dialogId);
                req.id = pendingTranslation1.messageIds;
                req.to_lang = pendingTranslation1.language;""",
        """                org.vibe.telegram.VibeConfig.ensureLoaded();
                if (org.vibe.telegram.VibeConfig.aiAutoTranslate) {
                    final ArrayList<Integer> vIds;
                    final ArrayList<Utilities.Callback3<Integer, TLRPC.TL_textWithEntities, String>> vCallbacks;
                    final ArrayList<TLRPC.TL_textWithEntities> vTexts;
                    synchronized (TranslateController.this) {
                        vIds = new ArrayList<>(pendingTranslation1.messageIds);
                        vCallbacks = new ArrayList<>(pendingTranslation1.callbacks);
                        vTexts = new ArrayList<>(pendingTranslation1.messageTexts);
                    }
                    java.util.List<String> plainInputs = new ArrayList<>(vTexts.size());
                    for (int i = 0; i < vTexts.size(); i++) {
                        plainInputs.add(vTexts.get(i) != null ? vTexts.get(i).text : "");
                    }
                    org.vibe.telegram.VibeAiService.translateBatch(plainInputs, pendingTranslation1.language, translatedList -> {
                        int count = Math.min(vCallbacks.size(), translatedList.size());
                        for (int i = 0; i < count; i++) {
                            String tr = translatedList.get(i);
                            if (tr != null) {
                                TLRPC.TL_textWithEntities out = new TLRPC.TL_textWithEntities();
                                out.text = tr;
                                vCallbacks.get(i).run(vIds.get(i), out, pendingTranslation1.language);
                            } else {
                                vCallbacks.get(i).run(vIds.get(i), null, pendingTranslation1.language);
                            }
                        }
                        synchronized (TranslateController.this) {
                            for (int i = 0; i < vIds.size(); i++) {
                                loadingTranslations.remove(vIds.get(i));
                            }
                        }
                    });
                    return;
                }
                TLRPC.TL_messages_translateText req = new TLRPC.TL_messages_translateText();
                req.flags |= 1;
                req.peer = getMessagesController().getInputPeer(dialogId);
                req.id = pendingTranslation1.messageIds;
                req.to_lang = pendingTranslation1.language;""",
    )
    # 3. Outgoing auto-translation hook in SendMessagesHelper
    replace_once(
        files[2],
        """    public void sendMessage(SendMessageParams sendMessageParams) {
        String message = sendMessageParams.message;""",
        """    public void sendMessage(SendMessageParams sendMessageParams) {
        org.vibe.telegram.VibeConfig.ensureLoaded();
        if (org.vibe.telegram.VibeConfig.aiAutoTranslate
                && org.vibe.telegram.VibeConfig.aiTranslateOutgoing
                && sendMessageParams != null
                && !android.text.TextUtils.isEmpty(sendMessageParams.message)
                && sendMessageParams.photo == null
                && sendMessageParams.document == null
                && (sendMessageParams.params == null || !"1".equals(sendMessageParams.params.get("vibe_translated")))
                && getMessagesController().getTranslateController().isTranslatingDialog(sendMessageParams.peer)) {
            if (sendMessageParams.params == null) {
                sendMessageParams.params = new HashMap<>();
            }
            sendMessageParams.params.put("vibe_translated", "1");
            String targetLang = getMessagesController().getTranslateController().getDialogTranslateTo(sendMessageParams.peer);
            org.vibe.telegram.VibeAiService.translateText(sendMessageParams.message, targetLang, new org.vibe.telegram.VibeAiService.TextCallback() {
                @Override
                public void onSuccess(String result) {
                    if (!android.text.TextUtils.isEmpty(result)) {
                        sendMessageParams.message = result;
                    }
                    sendMessage(sendMessageParams);
                }
                @Override
                public void onError(String error) {
                    sendMessage(sendMessageParams);
                }
            });
            return;
        }
        String message = sendMessageParams.message;""",
    )
    emit_patch("09_ai_voice_and_translate.patch", files)


def build_10_voip_theme_and_drawer():
    files = [
        "TMessagesProj/src/main/java/org/telegram/ui/Components/voip/VoIPHelper.java",
        "TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java",
        "TMessagesProj/src/main/java/org/telegram/messenger/AndroidUtilities.java",
        "TMessagesProj/src/main/java/org/telegram/ui/LauncherIconController.java",
        "TMessagesProj/src/main/java/org/telegram/ui/Cells/DrawerProfileCell.java",
        "TMessagesProj/src/main/java/org/telegram/ui/Adapters/DrawerLayoutAdapter.java",
        "TMessagesProj/src/main/java/org/telegram/ui/LaunchActivity.java",
    ]
    # 1. Confirm Before Call in VoIPHelper
    replace_once(
        files[0],
        """			if (permissions.isEmpty()) {
				initiateCall(user, null, null, videoCall, canVideoCall, false, null, activity, null, accountInstance);
			} else {""",
        """			if (permissions.isEmpty()) {
				String targetName = user != null ? ContactsController.formatName(user.first_name, user.last_name) : "";
				if (org.vibe.telegram.VibeHooks.confirmBeforeCallIfNeeded(activity, targetName, videoCall,
						() -> initiateCall(user, null, null, videoCall, canVideoCall, false, null, activity, null, accountInstance))) {
					return;
				}
				initiateCall(user, null, null, videoCall, canVideoCall, false, null, activity, null, accountInstance);
			} else {""",
    )
    replace_once(
        files[0],
        """			if (permissions.isEmpty()) {
				initiateCall(null, chat, hash, false, false, createCall, checkJoiner, activity, fragment, accountInstance);
			} else {""",
        """			if (permissions.isEmpty()) {
				String targetName = chat != null ? chat.title : "";
				if (org.vibe.telegram.VibeHooks.confirmBeforeCallIfNeeded(activity, targetName, false,
						() -> initiateCall(null, chat, hash, false, false, createCall, checkJoiner, activity, fragment, accountInstance))) {
					return;
				}
				initiateCall(null, chat, hash, false, false, createCall, checkJoiner, activity, fragment, accountInstance);
			} else {""",
    )
    # 2. Live Full-App Vibe Theme Engine in Theme.java (colors map, ResourcesProvider, getColor, isDark, wallpaper)
    replace_once(
        files[1],
        """        if (accent != null) {
            shouldDrawGradientIcons = accent.fillAccentColors(currentColorsNoAccent, currentColors);
        }
        if (!messages) {""",
        """        if (accent != null) {
            shouldDrawGradientIcons = accent.fillAccentColors(currentColorsNoAccent, currentColors);
        }
        org.vibe.telegram.VibeThemeManager.applyOverridesIntoMap(currentColors);
        if (!messages) {""",
    )
    replace_once(
        files[1],
        """    public static boolean isCurrentThemeDark() {
        return currentTheme.isDark();
    }""",
        """    public static boolean isCurrentThemeDark() {
        Boolean vibeDark = org.vibe.telegram.VibeThemeManager.isOverrideDark();
        if (vibeDark != null) {
            return vibeDark;
        }
        return currentTheme.isDark();
    }""",
    )
    replace_once(
        files[1],
        """    public static int getColor(int key, boolean[] isDefault, boolean ignoreAnimation) {
        if (!ignoreAnimation && animatingColors != null) {""",
        """    public static int getColor(int key, boolean[] isDefault, boolean ignoreAnimation) {
        int vibeColor = org.vibe.telegram.VibeThemeManager.resolveColorOverride(key);
        if (vibeColor != 0) {
            if (isDefault != null && isDefault.length > 0) {
                isDefault[0] = false;
            }
            return vibeColor;
        }
        if (!ignoreAnimation && animatingColors != null) {""",
    )
    replace_once(
        files[1],
        """    public static Drawable getCachedWallpaperNonBlocking() {
        if (themedWallpaper != null) {""",
        """    public static Drawable getCachedWallpaperNonBlocking() {
        Drawable vibeWp = org.vibe.telegram.VibeThemeManager.getWallpaperDrawable();
        if (vibeWp != null) {
            return vibeWp;
        }
        if (themedWallpaper != null) {""",
    )
    replace_once(
        files[1],
        """    public static boolean isWallpaperMotion() {
        return isWallpaperMotion;
    }

    public static boolean isPatternWallpaper() {""",
        """    public static boolean isWallpaperMotion() {
        if (org.vibe.telegram.VibeThemeManager.hasCustomWallpaper()) {
            return false;
        }
        return isWallpaperMotion;
    }

    public static boolean isPatternWallpaper() {
        if (org.vibe.telegram.VibeThemeManager.hasCustomWallpaper()) {
            return false;
        }""",
    )
    # 3. Custom System Fonts in AndroidUtilities.getTypeface
    replace_once(
        files[2],
        """    public static Typeface getTypeface(String assetPath) {
        synchronized (typefaceCache) {""",
        """    public static Typeface getTypeface(String assetPath) {
        Typeface vibeFont = org.vibe.telegram.VibeThemeManager.resolveTypefaceOverride(assetPath);
        if (vibeFont != null) {
            return vibeFont;
        }
        synchronized (typefaceCache) {""",
    )
    # 4. Unlock all custom launcher icons + register 7 theme-matched Vibe icons & guard PackageManager calls
    replace_once(
        files[3],
        """    public static void tryFixLauncherIconIfNeeded() {
        for (LauncherIcon icon : LauncherIcon.values()) {
            if (isEnabled(icon)) {
                return;
            }
        }

        setIcon(LauncherIcon.DEFAULT);
    }""",
        """    public static void tryFixLauncherIconIfNeeded() {
        try {
            for (LauncherIcon icon : LauncherIcon.values()) {
                if (isEnabled(icon)) {
                    return;
                }
            }

            setIcon(LauncherIcon.DEFAULT);
        } catch (Throwable ignored) {
        }
    }""",
    )
    replace_once(
        files[3],
        """    public enum LauncherIcon {
        DEFAULT("DefaultIcon", R.drawable.icon_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconDefault),
        VINTAGE("VintageIcon", R.drawable.icon_6_background_sa, R.mipmap.icon_6_foreground_sa, R.string.AppIconVintage),
        AQUA("AquaIcon", R.drawable.icon_4_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconAqua),
        PREMIUM("PremiumIcon", R.drawable.icon_3_background_sa, R.mipmap.icon_3_foreground_sa, R.string.AppIconPremium, true),
        TURBO("TurboIcon", R.drawable.icon_5_background_sa, R.mipmap.icon_5_foreground_sa, R.string.AppIconTurbo, true),
        NOX("NoxIcon", R.mipmap.icon_2_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconNox, true);""",
        """    public enum LauncherIcon {
        VIBE_IOS("VibeIosIcon", R.drawable.vibe_icon_ios_bg, R.drawable.vibe_icon_ios_fg, R.string.VibeIconIos),
        DEFAULT("DefaultIcon", R.drawable.vibe_icon_bg, R.drawable.vibe_icon_fg, R.string.VibeIconDefault),
        VIBE_GTA6("VibeGta6Icon", R.drawable.vibe_icon_gta6_bg, R.drawable.vibe_icon_gta6_fg, R.string.VibeIconGta6),
        VIBE_CYBERPUNK("VibeCyberpunkIcon", R.drawable.vibe_icon_cyberpunk_bg, R.drawable.vibe_icon_cyberpunk_fg, R.string.VibeIconCyberpunk),
        VIBE_BARBIE("VibeBarbieIcon", R.drawable.vibe_icon_barbie_bg, R.drawable.vibe_icon_barbie_fg, R.string.VibeIconBarbie),
        VIBE_SCIFI("VibeScifiIcon", R.drawable.vibe_icon_scifi_bg, R.drawable.vibe_icon_scifi_fg, R.string.VibeIconScifi),
        VIBE_BATMAN("VibeBatmanIcon", R.drawable.vibe_icon_batman_bg, R.drawable.vibe_icon_batman_fg, R.string.VibeIconBatman),
        VINTAGE("VintageIcon", R.drawable.icon_6_background_sa, R.mipmap.icon_6_foreground_sa, R.string.AppIconVintage),
        AQUA("AquaIcon", R.drawable.icon_4_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconAqua),
        PREMIUM("PremiumIcon", R.drawable.icon_3_background_sa, R.mipmap.icon_3_foreground_sa, R.string.AppIconPremium, false),
        TURBO("TurboIcon", R.drawable.icon_5_background_sa, R.mipmap.icon_5_foreground_sa, R.string.AppIconTurbo, false),
        NOX("NoxIcon", R.mipmap.icon_2_background_sa, R.mipmap.icon_foreground_sa, R.string.AppIconNox, false);""",
    )
    replace_once(
        files[3],
        """    public static void setIcon(LauncherIcon icon) {
        Context ctx = ApplicationLoader.applicationContext;
        PackageManager pm = ctx.getPackageManager();
        for (LauncherIcon i : LauncherIcon.values()) {
            pm.setComponentEnabledSetting(i.getComponentName(ctx), i == icon ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED :
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
        }
    }""",
        """    public static void setIcon(LauncherIcon icon) {
        if (icon == null) {
            return;
        }
        try {
            Context ctx = ApplicationLoader.applicationContext;
            PackageManager pm = ctx.getPackageManager();
            // Enable the newly selected launcher icon first so Android never sees zero active launcher icons
            pm.setComponentEnabledSetting(icon.getComponentName(ctx),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            for (LauncherIcon i : LauncherIcon.values()) {
                if (i != icon) {
                    pm.setComponentEnabledSetting(i.getComponentName(ctx),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                }
            }
        } catch (Throwable ignored) {
        }
    }""",
    )
    replace_once(
        files[3],
        """            this.premium = premium;""",
        """            this.premium = false;""",
    )
    # 5. Mask phone number in DrawerProfileCell
    replace_once(
        files[4],
        """        phoneTextView.setText(PhoneFormat.getInstance().format("+" + user.phone));""",
        """        phoneTextView.setText(org.vibe.telegram.VibeHooks.formatPhoneOrMask(PhoneFormat.getInstance().format("+" + user.phone)));""",
    )
    # 6. Add Vibe Settings entry to Navigation Drawer too
    replace_once(
        files[5],
        """        items.add(new Item(8, LocaleController.getString("Settings", R.string.Settings), settingsIcon));""",
        """        items.add(new Item(8, LocaleController.getString("Settings", R.string.Settings), settingsIcon));
        items.add(new Item(190, LocaleController.getString("VibeSettings", R.string.VibeSettings), R.drawable.ic_vibe_settings));""",
    )
    replace_once(
        files[6],
        """                } else if (id == 8) {
                    openSettings(false);""",
        """                } else if (id == 8) {
                    openSettings(false);
                } else if (id == 190) {
                    presentFragment(new org.vibe.telegram.ui.VibeSettingsActivity());
                    drawerLayoutContainer.closeDrawer(false);""",
    )
    emit_patch("10_voip_theme_and_drawer.patch", files)


def main():
    print(f"Generating Vibe Telegram patches against {REF_ROOT}...")
    git("checkout", "--", ".")
    build_01_build_and_branding()
    build_02_userconfig_accounts()
    build_03_messages_controller()
    build_04_messages_storage()
    build_05_file_load_operation()
    build_06_profile_and_settings()
    build_07_dialogs_activity()
    build_08_chat_activity_and_cells()
    build_09_ai_voice_and_translate()
    build_10_voip_theme_and_drawer()

    # Now verify ALL 10 patches apply together cleanly in sequence!
    print("\nVerifying all 10 patches apply cleanly together...")
    for p in sorted(OUT_DIR.glob("*.patch")):
        git("apply", "--whitespace=nowarn", str(p))
        print(f"  [OK] {p.name}")
    git("checkout", "--", ".")
    print("\nALL 10 PATCHES GENERATED & VERIFIED WITH ZERO CONFLICTS!")


if __name__ == "__main__":
    main()
