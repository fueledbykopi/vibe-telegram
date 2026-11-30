package org.vibe.telegram;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * VibeDatabaseHelper - Lightweight, fast local SQLite store for:
 *  1. Anti-Revoke deleted message markers (cached in-memory for O(1) UI draw checks in ChatMessageCell).
 *  2. Edit History archive (stores timestamped previous text versions on every TL_updateEditMessage).
 */
public final class VibeDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "vibe_local_archive.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE_DELETED = "vibe_deleted_messages";
    private static final String TABLE_EDITS = "vibe_edit_history";

    private static volatile VibeDatabaseHelper instance;

    // Fast lock-free in-memory lookup cache: "account:dialogId:msgId"
    private static final Set<String> deletedCache = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile boolean deletedCacheLoaded = false;

    public static final class EditRecord {
        public final long id;
        public final long dialogId;
        public final int messageId;
        public final String previousText;
        public final long editedAtMillis;

        public EditRecord(long id, long dialogId, int messageId, String previousText, long editedAtMillis) {
            this.id = id;
            this.dialogId = dialogId;
            this.messageId = messageId;
            this.previousText = previousText;
            this.editedAtMillis = editedAtMillis;
        }
    }

    private VibeDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    public static VibeDatabaseHelper getInstance() {
        if (instance == null) {
            synchronized (VibeDatabaseHelper.class) {
                if (instance == null) {
                    Context ctx = ApplicationLoader.applicationContext;
                    if (ctx == null) {
                        return null;
                    }
                    instance = new VibeDatabaseHelper(ctx);
                }
            }
        }
        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_DELETED + " ("
                + "account INTEGER NOT NULL, "
                + "dialog_id INTEGER NOT NULL, "
                + "msg_id INTEGER NOT NULL, "
                + "deleted_at INTEGER NOT NULL, "
                + "PRIMARY KEY (account, dialog_id, msg_id))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EDITS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "account INTEGER NOT NULL, "
                + "dialog_id INTEGER NOT NULL, "
                + "msg_id INTEGER NOT NULL, "
                + "previous_text TEXT NOT NULL, "
                + "edited_at INTEGER NOT NULL)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_vibe_edits_lookup ON "
                + TABLE_EDITS + " (account, dialog_id, msg_id, edited_at DESC)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Reserved for future schema migrations
    }

    private static String key(int account, long dialogId, int msgId) {
        return account + ":" + dialogId + ":" + msgId;
    }

    private void ensureDeletedCacheLoaded() {
        if (deletedCacheLoaded) {
            return;
        }
        synchronized (VibeDatabaseHelper.class) {
            if (deletedCacheLoaded) {
                return;
            }
            Cursor c = null;
            try {
                SQLiteDatabase db = getReadableDatabase();
                c = db.rawQuery("SELECT account, dialog_id, msg_id FROM " + TABLE_DELETED, null);
                while (c.moveToNext()) {
                    deletedCache.add(key(c.getInt(0), c.getLong(1), c.getInt(2)));
                }
            } catch (Throwable t) {
                FileLog.e(t);
            } finally {
                if (c != null) {
                    c.close();
                }
                deletedCacheLoaded = true;
            }
        }
    }

    public void markDeleted(int account, long dialogId, List<Integer> msgIds) {
        if (msgIds == null || msgIds.isEmpty()) {
            return;
        }
        ensureDeletedCacheLoaded();
        long now = System.currentTimeMillis();
        SQLiteDatabase db = null;
        try {
            db = getWritableDatabase();
            db.beginTransaction();
            for (int i = 0; i < msgIds.size(); i++) {
                Integer mid = msgIds.get(i);
                if (mid == null) {
                    continue;
                }
                deletedCache.add(key(account, dialogId, mid));
                // Also index by dialogId = 0 fallback for private chats where TL_updateDeleteMessages omits peer
                if (dialogId == 0) {
                    deletedCache.add(key(account, 0L, mid));
                }
                ContentValues cv = new ContentValues();
                cv.put("account", account);
                cv.put("dialog_id", dialogId);
                cv.put("msg_id", mid);
                cv.put("deleted_at", now);
                db.insertWithOnConflict(TABLE_DELETED, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } catch (Throwable t) {
            FileLog.e(t);
        } finally {
            if (db != null && db.inTransaction()) {
                try {
                    db.endTransaction();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public boolean isMessageDeleted(int account, long dialogId, int msgId) {
        VibeConfig.ensureLoaded();
        if (!VibeConfig.antiDeleteMessages) {
            return false;
        }
        ensureDeletedCacheLoaded();
        return deletedCache.contains(key(account, dialogId, msgId))
                || deletedCache.contains(key(account, 0L, msgId));
    }

    public void recordEditVersion(int account, long dialogId, int msgId, String previousText) {
        if (TextUtils.isEmpty(previousText)) {
            return;
        }
        try {
            SQLiteDatabase db = getWritableDatabase();
            // Avoid duplicating identical consecutive entries
            Cursor c = db.rawQuery(
                    "SELECT previous_text FROM " + TABLE_EDITS
                            + " WHERE account=? AND dialog_id=? AND msg_id=? ORDER BY id DESC LIMIT 1",
                    new String[]{String.valueOf(account), String.valueOf(dialogId), String.valueOf(msgId)});
            try {
                if (c.moveToFirst() && previousText.equals(c.getString(0))) {
                    return;
                }
            } finally {
                c.close();
            }

            ContentValues cv = new ContentValues();
            cv.put("account", account);
            cv.put("dialog_id", dialogId);
            cv.put("msg_id", msgId);
            cv.put("previous_text", previousText);
            cv.put("edited_at", System.currentTimeMillis());
            db.insert(TABLE_EDITS, null, cv);
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }

    public boolean hasEditHistory(int account, long dialogId, int msgId) {
        Cursor c = null;
        try {
            SQLiteDatabase db = getReadableDatabase();
            c = db.rawQuery(
                    "SELECT 1 FROM " + TABLE_EDITS + " WHERE account=? AND dialog_id=? AND msg_id=? LIMIT 1",
                    new String[]{String.valueOf(account), String.valueOf(dialogId), String.valueOf(msgId)});
            return c.moveToFirst();
        } catch (Throwable t) {
            FileLog.e(t);
            return false;
        } finally {
            if (c != null) {
                c.close();
            }
        }
    }

    public List<EditRecord> getEditHistory(int account, long dialogId, int msgId) {
        List<EditRecord> list = new ArrayList<>();
        Cursor c = null;
        try {
            SQLiteDatabase db = getReadableDatabase();
            c = db.rawQuery(
                    "SELECT id, dialog_id, msg_id, previous_text, edited_at FROM " + TABLE_EDITS
                            + " WHERE account=? AND dialog_id=? AND msg_id=? ORDER BY edited_at DESC",
                    new String[]{String.valueOf(account), String.valueOf(dialogId), String.valueOf(msgId)});
            while (c.moveToNext()) {
                list.add(new EditRecord(
                        c.getLong(0),
                        c.getLong(1),
                        c.getInt(2),
                        c.getString(3),
                        c.getLong(4)
                ));
            }
        } catch (Throwable t) {
            FileLog.e(t);
        } finally {
            if (c != null) {
                c.close();
            }
        }
        return list;
    }

    public void clearAll() {
        deletedCache.clear();
        try {
            SQLiteDatabase db = getWritableDatabase();
            db.delete(TABLE_DELETED, null, null);
            db.delete(TABLE_EDITS, null, null);
        } catch (Throwable t) {
            FileLog.e(t);
        }
    }
}
