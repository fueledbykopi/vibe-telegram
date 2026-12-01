package org.vibe.telegram;

import android.app.Activity;
import android.text.TextUtils;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DialogObject;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.NotificationCenter;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.TranscribeButton;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * VibeHooks - Clean, null-safe integration facade called by the minimal upstream patches in:
 *   - MessagesController
 *   - MessagesStorage
 *   - FileLoadOperation
 *   - DialogsActivity
 *   - ChatActivity & ChatMessageCell
 *   - ProfileActivity & DrawerProfileCell
 *   - TranscribeButton & TranslateController
 *   - VoIPHelper
 *   - Theme & AndroidUtilities
 */
public final class VibeHooks {

    private VibeHooks() {
    }

    // ==================== PRIVACY & ANTI-DELETE ====================

    /**
     * Called from MessagesController when TL_updateDeleteMessages / TL_updateDeleteChannelMessages
     * arrives. Records deleted IDs locally and returns true to skip local deletion when enabled.
     */
    public static boolean onIncomingDeleteMessages(int account, long dialogId, ArrayList<Integer> msgIds) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.antiDeleteMessages || msgIds == null || msgIds.isEmpty()) {
            return false;
        }
        VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
        if (db != null) {
            db.markDeleted(account, dialogId, msgIds);
        }
        AndroidUtilities.runOnUIThread(() ->
                NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.updateInterfaces, 0));
        return true;
    }

    /**
     * Called from MessagesStorage.markMessagesAsDeletedInternal to preserve locally archived
     * messages when anti-delete is active.
     */
    public static boolean shouldSkipLocalDeletion(int account, long dialogId, ArrayList<Integer> msgIds) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.antiDeleteMessages) {
            return false;
        }
        VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
        if (db != null && msgIds != null && !msgIds.isEmpty()) {
            db.markDeleted(account, dialogId, msgIds);
        }
        return true;
    }

    /**
     * Returns true if the message was remotely deleted and preserved locally by Vibe Anti-Delete.
     */
    public static boolean isMessageDeletedLocally(MessageObject msg) {
        if (msg == null || msg.messageOwner == null) {
            return false;
        }
        VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
        return db != null && db.isMessageDeleted(msg.currentAccount, msg.getDialogId(), msg.getId());
    }

    /**
     * Formats timestamp string with subtle [Deleted] tag and optional Message ID.
     */
    public static CharSequence decorateTimestamp(MessageObject msg, CharSequence baseTime) {
        VibeConfig.ensureLoaded();
        if (msg == null || baseTime == null) {
            return baseTime;
        }
        StringBuilder sb = new StringBuilder();
        if (isMessageDeletedLocally(msg)) {
            sb.append("[Deleted] ");
        }
        if (VibeConfig.showIdAndDcInfo && msg.getId() > 0) {
            sb.append("#").append(msg.getId()).append(" ");
        }
        if (sb.length() == 0) {
            return baseTime;
        }
        sb.append(baseTime);
        return sb.toString();
    }

    // ==================== EDIT HISTORY LOGGER ====================

    /**
     * Called from MessagesController on TL_updateEditMessage / TL_updateEditChannelMessage
     * before overwriting the cached message in MessagesStorage.
     */
    public static void archiveEditedMessage(int account, TLRPC.Message updatedMessage, MessagesController controller) {
        try {
            VibeConfig.ensureLoaded();
            if (!VibeConfig.editHistoryLogger || updatedMessage == null || controller == null) {
                return;
            }
            long dialogId = MessageObject.getDialogId(updatedMessage);
            int msgId = updatedMessage.id;

            String previousText = null;
            ArrayList<MessageObject> cached = controller.dialogMessage.get(dialogId);
            if (cached != null) {
                for (int i = 0; i < cached.size(); i++) {
                    MessageObject mo = cached.get(i);
                    if (mo != null && mo.getId() == msgId && mo.messageOwner != null) {
                        previousText = mo.messageOwner.message;
                        break;
                    }
                }
            }
            if (TextUtils.isEmpty(previousText)) {
                TLRPC.Message oldMsg = MessagesStorage.getInstance(account).getMessage(dialogId, msgId);
                if (oldMsg != null && !TextUtils.isEmpty(oldMsg.message)) {
                    previousText = oldMsg.message;
                }
            }
            if (!TextUtils.isEmpty(previousText) && !previousText.equals(updatedMessage.message)) {
                VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
                if (db != null) {
                    db.recordEditVersion(account, dialogId, msgId, previousText);
                }
            }
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    public static boolean hasEditHistory(MessageObject msg) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.editHistoryLogger || msg == null || msg.messageOwner == null) {
            return false;
        }
        VibeDatabaseHelper db = VibeDatabaseHelper.getInstance();
        return db != null && db.hasEditHistory(msg.currentAccount, msg.getDialogId(), msg.getId());
    }

    // ==================== GHOST MODE ====================

    public static boolean shouldSuppressOnlineStatus() {
        VibeConfig.ensureLoaded();
        return VibeConfig.ghostMode && VibeConfig.ghostHideOnline;
    }

    public static boolean shouldSuppressReadReceipt() {
        VibeConfig.ensureLoaded();
        return VibeConfig.ghostMode && VibeConfig.ghostHideReadReceipts;
    }

    public static boolean shouldSuppressTyping() {
        VibeConfig.ensureLoaded();
        return VibeConfig.ghostMode && VibeConfig.ghostHideTyping;
    }

    // ==================== PHONE MASKING & ID / DC INFO ====================

    public static String formatPhoneOrMask(String formattedPhone) {
        VibeConfig.ensureLoaded();
        if (VibeConfig.hidePhoneNumber) {
            return "+•• ••• ••••";
        }
        return formattedPhone;
    }

    public static String buildIdAndDcLabel(TLRPC.User user, TLRPC.Chat chat) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.showIdAndDcInfo) {
            return null;
        }
        if (user != null) {
            int dc = (user.photo != null && user.photo.dc_id > 0) ? user.photo.dc_id : 0;
            return "ID: " + user.id + (dc > 0 ? "  •  DC" + dc : "  •  DC—");
        }
        if (chat != null) {
            int dc = (chat.photo != null && chat.photo.dc_id > 0) ? chat.photo.dc_id : 0;
            String prefix = chat.broadcast ? "Channel ID: -100" : "Chat ID: -";
            return prefix + chat.id + (dc > 0 ? "  •  DC" + dc : "  •  DC—");
        }
        return null;
    }

    // ==================== RESTRICTIONS, ADS & STORIES ====================

    public static boolean shouldBypassNoForwards() {
        VibeConfig.ensureLoaded();
        return VibeConfig.bypassNoForwards;
    }

    public static boolean shouldBlockSponsoredMessages() {
        VibeConfig.ensureLoaded();
        return VibeConfig.noSponsoredMessages;
    }

    public static boolean shouldBypassContentRestrictions() {
        VibeConfig.ensureLoaded();
        return VibeConfig.bypassContentRestrictions;
    }

    public static boolean shouldHideStories() {
        VibeConfig.ensureLoaded();
        return VibeConfig.disableStories;
    }

    public static boolean shouldDisableReactionsAndAnimEmoji() {
        VibeConfig.ensureLoaded();
        return VibeConfig.disableReactionsAndAnimEmoji;
    }

    // ==================== DIALOGS FILTERING, HIDDEN CHATS & LOCAL PINS ====================

    /**
     * Filters hidden dialogs from the main list (or shows ONLY hidden dialogs when vault mode is active)
     * and promotes locally pinned dialogs from {@link AgyConfig} to the top of the folder.
     */
    public static ArrayList<TLRPC.Dialog> filterAndSortDialogs(int account, ArrayList<TLRPC.Dialog> source) {
        VibeConfig.ensureLoaded();
        if (source == null || source.isEmpty()) {
            return source;
        }
        final boolean hiddenEnabled = VibeConfig.hiddenChatsEnabled;
        final boolean showVaultOnly = hiddenEnabled && VibeConfig.showingHiddenChats;
        final Set<Long> hiddenSet = hiddenEnabled ? VibeConfig.getHiddenDialogs(account) : null;
        final Set<Long> localPins = AgyConfig.isUnlimitedLocalPinsEnabled() ? AgyConfig.getPinnedDialogIds(account) : null;

        boolean needsFilter = hiddenEnabled && (showVaultOnly || (hiddenSet != null && !hiddenSet.isEmpty()));
        boolean needsPinBoost = localPins != null && !localPins.isEmpty();
        if (!needsFilter && !needsPinBoost) {
            return source;
        }

        ArrayList<TLRPC.Dialog> pinnedOut = new ArrayList<>();
        ArrayList<TLRPC.Dialog> regularOut = new ArrayList<>();
        for (int i = 0; i < source.size(); i++) {
            TLRPC.Dialog d = source.get(i);
            if (d == null) {
                continue;
            }
            boolean isHidden = hiddenSet != null && hiddenSet.contains(d.id);
            if (showVaultOnly && !isHidden) {
                continue;
            }
            if (!showVaultOnly && isHidden) {
                continue;
            }
            if (needsPinBoost && localPins.contains(d.id) && !d.pinned) {
                pinnedOut.add(d);
            } else {
                regularOut.add(d);
            }
        }
        if (pinnedOut.isEmpty()) {
            return regularOut;
        }
        pinnedOut.addAll(regularOut);
        return pinnedOut;
    }

    /**
     * Guards opening a locked chat behind Biometric/PIN prompt.
     * Returns true if navigation was intercepted (dialog is locked), false to proceed normally.
     */
    public static boolean interceptLockedDialogOpen(Activity activity, int account, long dialogId, Runnable openAction) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.perChatPasscodeEnabled || !VibeConfig.isDialogLocked(account, dialogId)) {
            return false;
        }
        if (VibeSecurityManager.isUnlockedForSession(account, dialogId)) {
            return false;
        }
        VibeSecurityManager.promptUnlock(
                activity,
                "Locked Chat",
                "Authenticate to open this protected conversation",
                () -> {
                    VibeSecurityManager.markUnlockedForSession(account, dialogId);
                    if (openAction != null) {
                        openAction.run();
                    }
                });
        return true;
    }

    /**
     * Secret gesture handler (long-press ActionBar title in DialogsActivity) to toggle Hidden Chats vault.
     */
    public static void onDialogsHeaderSecretLongPress(Activity activity, int account, Runnable onToggleDone) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.hiddenChatsEnabled || activity == null) {
            return;
        }
        if (VibeConfig.showingHiddenChats) {
            VibeConfig.showingHiddenChats = false;
            Toast.makeText(activity, "Hidden Chats Vault Closed", Toast.LENGTH_SHORT).show();
            if (onToggleDone != null) {
                onToggleDone.run();
            }
            return;
        }
        VibeSecurityManager.promptUnlock(
                activity,
                "Vibe Hidden Chats",
                "Authenticate to reveal hidden conversations",
                () -> {
                    VibeConfig.showingHiddenChats = true;
                    Toast.makeText(activity, "Hidden Chats Vault Unlocked", Toast.LENGTH_SHORT).show();
                    if (onToggleDone != null) {
                        onToggleDone.run();
                    }
                });
    }

    // ==================== AI VOICE TRANSCRIPTION HOOK ====================

    /**
     * Intercepts voice note transcription when Vibe External AI Voice-to-Text is enabled.
     * Returns true if handled via Whisper/Gemini, false to fall back to stock Telegram API.
     */
    public static boolean handleExternalVoiceTranscription(MessageObject messageObject) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.aiVoiceTranscription || messageObject == null || messageObject.messageOwner == null) {
            return false;
        }
        final int account = messageObject.currentAccount;
        final long dialogId = messageObject.getDialogId();
        final int messageId = messageObject.getId();

        File audioFile = FileLoader.getInstance(account).getPathToMessage(messageObject.messageOwner);
        if (audioFile == null || !audioFile.exists() || audioFile.length() == 0) {
            // Trigger download so the .ogg is ready
            if (messageObject.getDocument() != null) {
                FileLoader.getInstance(account).loadFile(messageObject.getDocument(), messageObject, FileLoader.PRIORITY_HIGH, 0);
            }
            AndroidUtilities.runOnUIThread(() -> {
                if (org.telegram.messenger.ApplicationLoader.applicationContext != null) {
                    Toast.makeText(org.telegram.messenger.ApplicationLoader.applicationContext,
                            "Downloading voice note for Vibe AI transcription… tap again in a moment.",
                            Toast.LENGTH_SHORT).show();
                }
            });
            return true;
        }

        messageObject.messageOwner.voiceTranscriptionOpen = true;
        messageObject.messageOwner.voiceTranscriptionFinal = false;
        messageObject.messageOwner.voiceTranscription = "Transcribing with Vibe AI…";
        AndroidUtilities.runOnUIThread(() ->
                NotificationCenter.getInstance(account).postNotificationName(
                        NotificationCenter.voiceTranscriptionUpdate, messageObject, null, "Transcribing with Vibe AI…", Boolean.TRUE, Boolean.FALSE));

        VibeAiService.transcribeAudio(audioFile, new VibeAiService.TextCallback() {
            @Override
            public void onSuccess(String result) {
                messageObject.messageOwner.voiceTranscription = result;
                messageObject.messageOwner.voiceTranscriptionFinal = true;
                messageObject.messageOwner.voiceTranscriptionOpen = true;
                try {
                    MessagesStorage.getInstance(account).updateMessageVoiceTranscription(
                            dialogId, messageId, result, messageObject.messageOwner);
                } catch (Throwable t) {
                    FileLog.e(t);
                }
                NotificationCenter.getInstance(account).postNotificationName(
                        NotificationCenter.voiceTranscriptionUpdate, messageObject, null, result, Boolean.TRUE, Boolean.TRUE);
            }

            @Override
            public void onError(String error) {
                String msg = "[Vibe AI Error: " + error + "]";
                messageObject.messageOwner.voiceTranscription = msg;
                messageObject.messageOwner.voiceTranscriptionFinal = true;
                messageObject.messageOwner.voiceTranscriptionOpen = true;
                NotificationCenter.getInstance(account).postNotificationName(
                        NotificationCenter.voiceTranscriptionUpdate, messageObject, null, msg, Boolean.TRUE, Boolean.TRUE);
            }
        });
        return true;
    }

    // ==================== CONFIRM BEFORE CALL ====================

    /**
     * Shows a confirmation dialog before initiating a voice or video call.
     * Returns true if confirmation dialog was shown (caller should return early), false to proceed immediately.
     */
    public static boolean confirmBeforeCallIfNeeded(Activity activity, String targetName, boolean isVideo, Runnable proceedCall) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.confirmBeforeCall || activity == null || proceedCall == null) {
            return false;
        }
        String callType = isVideo ? "Video Call" : "Voice Call";
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Confirm " + callType);
        builder.setMessage("Start a " + callType.toLowerCase() + " with " + (TextUtils.isEmpty(targetName) ? "this contact" : targetName) + "?");
        builder.setPositiveButton("Call", (d, w) -> proceedCall.run());
        builder.setNegativeButton("Cancel", null);
        try {
            builder.show();
            return true;
        } catch (Throwable t) {
            FileLog.e(t);
            return false;
        }
    }

    // ==================== MULTI-ACCOUNT LIMIT ====================

    public static int getAllowedAccountCount() {
        VibeConfig.ensureLoaded();
        return VibeConfig.unlimitedAccounts ? VibeConfig.MAX_VIBE_ACCOUNTS : 3;
    }
}
