/*
 * Copyright (C) 2026 Alai CLO
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.deviceinfo

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemProperties
import android.provider.Settings
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import com.android.settings.R
import com.android.settings.core.BasePreferenceController
import com.android.settingslib.widget.LayoutPreference
import kotlin.math.ceil
import kotlin.math.roundToInt

class AboutDeviceHeroCardController(
    context: Context,
    preferenceKey: String,
) : BasePreferenceController(context, preferenceKey) {

    private var heroPref: LayoutPreference? = null

    override fun getAvailabilityStatus(): Int = AVAILABLE

    override fun displayPreference(screen: PreferenceScreen) {
        super.displayPreference(screen)
        heroPref = screen.findPreference(preferenceKey)
        bind()
    }

    override fun updateState(preference: Preference?) {
        super.updateState(preference)
        bind()
    }

    private fun bind() {
        val pref = heroPref ?: return
        val deviceName =
            Settings.Global.getString(mContext.contentResolver, Settings.Global.DEVICE_NAME)
                ?.takeIf { it.isNotBlank() }
                ?: SystemProperties.get("ro.product.marketname", "")
                    .ifBlank { Build.MODEL }
        val version = SystemProperties.get("ro.alai.build.version", "1.1")
            .let { if (it.startsWith("v", ignoreCase = true)) it else "v$it" }
        val packageType = SystemProperties.get("ro.alai.package.type", "Official")
        val maintainer = SystemProperties.get("ro.alai.maintainer", "Official")

        pref.findViewById<TextView>(R.id.command_about_device_name)?.text = deviceName
        pref.findViewById<TextView>(R.id.command_about_rom_subtitle)?.text =
            "ALAI CLO · ANDROID ${Build.VERSION.RELEASE} · ${packageType.uppercase()}"
        pref.findViewById<TextView>(R.id.command_about_version_pill)?.text = version
        pref.findViewById<TextView>(R.id.command_about_ram_value)?.text = readTotalRamGb()
        pref.findViewById<TextView>(R.id.command_about_storage_value)?.text = readStorageSummary()
        pref.findViewById<TextView>(R.id.command_about_maintainer_value)?.text = maintainer
        pref.findViewById<TextView>(R.id.command_about_patch_value)?.text =
            Build.VERSION.SECURITY_PATCH
    }

    private fun readTotalRamGb(): String {
        val am = mContext.getSystemService(ActivityManager::class.java) ?: return "--"
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val rawGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
        val gb = (RAM_TIERS_GB.firstOrNull { it >= rawGb - 0.1 } ?: ceil(rawGb).toInt())
            .coerceAtLeast(1)
        return "$gb GB"
    }

    private companion object {
        val RAM_TIERS_GB = intArrayOf(1, 2, 3, 4, 6, 8, 10, 12, 16, 18, 24, 32)
    }

    private fun readStorageSummary(): String {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalGb = (stat.totalBytes / 1_000_000_000.0).roundToInt()
            val usedGb = ((stat.totalBytes - stat.availableBytes) / 1_000_000_000.0).roundToInt()
            "$usedGb / $totalGb GB"
        } catch (_: Exception) {
            "--"
        }
    }
}
