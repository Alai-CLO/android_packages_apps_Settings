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

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val intentAction: String? = null,
    val isExternalApp: Boolean = false,
)

private data class AlaiPlusGroup(
    val header: String,
    val tone: HomepageTone,
    val entries: List<AlaiPlusEntry>,
)

private data class QuickJumpItem(
    val entry: AlaiPlusEntry,
    val tone: HomepageTone,
)

private val HERO_HEIGHT = 224.dp

private val HERO_LOCK_ENTRY = AlaiPlusEntry(
    key = "alai_lockscreen",
    title = "Lock Screen",
    summary = "Clocks, AOD, weather & gestures",
    iconRes = R.drawable.ic_lock_screen,
    fragment = "org.lunaris.settings.fragments.lockscreen.LockScreen",
)

private val HERO_UI_ENTRY = AlaiPlusEntry(
    key = "alai_ui",
    title = "UI",
    summary = "Themes, fonts, colors, icons & charging",
    iconRes = R.drawable.ic_settings_display,
    fragment = "org.lunaris.settings.fragments.themes.Themes",
)

private fun buildQuickJumpEntries(): List<QuickJumpItem> = listOf(
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_qs",
            title = "Quick Settings",
            summary = "Tiles, blur, sliders & scrims",
            iconRes = R.drawable.ic_quick_settings,
            fragment = "org.lunaris.settings.fragments.quicksettings.QuickSettings",
        ),
        tone = HomepageTone.PRIMARY,
    ),
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_statusbar",
            title = "Status Bar",
            summary = "Icons, clock, battery & logo",
            iconRes = R.drawable.ic_status_bar,
            fragment = "org.lunaris.settings.fragments.statusbar.StatusBar",
        ),
        tone = HomepageTone.TERTIARY,
    ),
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_capsule",
            title = "Alai Capsule",
            summary = "Styles, music, events & camera",
            iconRes = R.drawable.ic_dynamic_feed,
            fragment = "org.lunaris.settings.fragments.statusbar.DynamicIslandSettings",
        ),
        tone = HomepageTone.SECONDARY,
    ),
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_notifications",
            title = "Notifications",
            summary = "Heads-up, islands, flash & LEDs",
            iconRes = R.drawable.ic_notifications_v2,
            fragment = "org.lunaris.settings.fragments.notifications.Notifications",
        ),
        tone = HomepageTone.SECONDARY,
    ),
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_system",
            title = "System",
            summary = "Install bypass, dock, shake & more",
            iconRes = R.drawable.ic_miscellaneous,
            fragment = "org.lunaris.settings.fragments.miscellaneous.Miscellaneous",
        ),
        tone = HomepageTone.PRIMARY,
    ),
    QuickJumpItem(
        entry = AlaiPlusEntry(
            key = "alai_spoofing",
            title = "Spoofing",
            summary = "Play Integrity & device props",
            icon = Icons.Outlined.GppGood,
            fragment = "org.lunaris.settings.fragments.miscellaneous.Spoofing",
        ),
        tone = HomepageTone.TERTIARY,
    ),
)

private fun buildAlaiPlusGroups(): List<AlaiPlusGroup> = listOf(
    AlaiPlusGroup(
        header = "Appearance",
        tone = HomepageTone.TERTIARY,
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
                key = "alai_video_wallpaper",
                title = "Video Wallpaper",
                summary = "Animated video wallpapers",
                icon = Icons.Outlined.Wallpaper,
                fragment = "org.lunaris.settings.fragments.themes.VideoWallpaperFragment",
            ),
        ),
    ),
    AlaiPlusGroup(
        header = "Sound & Controls",
        tone = HomepageTone.SECONDARY,
        entries = listOf(
            AlaiPlusEntry(
                key = "alai_buttons",
                title = "Buttons",
                summary = "Bezel animations, keys & volume",
                icon = Icons.Outlined.Devices,
                fragment = "org.lunaris.settings.fragments.buttons.Buttons",
            ),
            AlaiPlusEntry(
                key = "alai_sound",
                title = "Sound",
                summary = "Multi Audio, volume & haptics",
                iconRes = R.drawable.ic_lunaris_sound,
                fragment = "org.lunaris.settings.fragments.sound.Sound",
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
        header = "Display & Gaming",
        tone = HomepageTone.PRIMARY,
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
        ),
    ),
    AlaiPlusGroup(
        header = "Privacy & System",
        tone = HomepageTone.NEUTRAL,
        entries = listOf(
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
                key = "alai_parallel_space",
                title = "Parallel Space",
                summary = "Private workspace & cloned apps",
                icon = Icons.Outlined.Apps,
                fragment = "org.lunaris.settings.fragments.miscellaneous.ParallelSpaceSettings",
            ),
            AlaiPlusEntry(
                key = "alai_backup_restore",
                title = "Backup & restore",
                summary = "Save & restore settings",
                iconRes = R.drawable.ic_backup,
                targetPackage = "com.android.appdatabackup",
                intentAction = "android.settings.APP_DATA_BACKUP_SETTINGS",
                isExternalApp = true,
            ),
        ),
    ),
)

@Composable
internal fun AlaiPlusTopBar(
    selectedPage: Int,
    title: String,
    greeting: String?,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(start = 18.dp, end = 14.dp, top = 4.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (greeting != null) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Crossfade(targetState = title, label = "topbar_title") { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Surface(
            shape = CircleShape,
            color = homepageElevatedCardColor(),
            border = homepageCardBorder(),
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopCapsuleIcon(
                    selected = selectedPage == 0,
                    icon = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    onClick = { onSelectPage(0) },
                )
                TopCapsuleIcon(
                    selected = selectedPage == 1,
                    iconRes = R.drawable.ic_alai_logo,
                    contentDescription = "AlaiPlus",
                    onClick = { onSelectPage(1) },
                )
            }
        }
    }
}

@Composable
private fun TopCapsuleIcon(
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) scheme.primary else Color.Transparent,
        label = "cap_bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        label = "cap_fg",
    )
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .height(36.dp)
            .width(56.dp)
            .pressScale(interactionSource, 0.92f)
            .clip(CircleShape)
            .background(bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
            iconRes != null -> Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
internal fun AlaiPlusPage(
    topPadding: Dp,
    bottomPadding: Dp,
    onEntryClick: (AlaiPlusEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val quickJump = remember { buildQuickJumpEntries() }
    val groups = remember { buildAlaiPlusGroups() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(homepageCanvasColor()),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = topPadding,
            bottom = bottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "alai_hero") {
            AlaiPlusHeroBento(
                onLockScreenClick = { onEntryClick(HERO_LOCK_ENTRY) },
                onUiClick = { onEntryClick(HERO_UI_ENTRY) },
            )
        }

        item(key = "alai_quick_jump") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick jump",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                QuickJumpGrid(
                    items = quickJump,
                    onEntryClick = onEntryClick,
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        group.entries.forEachIndexed { index, entry ->
                            val itemShape = when {
                                group.entries.size == 1 -> RoundedCornerShape(24.dp)
                                index == 0 -> RoundedCornerShape(
                                    topStart = 24.dp,
                                    topEnd = 24.dp,
                                    bottomStart = 6.dp,
                                    bottomEnd = 6.dp,
                                )
                                index == group.entries.lastIndex -> RoundedCornerShape(
                                    topStart = 6.dp,
                                    topEnd = 6.dp,
                                    bottomStart = 24.dp,
                                    bottomEnd = 24.dp,
                                )
                                else -> RoundedCornerShape(6.dp)
                            }
                            AlaiPlusRowCard(
                                entry = entry,
                                tone = group.tone,
                                shape = itemShape,
                                onClick = { onEntryClick(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AlaiPlusHeroBento(
    onLockScreenClick: () -> Unit,
    onUiClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val cookieShape = RoundedCornerShape(10.dp)
    val cardShape = RoundedCornerShape(14.dp)
    val uiBg = homepageCardColor()
    val lockInteraction = remember { MutableInteractionSource() }
    val uiInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(HERO_HEIGHT)
                .pressScale(lockInteraction, 0.97f)
                .clip(cardShape)
                .clickable(
                    interactionSource = lockInteraction,
                    indication = null,
                    onClick = onLockScreenClick,
                ),
            shape = cardShape,
            color = homepageElevatedCardColor(),
            contentColor = scheme.onSurface,
            border = homepageCardBorder(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 38.dp, y = (-34).dp)
                        .clip(cookieShape)
                        .background(scheme.primary.copy(alpha = if (homepageIsLight()) 0.11f else 0.08f)),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(13.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = scheme.primary,
                            contentColor = scheme.onPrimary,
                        ) {
                            Text(
                                text = "Lock Screen",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        HeroCornerChevron()
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = homepageChipSurfaceColor(),
                        border = homepageCardBorder(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "12",
                                fontSize = 32.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = "25",
                                fontSize = 32.sp,
                                lineHeight = 29.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.primary,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "Tue, 29 Dec",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = scheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(cookieShape)
                                    .background(scheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = homepageChipSurfaceColor(),
                        contentColor = scheme.onSurface,
                    ) {
                        Text(
                            text = "Clocks & AOD",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .height(HERO_HEIGHT)
                .pressScale(uiInteraction, 0.97f)
                .clip(cardShape)
                .clickable(
                    interactionSource = uiInteraction,
                    indication = null,
                    onClick = onUiClick,
                ),
            shape = cardShape,
            color = uiBg,
            contentColor = scheme.onSurface,
            border = homepageCardBorder(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .size(124.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 38.dp, y = (-34).dp)
                        .clip(cookieShape)
                        .background(scheme.tertiary.copy(alpha = if (homepageIsLight()) 0.11f else 0.08f)),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(13.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = homepageChipSurfaceColor(),
                                contentColor = scheme.onSurface,
                            ) {
                                Text(
                                    text = "Personalize",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            HeroCornerChevron()
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = HERO_UI_ENTRY.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                        Text(
                            text = HERO_UI_ENTRY.summary,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 15.sp,
                            color = scheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(15.dp),
                                color = homepageChipSurfaceColor(),
                                border = homepageCardBorder(),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Aa",
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = scheme.tertiary,
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(15.dp),
                                color = homepageChipSurfaceColor(),
                                border = homepageCardBorder(),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(
                                        4.dp,
                                        Alignment.CenterHorizontally,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(scheme.primary)
                                    )
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(scheme.secondary)
                                    )
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(scheme.tertiary)
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            shape = CircleShape,
                            color = homepageChipSurfaceColor(),
                            border = homepageCardBorder(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Icons & effects",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(16.dp)
                                        .clip(CircleShape)
                                        .background(scheme.tertiary)
                                        .padding(2.dp),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(scheme.onTertiary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCornerChevron() {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(homepageChipSurfaceColor()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun QuickJumpGrid(
    items: List<QuickJumpItem>,
    onEntryClick: (AlaiPlusEntry) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                rowItems.forEach { item ->
                    QuickJumpTile(
                        item = item,
                        onClick = { onEntryClick(item.entry) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickJumpTile(
    item: QuickJumpItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .height(106.dp)
            .pressScale(interactionSource, 0.95f)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = shape,
        color = homepageCardColor(),
        contentColor = scheme.onSurface,
        border = homepageCardBorder(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CookieGlyphBadge(
                icon = item.entry.icon,
                iconRes = item.entry.iconRes,
                tone = item.tone,
                size = 44.dp,
                glyphSize = 20.dp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.entry.title,
                style = MaterialTheme.typography.labelMedium,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AlaiPlusRowCard(
    entry: AlaiPlusEntry,
    tone: HomepageTone,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, 0.975f)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = shape,
        color = homepageCardColor(),
        contentColor = scheme.onSurface,
        border = homepageCardBorder(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CookieGlyphBadge(
                icon = entry.icon,
                iconRes = entry.iconRes,
                tone = tone,
                size = 42.dp,
                glyphSize = 21.dp,
            )
            Spacer(Modifier.width(15.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!entry.isExternalApp) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CookieGlyphBadge(
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    tone: HomepageTone = HomepageTone.PRIMARY,
    size: Dp = 42.dp,
    glyphSize: Dp = 21.dp,
) {
    val (bg, fg) = homepageTonalPair(tone)
    val badgeShape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(badgeShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(glyphSize),
            )
            iconRes != null -> Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(glyphSize),
            )
        }
    }
}
