package com.hur.translator.core

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

data class Entry(val id: Long, val from: String, val to: String, val source: String, val result: String, val favourite: Boolean)

/** Saved only on this phone, newest first. */
object History {
    val items = mutableStateListOf<Entry>()
    private var prefs: SharedPreferences? = null

    fun load(context: Context) {
        if (prefs != null) return
        val store = context.applicationContext.getSharedPreferences("history", Context.MODE_PRIVATE)
        prefs = store
        try {
            val array = JSONArray(store.getString("items", "[]"))
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                items.add(Entry(o.getLong("id"), o.getString("from"), o.getString("to"),
                    o.getString("source"), o.getString("result"), o.getBoolean("fav")))
            }
        } catch (e: org.json.JSONException) {
            items.clear()
        }
    }

    fun add(from: String, to: String, source: String, result: String) {
        val old = items.firstOrNull { it.from == from && it.to == to && it.source == source }
        if (old != null) items.remove(old)
        items.add(0, Entry(System.currentTimeMillis(), from, to, source, result, old?.favourite == true))
        save()
    }

    fun toggle(entry: Entry) {
        val i = items.indexOf(entry)
        if (i >= 0) items[i] = entry.copy(favourite = !entry.favourite)
        save()
    }

    fun delete(entry: Entry) { items.remove(entry); save() }

    fun clearKeepingFavourites() { items.removeAll { !it.favourite }; save() }

    private fun save() {
        val array = JSONArray()
        items.forEach {
            array.put(JSONObject().put("id", it.id).put("from", it.from).put("to", it.to)
                .put("source", it.source).put("result", it.result).put("fav", it.favourite))
        }
        prefs?.edit()?.putString("items", array.toString())?.apply()
    }
}
