package com.example.callguard

import android.content.Context
import android.content.SharedPreferences

data class NumberEntry(val number: String, val label: String, val spam: Boolean)

object NumberStore {
    private const val PREFS = "callguard_numbers"
    private var prefs: SharedPreferences? = null
    fun init(context: Context) { prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    fun canonical(value: String): String? {
        var digits = value.filter { it.isDigit() }
        if (digits.startsWith("00880")) digits = digits.removePrefix("00880")
        else if (digits.startsWith("880")) digits = digits.removePrefix("880")
        if (digits.length == 10 && digits.startsWith("1")) digits = "0$digits"
        return digits.takeIf { it.length == 11 && it.startsWith("01") }
    }

    fun put(number: String, label: String, spam: Boolean) {
        val key = canonical(number) ?: return
        prefs?.edit()?.putString("$key|label", label.trim())?.putBoolean("$key|spam", spam)?.apply()
    }
    fun find(number: String): NumberEntry? {
        val p = prefs ?: return null
        val key = canonical(number) ?: return null
        val label = p.getString("$key|label", null) ?: return null
        return NumberEntry(key, label, p.getBoolean("$key|spam", false))
    }
    fun delete(number: String) {
        val key = canonical(number) ?: return
        prefs?.edit()?.remove("$key|label")?.remove("$key|spam")?.apply()
    }
    fun all(): List<NumberEntry> {
        val p = prefs ?: return emptyList()
        return p.all.keys.filter { it.endsWith("|label") }.mapNotNull { k ->
            val n = k.removeSuffix("|label")
            val label = p.getString(k, null) ?: return@mapNotNull null
            NumberEntry(n, label, p.getBoolean("$n|spam", false))
        }.sortedBy { it.number }
    }
}
