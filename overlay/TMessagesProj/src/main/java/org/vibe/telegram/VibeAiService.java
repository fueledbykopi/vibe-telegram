package org.vibe.telegram;

import android.text.TextUtils;
import android.util.Base64;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * VibeAiService - Lightweight, zero-extra-dependency HTTP client for:
 *  1. External AI Voice-to-Text (.ogg voice notes -> Whisper / Groq / OpenAI-compatible or Gemini API)
 *  2. Real-Time Chat Auto-Translate (Free Google Translate / LibreTranslate / OpenAI / Gemini API)
 */
public final class VibeAiService {

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 45_000;

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(3);

    public interface TextCallback {
        void onSuccess(String result);
        void onError(String error);
    }

    public interface BatchCallback {
        void onComplete(List<String> translatedTexts);
    }

    private VibeAiService() {
    }

    // ==================== 1. VOICE-TO-TEXT TRANSCRIPTION ====================

    public static void transcribeAudio(File audioFile, TextCallback callback) {
        VibeConfig.ensureLoaded();
        if (audioFile == null || !audioFile.exists() || audioFile.length() == 0) {
            postError(callback, "Voice note file is not downloaded yet. Tap play once, then transcribe.");
            return;
        }
        EXECUTOR.execute(() -> {
            try {
                String result;
                if (VibeConfig.aiVoiceProvider == VibeConfig.VOICE_PROVIDER_GEMINI) {
                    result = transcribeWithGemini(audioFile);
                } else {
                    result = transcribeWithWhisper(audioFile);
                }
                if (TextUtils.isEmpty(result)) {
                    postError(callback, "Empty transcription response.");
                } else {
                    postSuccess(callback, result.trim());
                }
            } catch (Throwable t) {
                FileLog.e(t);
                postError(callback, t.getMessage() != null ? t.getMessage() : "Transcription failed");
            }
        });
    }

    private static String transcribeWithWhisper(File audioFile) throws Exception {
        String endpoint = VibeConfig.aiVoiceEndpoint;
        if (TextUtils.isEmpty(endpoint)) {
            endpoint = "https://api.openai.com/v1/audio/transcriptions";
        }
        String model = TextUtils.isEmpty(VibeConfig.aiVoiceModel) ? "whisper-1" : VibeConfig.aiVoiceModel;
        String boundary = "----VibeBoundary" + System.currentTimeMillis();

        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        if (!TextUtils.isEmpty(VibeConfig.aiVoiceApiKey)) {
            conn.setRequestProperty("Authorization", "Bearer " + VibeConfig.aiVoiceApiKey);
        }

        try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
            // model field
            dos.writeBytes("--" + boundary + "\r\n");
            dos.writeBytes("Content-Disposition: form-data; name=\"model\"\r\n\r\n");
            dos.writeBytes(model + "\r\n");

            // audio file part
            String filename = audioFile.getName().endsWith(".ogg") ? audioFile.getName() : "voice.ogg";
            dos.writeBytes("--" + boundary + "\r\n");
            dos.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n");
            dos.writeBytes("Content-Type: audio/ogg\r\n\r\n");
            try (FileInputStream fis = new FileInputStream(audioFile)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    dos.write(buf, 0, n);
                }
            }
            dos.writeBytes("\r\n--" + boundary + "--\r\n");
            dos.flush();
        }

        String responseBody = readResponse(conn);
        JsonElement parsed = JsonParser.parseString(responseBody);
        if (parsed.isJsonObject()) {
            JsonObject obj = parsed.getAsJsonObject();
            if (obj.has("text")) {
                return obj.get("text").getAsString();
            }
        }
        return responseBody;
    }

    private static String transcribeWithGemini(File audioFile) throws Exception {
        if (TextUtils.isEmpty(VibeConfig.aiVoiceApiKey)) {
            throw new IllegalStateException("Set your Gemini API key in Vibe Settings -> AI.");
        }
        String model = TextUtils.isEmpty(VibeConfig.aiVoiceModel) || "whisper-1".equals(VibeConfig.aiVoiceModel)
                ? "gemini-2.0-flash" : VibeConfig.aiVoiceModel;
        String endpoint = VibeConfig.aiVoiceEndpoint;
        if (TextUtils.isEmpty(endpoint) || endpoint.contains("openai.com")) {
            endpoint = "https://generativelanguage.googleapis.com/v1beta/models/" + model
                    + ":generateContent?key=" + URLEncoder.encode(VibeConfig.aiVoiceApiKey, "UTF-8");
        } else if (!endpoint.contains("key=")) {
            endpoint += (endpoint.contains("?") ? "&" : "?") + "key="
                    + URLEncoder.encode(VibeConfig.aiVoiceApiKey, "UTF-8");
        }

        byte[] audioBytes = readFileBytes(audioFile);
        String base64Audio = Base64.encodeToString(audioBytes, Base64.NO_WRAP);

        JsonObject inlineData = new JsonObject();
        inlineData.addProperty("mime_type", "audio/ogg");
        inlineData.addProperty("data", base64Audio);

        JsonObject audioPart = new JsonObject();
        audioPart.add("inline_data", inlineData);

        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", "Transcribe this voice message accurately in its original language. Return only the transcription text with no commentary.");

        JsonArray parts = new JsonArray();
        parts.add(textPart);
        parts.add(audioPart);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject body = new JsonObject();
        body.add("contents", contents);

        String resp = postJson(endpoint, body.toString(), null);
        return extractGeminiText(resp);
    }

    // ==================== 2. REAL-TIME CHAT AUTO-TRANSLATE ====================

    public static void translateText(String text, String targetLang, TextCallback callback) {
        VibeConfig.ensureLoaded();
        if (TextUtils.isEmpty(text)) {
            postSuccess(callback, text);
            return;
        }
        final String lang = TextUtils.isEmpty(targetLang) ? VibeConfig.aiTranslateTargetLang : targetLang;
        EXECUTOR.execute(() -> {
            try {
                String out = translateSync(text, lang);
                postSuccess(callback, out);
            } catch (Throwable t) {
                FileLog.e(t);
                postError(callback, t.getMessage() != null ? t.getMessage() : "Translation failed");
            }
        });
    }

    public static void translateBatch(List<String> texts, String targetLang, BatchCallback callback) {
        VibeConfig.ensureLoaded();
        final String lang = TextUtils.isEmpty(targetLang) ? VibeConfig.aiTranslateTargetLang : targetLang;
        EXECUTOR.execute(() -> {
            List<String> results = new ArrayList<>(texts.size());
            for (int i = 0; i < texts.size(); i++) {
                String src = texts.get(i);
                if (TextUtils.isEmpty(src)) {
                    results.add(src);
                    continue;
                }
                try {
                    results.add(translateSync(src, lang));
                } catch (Throwable t) {
                    FileLog.e(t);
                    results.add(null);
                }
            }
            AndroidUtilities.runOnUIThread(() -> {
                if (callback != null) {
                    callback.onComplete(results);
                }
            });
        });
    }

    public static String translateSync(String text, String targetLang) throws Exception {
        switch (VibeConfig.aiTranslateProvider) {
            case VibeConfig.TRANSLATE_PROVIDER_LIBRE:
                return translateWithLibre(text, targetLang);
            case VibeConfig.TRANSLATE_PROVIDER_OPENAI:
                return translateWithOpenAi(text, targetLang);
            case VibeConfig.TRANSLATE_PROVIDER_GEMINI:
                return translateWithGemini(text, targetLang);
            case VibeConfig.TRANSLATE_PROVIDER_GOOGLE_FREE:
            default:
                return translateWithGoogleFree(text, targetLang);
        }
    }

    private static String translateWithGoogleFree(String text, String targetLang) throws Exception {
        String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                + URLEncoder.encode(targetLang, "UTF-8")
                + "&dt=t&q=" + URLEncoder.encode(text, "UTF-8");
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        String body = readResponse(conn);
        JsonArray root = JsonParser.parseString(body).getAsJsonArray();
        JsonArray sentences = root.get(0).getAsJsonArray();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sentences.size(); i++) {
            JsonArray seg = sentences.get(i).getAsJsonArray();
            if (seg.size() > 0 && !seg.get(0).isJsonNull()) {
                sb.append(seg.get(0).getAsString());
            }
        }
        return sb.toString();
    }

    private static String translateWithLibre(String text, String targetLang) throws Exception {
        String endpoint = TextUtils.isEmpty(VibeConfig.aiTranslateEndpoint)
                ? "https://libretranslate.com/translate" : VibeConfig.aiTranslateEndpoint;
        JsonObject payload = new JsonObject();
        payload.addProperty("q", text);
        payload.addProperty("source", "auto");
        payload.addProperty("target", targetLang);
        payload.addProperty("format", "text");
        if (!TextUtils.isEmpty(VibeConfig.aiTranslateApiKey)) {
            payload.addProperty("api_key", VibeConfig.aiTranslateApiKey);
        }
        String resp = postJson(endpoint, payload.toString(), null);
        JsonObject obj = JsonParser.parseString(resp).getAsJsonObject();
        return obj.has("translatedText") ? obj.get("translatedText").getAsString() : text;
    }

    private static String translateWithOpenAi(String text, String targetLang) throws Exception {
        String endpoint = TextUtils.isEmpty(VibeConfig.aiTranslateEndpoint) || VibeConfig.aiTranslateEndpoint.contains("libretranslate")
                ? "https://api.openai.com/v1/chat/completions" : VibeConfig.aiTranslateEndpoint;

        JsonObject sysMsg = new JsonObject();
        sysMsg.addProperty("role", "system");
        sysMsg.addProperty("content", "Translate the user text into language code '" + targetLang
                + "'. Output ONLY the translated text with no quotes or explanation.");

        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", text);

        JsonArray messages = new JsonArray();
        messages.add(sysMsg);
        messages.add(userMsg);

        JsonObject payload = new JsonObject();
        payload.addProperty("model", "gpt-4o-mini");
        payload.add("messages", messages);
        payload.addProperty("temperature", 0.2);

        String resp = postJson(endpoint, payload.toString(), VibeConfig.aiTranslateApiKey);
        JsonObject obj = JsonParser.parseString(resp).getAsJsonObject();
        return obj.getAsJsonArray("choices").get(0).getAsJsonObject()
                .getAsJsonObject("message").get("content").getAsString().trim();
    }

    private static String translateWithGemini(String text, String targetLang) throws Exception {
        if (TextUtils.isEmpty(VibeConfig.aiTranslateApiKey)) {
            throw new IllegalStateException("Set Gemini Translate API key in Vibe Settings -> AI.");
        }
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="
                + URLEncoder.encode(VibeConfig.aiTranslateApiKey, "UTF-8");

        JsonObject part = new JsonObject();
        part.addProperty("text", "Translate the following text into language code '" + targetLang
                + "'. Return ONLY the translated text:\n\n" + text);
        JsonArray parts = new JsonArray();
        parts.add(part);
        JsonObject content = new JsonObject();
        content.add("parts", parts);
        JsonArray contents = new JsonArray();
        contents.add(content);
        JsonObject body = new JsonObject();
        body.add("contents", contents);

        String resp = postJson(endpoint, body.toString(), null);
        return extractGeminiText(resp);
    }

    // ==================== HTTP & JSON HELPERS ====================

    private static String postJson(String endpoint, String jsonBody, String bearerToken) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        if (!TextUtils.isEmpty(bearerToken)) {
            conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
        }
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }
        return readResponse(conn);
    }

    private static String readResponse(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
        if (stream == null) {
            throw new IllegalStateException("HTTP " + code + " with empty body");
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        } finally {
            conn.disconnect();
        }
        if (code < 200 || code >= 300) {
            throw new IllegalStateException("HTTP " + code + ": " + sb);
        }
        return sb.toString();
    }

    private static String extractGeminiText(String resp) {
        JsonObject obj = JsonParser.parseString(resp).getAsJsonObject();
        JsonArray candidates = obj.getAsJsonArray("candidates");
        if (candidates != null && candidates.size() > 0) {
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            if (content != null && content.has("parts")) {
                JsonArray parts = content.getAsJsonArray("parts");
                if (parts.size() > 0 && parts.get(0).getAsJsonObject().has("text")) {
                    return parts.get(0).getAsJsonObject().get("text").getAsString().trim();
                }
            }
        }
        return "";
    }

    private static byte[] readFileBytes(File file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        }
    }

    private static void postSuccess(TextCallback cb, String text) {
        if (cb != null) {
            AndroidUtilities.runOnUIThread(() -> cb.onSuccess(text));
        }
    }

    private static void postError(TextCallback cb, String err) {
        if (cb != null) {
            AndroidUtilities.runOnUIThread(() -> cb.onError(err));
        }
    }
}
