package com.dshlite.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** 会话持久化：每条会话一行 JSON，旧版 SharedPreferences 大字段在初始化时迁移过来。 */
class SessionDb(context: Context) : SQLiteOpenHelper(context.applicationContext, "dshlite-sessions.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE sessions (id TEXT PRIMARY KEY NOT NULL, json TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun loadAllJson(): List<String> {
        val out = ArrayList<String>()
        readableDatabase.query("sessions", arrayOf("json"), null, null, null, null, null).use { c ->
            while (c.moveToNext()) out.add(c.getString(0))
        }
        return out
    }

    fun replaceAll(rows: List<Pair<String, String>>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("sessions", null, null)
            rows.forEach { (id, json) ->
                db.insertWithOnConflict("sessions", null, ContentValues().apply {
                    put("id", id)
                    put("json", json)
                }, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun upsert(id: String, json: String) {
        writableDatabase.insertWithOnConflict("sessions", null, ContentValues().apply {
            put("id", id)
            put("json", json)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun remove(id: String) {
        writableDatabase.delete("sessions", "id = ?", arrayOf(id))
    }
}
