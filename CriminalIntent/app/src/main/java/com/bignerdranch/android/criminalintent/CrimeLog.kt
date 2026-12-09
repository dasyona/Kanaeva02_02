package com.bignerdranch.android.criminalintent

import android.content.Context
import org.json.JSONArray
import org.json.JSONException

object CrimeLog {

    private const val PREFS_NAME = "crime_log"
    private const val KEY_ENTRIES = "entries"

    fun getEntries(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null) ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            List(array.length()) { array.getString(it) }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    fun add(context: Context, entry: String) {
        val entries = getEntries(context).toMutableList()
        entries.add(0, entry)

        val array = JSONArray()
        entries.forEach { array.put(it) }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, array.toString())
            .apply()
    }
}
