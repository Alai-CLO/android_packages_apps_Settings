/*
 * Copyright (C) 2026 Alai CLO
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.settings.homepage

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.android.settings.R

/**
 * Target destination for an AlaiPlus entry.
 * External app activities show no trailing chevron arrow.
 */
data class AlaiPlusEntry(
    val key: String,
    val title: String,
    val summary: String,
    val icon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    val fragment: String? = null,
    val targetPackage: String? = null,
    val targetClass: String? = null,
    val isExternalApp: Boolean = false,
)

private data class AlaiPlusGroup(
    val header: String,
    val entries: List<AlaiPlusEntry>,
)

private fun buildAlaiPlusGroups(): List<AlaiPlusGroup> = listOf(
    AlaiPlusGroup(
        header = "Appearance",
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_themes_store",
                title = "Themes",
                summary = "Themes, icons & fonts",
                iconRes = R.drawable.ic_themes,
                targetPackage = "com.android.axion.axthemestore",
                targetClass = "com.android.axion.axthemestore.MainActivity",
                isExternalApp = true,
            ),
            AlaiPlusEntry(
                key = "alai_colors",
                title = "Colors",
                summary = "Monet palette & style",
                icon = Icons.Outlined.Palette,
                targetPackage = "org.lunaris.monet",
                targetClass = "org.lunaris.monet.MainActivity",
                isExternalApp = true,
            ),
            AlaiPlusEntry(
                key = "alai_ui",
                title = "UI",
                summary = "Headers, animations, ripple & pop-up",
                iconRes = R.drawable.ic_settings_display,
                fragment = "org.lunaris.settings.fragments.themes.Themes",
            ),
            AlaiPlusEntry(
                key = "alai_lockscreen",
                title = "Lock Screen",
                summary = "Clocks, AOD, weather & gestures",
                iconRes = R.drawable.ic_lock_screen,
                fragment = "org.lunaris.settings.fragments.lockscreen.LockScreen",
            ),
        ),
    ),
    AlaiPlusGroup(
        header = "Interface",
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_qs",
                title = "Quick Settings",
                summary = "Tiles, blur, sliders & scrims",
                iconRes = R.drawable.ic_quick_settings,
                fragment = "org.lunaris.settings.fragments.quicksettings.QuickSettings",
            ),
            AlaiPlusEntry(
                key = "alai_statusbar",
                title = "Status Bar",
                summary = "Icons, clock, battery & logo",
                iconRes = R.drawable.ic_status_bar,
                fragment = "org.lunaris.settings.fragments.statusbar.StatusBar",
            ),
            AlaiPlusEntry(
                key = "alai_lunaris_bar",
                title = "Lunaris Bar",
                summary = "Chips, cards, colors & gestures",
                iconRes = R.drawable.ic_dynamic_feed,
                fragment = "org.lunaris.settings.fragments.statusbar.DynamicIslandSettings",
            ),
            AlaiPlusEntry(
                key = "alai_notifications",
                title = "Notifications",
                summary = "Heads-up, islands, flash & LEDs",
                iconRes = R.drawable.ic_notifications_v2,
                fragment = "org.lunaris.settings.fragments.notifications.Notifications",
            ),
        ),
    ),
    AlaiPlusGroup(
        header = "Sound & Controls",
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_sound",
                title = "Sound",
                summary = "Multi Audio, volume & haptics",
                iconRes = R.drawable.ic_lunaris_sound,
                fragment = "org.lunaris.settings.fragments.sound.Sound",
            ),
            AlaiPlusEntry(
                key = "alai_buttons",
                title = "Buttons",
                summary = "Bezel animations, keys & volume",
                icon = Icons.Outlined.Devices,
                fragment = "org.lunaris.settings.fragments.buttons.Buttons",
            ),
            AlaiPlusEntry(
                key = "alai_edgego",
                title = "EdgeGo",
                summary = "Edge gestures & shortcuts",
                iconRes = R.drawable.ic_settings_gestures,
                fragment = "org.lunaris.settings.fragments.buttons.EdgeGoSettings",
            ),
            AlaiPlusEntry(
                key = "alai_power_menu",
                title = "Power Menu",
                summary = "Actions & lock verification",
                iconRes = R.drawable.ic_power_menu,
                fragment = "org.lunaris.settings.fragments.buttons.PowerMenuActions",
            ),
        ),
    ),
    AlaiPlusGroup(
        header = "Tools",
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_gamespace",
                title = "Game Space",
                summary = "Gaming tools & overlay",
                iconRes = R.drawable.ic_videogame_vd_theme_24,
                targetPackage = "io.chaldeaprjkt.gamespace",
                targetClass = "io.chaldeaprjkt.gamespace.settings.SettingsActivity",
                isExternalApp = true,
            ),
            AlaiPlusEntry(
                key = "alai_sidebar",
                title = "Sidebar",
                summary = "Quick floating app drawer",
                icon = Icons.Outlined.OpenInFull,
                targetPackage = "com.libremobileos.sidebar",
                targetClass = "com.libremobileos.sidebar.ui.sidebar.SidebarSettingsActivity",
                isExternalApp = true,
            ),
            AlaiPlusEntry(
                key = "alai_optimizer",
                title = "Optimizer",
                summary = "Dexopt, cache & cleanup",
                iconRes = R.drawable.ic_settings_memory,
                targetPackage = "com.lunaris.optimizer",
                targetClass = "com.lunaris.optimizer.MainActivity",
                isExternalApp = true,
            ),
            AlaiPlusEntry(
                key = "alai_system",
                title = "System",
                summary = "Install bypass, dock, shake & more",
                iconRes = R.drawable.ic_miscellaneous,
                fragment = "org.lunaris.settings.fragments.miscellaneous.Miscellaneous",
            ),
        ),
    ),
    AlaiPlusGroup(
        header = "Shortcuts",
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_blur",
                title = "Blur & Glass",
                summary = "Glass style & surface blur",
                icon = Icons.Outlined.LightMode,
                fragment = "org.lunaris.settings.fragments.themes.SystemBlurSettings",
            ),
            AlaiPlusEntry(
                key = "alai_edge_aurora",
                title = "Edge Aurora",
                summary = "Per-app edge glow",
                iconRes = R.drawable.ic_settings_night_display,
                fragment = "org.lunaris.settings.fragments.themes.EdgeAuroraSettings",
            ),
            AlaiPlusEntry(
                key = "alai_edge_light",
                title = "Edge Light",
                summary = "Notification & unlock glow",
                iconRes = R.drawable.ic_flashlight_on,
                fragment = "org.lunaris.settings.fragments.themes.EdgeLightSettings",
            ),
            AlaiPlusEntry(
                key = "alai_charging",
                title = "Charging",
                summary = "Charging animation & effects",
                iconRes = R.drawable.ic_battery_charging_full,
                fragment = "org.lunaris.settings.fragments.themes.ChargingAnimationSettings",
            ),
            AlaiPlusEntry(
                key = "alai_video_wallpaper",
                title = "Wallpaper",
                summary = "Animated video wallpapers",
                icon = Icons.Outlined.Wallpaper,
                fragment = "org.lunaris.settings.fragments.themes.VideoWallpaperFragment",
            ),
            AlaiPlusEntry(
                key = "alai_fullscreen_apps",
                title = "Full Screen",
                summary = "Force apps past cutout",
                icon = Icons.Outlined.OpenInFull,
                targetPackage = "com.android.settings",
                targetClass = "org.lunaris.settings.fragments.themes.DisplayCutoutForceFullscreenActivity",
                isExternalApp = false,
            ),
            AlaiPlusEntry(
                key = "alai_smart_pixels",
                title = "Smart Pixels",
                summary = "Save OLED battery",
                icon = Icons.Outlined.BatteryStd,
                fragment = "org.lunaris.settings.fragments.themes.SmartPixels",
            ),
            AlaiPlusEntry(
                key = "alai_spoofing",
                title = "Spoofing",
                summary = "Play Integrity & device props",
                iconRes = R.drawable.ic_backup,
                fragment = "org.lunaris.settings.fragments.miscellaneous.Spoofing",
            ),
            AlaiPlusEntry(
                key = "alai_antipeeping",
                title = "Anti-Peeping",
                summary = "Privacy screen shade",
                icon = Icons.Outlined.VisibilityOff,
                fragment = "org.lunaris.settings.fragments.miscellaneous.AntiPeepingSettings",
            ),
            AlaiPlusEntry(
                key = "alai_privacy_link",
                title = "Link Cleaner",
                summary = "Strip trackers & redirects",
                icon = Icons.Outlined.PrivacyTip,
                fragment = "org.lunaris.settings.fragments.miscellaneous.LinkCleanerSettings",
            ),
        ),
    ),
)

@Composable
internal fun AlaiPlusTabStrip(
    selectedPage: Int,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TabPill(
            label = "Settings",
            selected = selectedPage == 0,
            onClick = { onSelectPage(0) },
            modifier = Modifier.weight(1f),
        )
        TabPill(
            label = "AlaiPlus",
            selected = selectedPage == 1,
            onClick = { onSelectPage(1) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "tab_bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tab_fg",
    )
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun AlaiPlusPage(
    topPadding: Dp,
    bottomPadding: Dp,
    onEntryClick: (AlaiPlusEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember { buildAlaiPlusGroups() }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = topPadding,
            bottom = bottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "alai_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alai_logo),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Alai CLO",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "AlaiPlus",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        groups.forEach { group ->
            item(key = "group_${group.header}") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = group.header,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceBright,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            group.entries.forEachIndexed { index, entry ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                        thickness = 0.75.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    )
                                }
                                AlaiPlusRow(
                                    entry = entry,
                                    onClick = { onEntryClick(entry) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlaiPlusRow(
    entry: AlaiPlusEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center,
        ) {
            when {
                entry.icon != null -> Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
                entry.iconRes != null -> Icon(
                    painter = painterResource(entry.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // External apps open outside Settings, so omit the trailing chevron arrow.
        if (!entry.isExternalApp) {
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
