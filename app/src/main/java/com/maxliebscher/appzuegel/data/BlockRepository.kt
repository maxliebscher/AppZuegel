
package com.maxliebscher.appzuegel.data

import android.content.Context
import org.json.JSONObject

class BlockRepository(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("blocks", Context.MODE_PRIVATE)

    fun blockedUntil(pkg: String): Long? {
        val json = prefs.getString("map", "{}") ?: "{}"
        val obj = JSONObject(json)
        return if (obj.has(pkg)) obj.getLong(pkg) else null
    }

    fun isBlocked(pkg: String, now: Long = System.currentTimeMillis()): Boolean {
        val until = blockedUntil(pkg) ?: return false
        return until > now
    }

    fun blockUntil(pkg: String, until: Long) {
        val obj = JSONObject(prefs.getString("map", "{}") ?: "{}")
        obj.put(pkg, until)
        prefs.edit().putString("map", obj.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().remove("map").apply()
    }
}
