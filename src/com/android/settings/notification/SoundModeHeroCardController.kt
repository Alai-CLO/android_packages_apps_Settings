/*
 * Copyright (C) 2026 Alai CLO
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.settings.notification

import android.content.Context
import android.media.AudioManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import com.android.settings.R
import com.android.settings.core.BasePreferenceController
import com.android.settingslib.widget.LayoutPreference
import kotlin.math.roundToInt

class SoundModeHeroCardController(
    context: Context,
    preferenceKey: String,
) : BasePreferenceController(context, preferenceKey) {

    private var heroPref: LayoutPreference? = null

    override fun getAvailabilityStatus(): Int = AVAILABLE

    override fun displayPreference(screen: PreferenceScreen) {
        super.displayPreference(screen)
        heroPref = screen.findPreference(preferenceKey)
        setupClicks()
        bind()
    }

    override fun updateState(preference: Preference?) {
        super.updateState(preference)
        bind()
    }

    private fun setupClicks() {
        val pref = heroPref ?: return
        val audio = mContext.getSystemService(AudioManager::class.java) ?: return
        pref.findViewById<LinearLayout>(R.id.command_sound_mode_ring)?.setOnClickListener {
            audio.ringerModeInternal = AudioManager.RINGER_MODE_NORMAL
            bind()
        }
        pref.findViewById<LinearLayout>(R.id.command_sound_mode_vibrate)?.setOnClickListener {
            audio.ringerModeInternal = AudioManager.RINGER_MODE_VIBRATE
            bind()
        }
        pref.findViewById<LinearLayout>(R.id.command_sound_mode_silent)?.setOnClickListener {
            audio.ringerModeInternal = AudioManager.RINGER_MODE_SILENT
            bind()
        }
    }

    private fun bind() {
        val pref = heroPref ?: return
        val audio = mContext.getSystemService(AudioManager::class.java) ?: return
        val mode = audio.ringerModeInternal

        styleSegment(
            pref.findViewById(R.id.command_sound_mode_ring),
            pref.findViewById(R.id.command_sound_mode_ring_icon),
            pref.findViewById(R.id.command_sound_mode_ring_label),
            mode == AudioManager.RINGER_MODE_NORMAL,
        )
        styleSegment(
            pref.findViewById(R.id.command_sound_mode_vibrate),
            pref.findViewById(R.id.command_sound_mode_vibrate_icon),
            pref.findViewById(R.id.command_sound_mode_vibrate_label),
            mode == AudioManager.RINGER_MODE_VIBRATE,
        )
        styleSegment(
            pref.findViewById(R.id.command_sound_mode_silent),
            pref.findViewById(R.id.command_sound_mode_silent_icon),
            pref.findViewById(R.id.command_sound_mode_silent_label),
            mode == AudioManager.RINGER_MODE_SILENT,
        )

        val mediaPct = streamPercent(audio, AudioManager.STREAM_MUSIC)
        val ringPct = streamPercent(audio, AudioManager.STREAM_RING)
        val alarmPct = streamPercent(audio, AudioManager.STREAM_ALARM)
        pref.findViewById<TextView>(R.id.command_sound_telemetry)?.text =
            "MEDIA $mediaPct%  ·  RING $ringPct%  ·  ALARM $alarmPct%"
    }

    private fun styleSegment(
        container: LinearLayout?,
        icon: ImageView?,
        label: TextView?,
        active: Boolean,
    ) {
        if (container == null || icon == null || label == null) return
        container.setBackgroundResource(
            if (active) R.drawable.command_pill_active_bg else R.drawable.command_pill_inactive_bg,
        )
        val fg = mContext.getColor(
            if (active) R.color.settingslib_materialColorOnPrimary
            else R.color.settingslib_materialColorOnSurface,
        )
        icon.setColorFilter(fg)
        label.setTextColor(fg)
    }

    private fun streamPercent(audio: AudioManager, stream: Int): Int {
        val max = audio.getStreamMaxVolume(stream).coerceAtLeast(1)
        val cur = audio.getStreamVolume(stream)
        return ((cur.toFloat() / max.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }
}
