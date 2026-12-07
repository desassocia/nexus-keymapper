package com.desassocia.nexuskeymapper

import android.content.Context
import android.view.KeyEvent
import org.json.JSONArray
import org.json.JSONObject

data class TapMapping(val keyCode: Int, val xPercent: Int, val yPercent: Int)

object KeyMappingStore {
    private const val PREFS = "nexus_keymapper"
    private const val MAPPINGS = "tap_mappings"

    fun load(context: Context): List<TapMapping> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(MAPPINGS, "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val keyCode = item.optInt("key", -1)
                if (keyCode < 0) return@mapNotNull null
                TapMapping(
                    keyCode = keyCode,
                    xPercent = item.optInt("x", 50).coerceIn(0, 100),
                    yPercent = item.optInt("y", 50).coerceIn(0, 100)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, mappings: List<TapMapping>) {
        val array = JSONArray()
        mappings.forEach { mapping ->
            array.put(JSONObject().apply {
                put("key", mapping.keyCode)
                put("x", mapping.xPercent.coerceIn(0, 100))
                put("y", mapping.yPercent.coerceIn(0, 100))
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(MAPPINGS, array.toString()).apply()
    }

    fun describe(mapping: TapMapping): String =
        "${KeyEvent.keyCodeToString(mapping.keyCode)}  →  ${mapping.xPercent}%, ${mapping.yPercent}%"
}
