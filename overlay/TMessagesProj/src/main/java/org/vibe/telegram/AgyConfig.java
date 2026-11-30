package org.vibe.telegram;

import java.util.Set;

/**
 * AgyConfig - Dedicated local pinned-dialog store facade backed by {@link VibeConfig}.
 *
 * Bypasses Telegram's server-side 5-chat pin limit in the main folder by storing additional
 * pinned dialog IDs locally per account.
 */
public final class AgyConfig {

    private AgyConfig() {
    }

    public static boolean isUnlimitedLocalPinsEnabled() {
        VibeConfig.ensureLoaded();
        return VibeConfig.unlimitedLocalPins;
    }

    public static Set<Long> getPinnedDialogIds(int account) {
        return VibeConfig.getLocalPinnedDialogs(account);
    }

    public static boolean isLocallyPinned(int account, long dialogId) {
        return VibeConfig.isLocallyPinned(account, dialogId);
    }

    public static void addLocalPin(int account, long dialogId) {
        if (!isLocallyPinned(account, dialogId)) {
            VibeConfig.toggleLocalPin(account, dialogId);
        }
    }

    public static void removeLocalPin(int account, long dialogId) {
        if (isLocallyPinned(account, dialogId)) {
            VibeConfig.toggleLocalPin(account, dialogId);
        }
    }

    public static void toggleLocalPin(int account, long dialogId) {
        VibeConfig.toggleLocalPin(account, dialogId);
    }
}
