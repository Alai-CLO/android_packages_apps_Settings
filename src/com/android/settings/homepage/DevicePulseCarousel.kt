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
import android.os.Build
import android.os.SystemProperties
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.android.settings.R
import com.android.settings.accounts.AvatarViewMixin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Single Command-style top hero card for the Settings homepage:
 * - GMS builds: Google account & services card (uses signed-in Google account name/photo when available).
 * - Vanilla builds: Android version card (links directly to About phone).
 */
@Composable
internal fun DevicePulseCarousel(
    userName: String?,
    avatarBitmap: Bitmap?,
    isGoogleAvailable: Boolean,
    onAvatarClick: () -> Unit,
    onPreferenceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var googleAccount by remember { mutableStateOf<AvatarViewMixin.GoogleAccountInfo?>(null) }

    LaunchedEffect(context, lifecycle, isGoogleAvailable) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (!isGoogleAvailable) {
                googleAccount = null
                return@repeatOnLifecycle
            }
            googleAccount = withContext(Dispatchers.IO) {
                AvatarViewMixin.loadGoogleAccount(context)
            }
        }
    }

    if (isGoogleAvailable) {
        CommandGoogleCard(
            userName = googleAccount?.name?.takeIf { it.isNotBlank() } ?: userName,
            avatarBitmap = googleAccount?.avatar ?: avatarBitmap,
            onClick = {
                if (googleAccount != null) onPreferenceClick(KEY_GOOGLE) else onAvatarClick()
            },
            modifier = modifier,
        )
    } else {
        CommandAndroidCard(
            onClick = { onPreferenceClick("top_level_about_device") },
            modifier = modifier,
        )
    }
}

@Composable
private fun CommandGoogleCard(
    userName: String?,
    avatarBitmap: Bitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val displayName = userName?.takeIf { it.isNotBlank() } ?: "Google"
    val initial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "G"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, 0.985f)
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Box(modifier = Modifier.size(44.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(homepageChipSurfaceColor())
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val avatarImage = remember(avatarBitmap) { avatarBitmap?.asImageBitmap() }
                    if (avatarImage != null) {
                        Image(
                            bitmap = avatarImage,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onSurface,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(homepageCanvasColor())
                        .border(1.dp, scheme.outlineVariant.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_google),
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Google account, backup & services",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun CommandAndroidCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(14.dp)
    val badgeShape = RoundedCornerShape(11.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val androidVersion = Build.VERSION.RELEASE.ifBlank { "17" }
    val alaiVersion = remember {
        SystemProperties.get("ro.alai.build.version", "").ifBlank { "1.1" }
    }
    val deviceName = remember {
        listOf(
            "ro.product.odm.marketname",
            "ro.product.vendor.marketname",
            "ro.product.system.marketname",
            "ro.product.marketname",
        ).firstNotNullOfOrNull { prop ->
            SystemProperties.get(prop, "").takeIf { it.isNotBlank() }
        } ?: Build.MODEL
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, 0.985f)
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(badgeShape)
                    .background(homepageChipSurfaceColor())
                    .border(1.dp, scheme.outlineVariant.copy(alpha = 0.25f), badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alai_logo),
                    contentDescription = null,
                    tint = scheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Android $androidVersion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = homepageChipSurfaceColor(),
                        border = homepageCardBorder(),
                    ) {
                        Text(
                            text = alaiVersion,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "$deviceName · About phone",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
