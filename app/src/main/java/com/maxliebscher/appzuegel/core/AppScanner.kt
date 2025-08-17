
package com.maxliebscher.appzuegel.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.maxliebscher.appzuegel.data.AppInfo

class AppScanner(private val context: Context) {
    fun getLaunchableApps(): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        val resolves = pm.queryIntentActivities(intent, 0)
        val apps = resolves.map {
            val ai = it.activityInfo
            val label = ai.loadLabel(pm).toString()
            val icon = ai.loadIcon(pm)
            AppInfo(label = label, packageName = ai.packageName, icon = icon)
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
        // Optionally filter out ourselves
        return apps.filter { it.packageName != context.packageName }
    }
}
