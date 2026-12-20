package com.example.calculator

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight local persistence for calculation history and user preferences
 * using SharedPreferences and org.json (no network or heavy DB overhead).
 */
class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHistory(): List<HistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optLong("id", System.currentTimeMillis() + i)
                    val expression = obj.optString("expression", "")
                    val result = obj.optString("result", "")
                    val rawResult = obj.optString("rawResult", result.replace(",", ""))
                    val timestamp = obj.optLong("timestamp", 0L)
                    if (expression.isNotEmpty() && result.isNotEmpty()) {
                        add(
                            HistoryEntry(
                                id = id,
                                expression = expression,
                                result = result,
                                rawResult = rawResult,
                                timestampMillis = timestamp,
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.take(MAX_HISTORY_ITEMS).forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("expression", entry.expression)
                put("result", entry.result)
                put("rawResult", entry.rawResult)
                put("timestamp", entry.timestampMillis)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun loadAngleUnit(): AngleUnit {
        val name = prefs.getString(KEY_ANGLE_UNIT, AngleUnit.DEG.name)
        return runCatching { AngleUnit.valueOf(name ?: AngleUnit.DEG.name) }
            .getOrDefault(AngleUnit.DEG)
    }

    fun saveAngleUnit(unit: AngleUnit) {
        prefs.edit().putString(KEY_ANGLE_UNIT, unit.name).apply()
    }

    fun loadThemePreference(): ThemePreference {
        val name = prefs.getString(KEY_THEME, ThemePreference.SYSTEM.name)
        return runCatching { ThemePreference.valueOf(name ?: ThemePreference.SYSTEM.name) }
            .getOrDefault(ThemePreference.SYSTEM)
    }

    fun saveThemePreference(pref: ThemePreference) {
        prefs.edit().putString(KEY_THEME, pref.name).apply()
    }

    fun loadScientificExpanded(): Boolean {
        return prefs.getBoolean(KEY_SCIENTIFIC_EXPANDED, false)
    }

    fun saveScientificExpanded(expanded: Boolean) {
        prefs.edit().putBoolean(KEY_SCIENTIFIC_EXPANDED, expanded).apply()
    }

    private companion object {
        const val PREFS_NAME = "calculator_prefs"
        const val KEY_HISTORY = "history_json"
        const val KEY_ANGLE_UNIT = "angle_unit"
        const val KEY_THEME = "theme_preference"
        const val KEY_SCIENTIFIC_EXPANDED = "scientific_expanded"
        const val MAX_HISTORY_ITEMS = 100
    }
}
