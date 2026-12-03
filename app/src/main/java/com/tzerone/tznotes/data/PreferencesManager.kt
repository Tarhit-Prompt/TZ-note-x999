package com.tzerone.tznotes.data

import android.content.Context
import android.content.SharedPreferences
import com.tzerone.tznotes.model.AppSettings
import com.tzerone.tznotes.model.SortMode
import org.json.JSONObject

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("trove_prefs_v1", Context.MODE_PRIVATE)

    fun loadSortMode(): SortMode =
        SortMode.fromKey(prefs.getString("sort_mode", SortMode.NEWEST.key))

    fun saveSortMode(mode: SortMode) {
        prefs.edit().putString("sort_mode", mode.key).apply()
    }

    fun loadSettings(): AppSettings {
        val raw = prefs.getString("settings_json", null) ?: return AppSettings()
        return try {
            val j = JSONObject(raw)
            AppSettings(
                navHome = j.optBoolean("navHome", true),
                navPin = j.optBoolean("navPin", true),
                navCode = j.optBoolean("navCode", true),
                fabEdit = j.optBoolean("fabEdit", true),
                fabPaste = j.optBoolean("fabPaste", true),
                fabCopy = j.optBoolean("fabCopy", true),
                aiFormat = j.optBoolean("aiFormat", true),
                wordCount = j.optBoolean("wordCount", true),
                recentEdited = j.optBoolean("recentEdited", true),
                swipeNav = j.optBoolean("swipeNav", true),
                pullToRefresh = j.optBoolean("pullToRefresh", true)
            )
        } catch (_: Exception) {
            AppSettings()
        }
    }

    fun saveSettings(s: AppSettings) {
        val j = JSONObject().apply {
            put("navHome", s.navHome)
            put("navPin", s.navPin)
            put("navCode", s.navCode)
            put("fabEdit", s.fabEdit)
            put("fabPaste", s.fabPaste)
            put("fabCopy", s.fabCopy)
            put("aiFormat", s.aiFormat)
            put("wordCount", s.wordCount)
            put("recentEdited", s.recentEdited)
            put("swipeNav", s.swipeNav)
            put("pullToRefresh", s.pullToRefresh)
        }
        prefs.edit().putString("settings_json", j.toString()).apply()
    }
}
