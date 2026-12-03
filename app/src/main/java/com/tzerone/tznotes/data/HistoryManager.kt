package com.tzerone.tznotes.data

import android.content.Context
import android.content.SharedPreferences
import com.tzerone.tznotes.model.EditorSnapshot
import com.tzerone.tznotes.model.HistoryEntry
import org.json.JSONArray
import org.json.JSONObject

class HistoryManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("trove_history_v1", Context.MODE_PRIVATE)

    companion object {
        private const val MAX_ENTRIES = 6
        private const val KEY_MAP = "history_map"
    }

    fun getHistory(noteId: String): List<HistoryEntry> {
        if (noteId.isEmpty()) return emptyList()
        val root = readMap()
        val arr = root.optJSONArray(noteId) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    HistoryEntry(
                        ts = o.optLong("ts", 0L),
                        isCode = o.optBoolean("isCode", false),
                        title = o.optString("title", ""),
                        body = o.optString("body", ""),
                        codeTop = o.optString("codeTop", ""),
                        codeMiddle = o.optString("codeMiddle", ""),
                        codeBottom = o.optString("codeBottom", "")
                    )
                )
            }
        }
    }

    fun saveSnapshot(noteId: String, snap: EditorSnapshot) {
        if (noteId.isEmpty()) return
        val check = (snap.title + snap.body + snap.codeTop + snap.codeMiddle + snap.codeBottom).trim()
        if (check.isEmpty()) return

        val root = readMap()
        val existingArr = root.optJSONArray(noteId) ?: JSONArray()
        val latest = existingArr.optJSONObject(0)
        if (latest != null &&
            latest.optString("title", "") == snap.title &&
            latest.optString("body", "") == snap.body &&
            latest.optString("codeTop", "") == snap.codeTop &&
            latest.optString("codeMiddle", "") == snap.codeMiddle &&
            latest.optString("codeBottom", "") == snap.codeBottom
        ) {
            return
        }

        val entryObj = JSONObject().apply {
            put("ts", System.currentTimeMillis())
            put("isCode", snap.isCode)
            put("title", snap.title)
            put("body", snap.body)
            put("codeTop", snap.codeTop)
            put("codeMiddle", snap.codeMiddle)
            put("codeBottom", snap.codeBottom)
        }

        val updated = JSONArray().apply {
            put(entryObj)
            val limit = minOf(existingArr.length(), MAX_ENTRIES - 1)
            for (i in 0 until limit) {
                put(existingArr.getJSONObject(i))
            }
        }
        root.put(noteId, updated)
        prefs.edit().putString(KEY_MAP, root.toString()).apply()
    }

    private fun readMap(): JSONObject {
        val raw = prefs.getString(KEY_MAP, null) ?: return JSONObject()
        return try {
            JSONObject(raw)
        } catch (_: Exception) {
            JSONObject()
        }
    }
}
