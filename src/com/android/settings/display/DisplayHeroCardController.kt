/*
 * Copyright (C) 2026 Alai CLO
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.display

import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.provider.Settings
import android.view.Display
import android.widget.ProgressBar
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import com.android.settings.R
import com.android.settings.core.BasePreferenceController
import com.android.settingslib.widget.LayoutPreference
import kotlin.math.roundToInt

class DisplayHeroCardController(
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
        val nightMode = (mContext.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val themeText = if (nightMode) "DARK THEME · ACTIVE" else "LIGHT THEME · ACTIVE"

        val brightnessRaw = Settings.System.getInt(
            mContext.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            170,
        )
        val brightnessPct = ((brightnessRaw / 255f) * 100f).roundToInt().coerceIn(0, 100)
        val adaptive = Settings.System.getInt(
            mContext.contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
        ) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC

        val dm = mContext.getSystemService(DisplayManager::class.java)
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        val mode = display?.mode
        val hz = mode?.refreshRate?.roundToInt() ?: 60
        val resolution = if (mode != null) {
            "${mode.physicalWidth} × ${mode.physicalHeight}"
        } else {
            val dmMetrics = mContext.resources.displayMetrics
            "${dmMetrics.widthPixels} × ${dmMetrics.heightPixels}"
        }

        pref.findViewById<TextView>(R.id.command_display_theme_label)?.text = themeText
        pref.findViewById<TextView>(R.id.command_display_hz_chip)?.text = "$hz Hz"
        pref.findViewById<TextView>(R.id.command_display_brightness_label)?.text =
            "$brightnessPct% brightness"
        pref.findViewById<ProgressBar>(R.id.command_display_brightness_bar)?.progress =
            brightnessPct
        pref.findViewById<TextView>(R.id.command_display_res_value)?.text = resolution
        pref.findViewById<TextView>(R.id.command_display_adaptive_value)?.text =
            if (adaptive) "On" else "Manual"
    }
}
