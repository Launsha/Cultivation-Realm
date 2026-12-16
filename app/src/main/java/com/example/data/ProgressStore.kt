package com.example.data

import android.content.Context

/**
 * Stores the user's marked cultivation progress (current reading realm ID) per series.
 */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("ranah_progress", Context.MODE_PRIVATE)

    fun loadAll(): Map<String, String> {
        val result = mutableMapOf<String, String>()
        prefs.all.forEach { (key, value) ->
            if (value is String && value.isNotBlank()) {
                result[key] = value
            }
        }
        return result
    }

    fun setProgress(seriesId: String, realmId: String?) {
        val editor = prefs.edit()
        if (realmId.isNullOrBlank()) {
            editor.remove(seriesId)
        } else {
            editor.putString(seriesId, realmId)
        }
        editor.apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
