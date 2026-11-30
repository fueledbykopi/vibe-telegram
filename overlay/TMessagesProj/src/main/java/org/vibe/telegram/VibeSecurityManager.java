package org.vibe.telegram;

import android.app.Activity;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * VibeSecurityManager - Handles Hidden Chats unlock gesture & Per-Chat PIN / BiometricPrompt lock.
 */
public final class VibeSecurityManager {

    private static final String KEY_PIN_HASH = "vibe_chat_pin_sha256";
    private static final String KEY_BIOMETRIC_ENABLED = "vibe_chat_biometric_enabled";
    private static final String PIN_SALT = "vibe_tg_pin_v1_salt_";

    // Dialogs unlocked during the current foreground session
    private static final Set<String> sessionUnlocked = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private VibeSecurityManager() {
    }

    public static boolean hasPinConfigured() {
        SharedPreferences prefs = VibeConfig.getPrefs();
        return prefs != null && !TextUtils.isEmpty(prefs.getString(KEY_PIN_HASH, ""));
    }

    public static boolean isBiometricPreferred() {
        SharedPreferences prefs = VibeConfig.getPrefs();
        return prefs == null || prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true);
    }

    public static void setBiometricPreferred(boolean enabled) {
        SharedPreferences prefs = VibeConfig.getPrefs();
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply();
        }
    }

    public static void setPin(String pin) {
        SharedPreferences prefs = VibeConfig.getPrefs();
        if (prefs == null) {
            return;
        }
        if (TextUtils.isEmpty(pin)) {
            prefs.edit().remove(KEY_PIN_HASH).apply();
        } else {
            prefs.edit().putString(KEY_PIN_HASH, sha256(PIN_SALT + pin)).apply();
        }
    }

    public static boolean verifyPin(String candidate) {
        SharedPreferences prefs = VibeConfig.getPrefs();
        if (prefs == null) {
            return false;
        }
        String stored = prefs.getString(KEY_PIN_HASH, "");
        if (TextUtils.isEmpty(stored)) {
            return true;
        }
        return stored.equals(sha256(PIN_SALT + candidate));
    }

    public static boolean isUnlockedForSession(int account, long dialogId) {
        return sessionUnlocked.contains(account + ":" + dialogId);
    }

    public static void markUnlockedForSession(int account, long dialogId) {
        sessionUnlocked.add(account + ":" + dialogId);
    }

    public static void clearSessionUnlocks() {
        sessionUnlocked.clear();
        VibeConfig.showingHiddenChats = false;
    }

    /**
     * Prompts for Biometric or PIN unlock before executing {@code onUnlocked}.
     * Used for both Per-Chat Passcode Lock and Hidden Chats vault toggle.
     */
    public static void promptUnlock(Activity activity, String title, String subtitle, Runnable onUnlocked) {
        if (activity == null) {
            return;
        }
        if (!hasPinConfigured()) {
            // If no PIN set yet, invite user to create one first
            showSetPinDialog(activity, () -> {
                if (onUnlocked != null) {
                    onUnlocked.run();
                }
            });
            return;
        }

        if (isBiometricPreferred() && activity instanceof FragmentActivity) {
            BiometricManager bm = BiometricManager.from(activity);
            int canAuth = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG
                    | BiometricManager.Authenticators.BIOMETRIC_WEAK);
            if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
                BiometricPrompt prompt = new BiometricPrompt(
                        (FragmentActivity) activity,
                        ContextCompat.getMainExecutor(activity),
                        new BiometricPrompt.AuthenticationCallback() {
                            @Override
                            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                                if (onUnlocked != null) {
                                    onUnlocked.run();
                                }
                            }

                            @Override
                            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                                if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                                        || errorCode == BiometricPrompt.ERROR_NO_BIOMETRICS) {
                                    showPinInputDialog(activity, title, subtitle, onUnlocked);
                                }
                            }
                        });

                BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setNegativeButtonText("Use PIN")
                        .build();
                prompt.authenticate(info);
                return;
            }
        }
        showPinInputDialog(activity, title, subtitle, onUnlocked);
    }

    public static void showPinInputDialog(Activity activity, String title, String subtitle, Runnable onUnlocked) {
        if (activity == null) {
            return;
        }
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        container.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText editText = new EditText(activity);
        editText.setHint("Enter Vibe Chat PIN");
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        container.addView(editText);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(title);
        if (!TextUtils.isEmpty(subtitle)) {
            builder.setMessage(subtitle);
        }
        builder.setView(container);
        builder.setPositiveButton("Unlock", (dialog, which) -> {
            String entered = editText.getText() != null ? editText.getText().toString().trim() : "";
            if (verifyPin(entered)) {
                if (onUnlocked != null) {
                    onUnlocked.run();
                }
            } else {
                Toast.makeText(activity, "Incorrect PIN", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    public static void showSetPinDialog(Activity activity, Runnable onSaved) {
        if (activity == null) {
            return;
        }
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        container.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText pinInput = new EditText(activity);
        pinInput.setHint("New 4-8 digit PIN");
        pinInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        container.addView(pinInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Set Vibe Chat PIN");
        builder.setMessage("Used to protect locked chats and your hidden chats vault.");
        builder.setView(container);
        builder.setPositiveButton("Save PIN", (dialog, which) -> {
            String pin = pinInput.getText() != null ? pinInput.getText().toString().trim() : "";
            if (pin.length() < 4) {
                Toast.makeText(activity, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show();
                return;
            }
            setPin(pin);
            Toast.makeText(activity, "Vibe Chat PIN saved", Toast.LENGTH_SHORT).show();
            if (onSaved != null) {
                onSaved.run();
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
