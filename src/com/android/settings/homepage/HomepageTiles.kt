/*
 * Copyright (C) 2024-2026 Lunaris AOSP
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

import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PorterDuff
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val GRID_TILE_SPACING = 10.dp
internal val SEARCH_BAR_HEIGHT = 50.dp
internal val SEARCH_BAR_RADIUS = 12.dp
internal val SEARCH_BAR_HORIZONTAL_PADDING = 16.dp
internal val SEARCH_BAR_BOTTOM_PADDING = 16.dp

private val SMALL_TILE_HEIGHT = 98.dp
private val MEDIUM_TILE_HEIGHT = 132.dp
private val LARGE_TILE_HEIGHT = 156.dp

private val GROUP_DIVIDER_START_INSET = 72.dp
private const val ICON_BACKGROUND_ALPHA = 0.5f
private val CHEVRON_CONTAINER_PADDING = 4.dp

private val ROW_GAP_THICKNESS = 2.dp
private val SPLIT_CARD_GAP = 3.dp
private val SPLIT_INNER_RADIUS = 6.dp

internal val SEARCH_HINTS = listOf(
    "Search settings",
    "Search Wi-Fi, display, battery",
    "Search AlaiPlus",
    "Search apps & notifications",
)

data class TileStyle(
    val corner: Dp,
    val iconStyle: IconStyle,
    val showSummaries: Boolean,
    val dividerStyle: DividerStyle,
    val iconColor: Color? = null,
    val iconShape: IconShape = IconShape.CIRCLE,
    val iconPosition: IconPosition = IconPosition.START,
    val chevronStyle: ChevronStyle = ChevronStyle.PLAIN,
)

fun HomepageLayout.tileStyle(): TileStyle = TileStyle(
    corner = cornerStyle.radius,
    iconStyle = iconStyle,
    showSummaries = showSummaries,
    dividerStyle = dividerStyle,
    iconColor = iconColor?.let { Color(it) },
    iconShape = iconShape,
    iconPosition = iconPosition,
    chevronStyle = chevronStyle,
)

internal fun TileSize.fixedHeight(): Dp? = when (this) {
    TileSize.SMALL -> SMALL_TILE_HEIGHT
    TileSize.MEDIUM -> MEDIUM_TILE_HEIGHT
    TileSize.LARGE -> LARGE_TILE_HEIGHT
    TileSize.ROW -> null
}

@Composable
internal fun IconShape.containerShape(): Shape = when (this) {
    IconShape.CIRCLE -> CircleShape
    IconShape.ARROW -> RoundedCornerShape(9.dp)
    IconShape.PILL -> RoundedCornerShape(12.dp)
    IconShape.TRIANGLE -> RoundedCornerShape(9.dp)
    IconShape.GEM -> RoundedCornerShape(9.dp)
    IconShape.COOKIE_4 -> RoundedCornerShape(9.dp)
    IconShape.COOKIE_6 -> RoundedCornerShape(9.dp)
    IconShape.CLOVER_4 -> RoundedCornerShape(9.dp)
}

@Composable
private fun rememberDrawableBitmap(
    @DrawableRes resId: Int,
    size: Dp,
    tint: Color,
): ImageBitmap? {
    val context = LocalContext.current
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val tintArgb = tint.toArgb()
    return remember(context, resId, sizePx, tintArgb) {
        if (sizePx <= 0) return@remember null
        val drawable = context.getDrawable(resId)?.mutate() ?: return@remember null
        drawable.alpha = 255
        drawable.setTintList(ColorStateList.valueOf(tintArgb))
        drawable.setTintMode(PorterDuff.Mode.SRC_IN)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(Canvas(bitmap))
        bitmap.asImageBitmap()
    }
}

internal fun Color.onColor(): Color = if (luminance() > 0.5f) Color.Black else Color.White

@Composable
internal fun HomepageIcon(
    icon: ImageVector?,
    @DrawableRes iconRes: Int? = null,
    style: IconStyle = IconStyle.ACCENT,
    tinted: Boolean = true,
    containerSize: Dp = 42.dp,
    glyphSize: Dp = 21.dp,
    color: Color? = null,
    shape: Shape = CircleShape,
    iconBitmap: Bitmap? = null,
    tone: HomepageTone = HomepageTone.PRIMARY,
) {
    val scheme = MaterialTheme.colorScheme
    val (toneBg, toneFg) = homepageTonalPair(tone)
    val accent = color ?: scheme.primary
    val background = when {
        !tinted && style == IconStyle.FILLED -> color ?: scheme.surfaceContainerHighest
        style == IconStyle.ACCENT && color == null -> toneBg
        style == IconStyle.ACCENT -> accent.copy(alpha = ICON_BACKGROUND_ALPHA)
        style == IconStyle.FILLED -> accent
        else -> Color.Transparent
    }
    val tint = when {
        !tinted -> Color.Unspecified
        style == IconStyle.FILLED -> if (color == null) scheme.onPrimary else color.onColor()
        style == IconStyle.PLAIN -> accent
        color == null -> toneFg
        else -> scheme.onSurface
    }
    Box(
        modifier = Modifier
            .size(containerSize)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = if (iconBitmap == null && iconRes != null && tinted) {
            rememberDrawableBitmap(iconRes, glyphSize, tint)
        } else {
            null
        }
        when {
            iconBitmap != null -> Image(
                bitmap = iconBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            bitmap != null -> Icon(
                bitmap = bitmap,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(glyphSize),
            )

            iconRes != null -> Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(glyphSize + 8.dp),
            )

            icon != null -> Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(glyphSize),
            )
        }
    }
}

@Composable
internal fun HomepageTile(
    item: HomepageItem,
    size: TileSize,
    style: TileStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    clickable: Boolean = true,
    checked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    searchHint: String = "",
    backdrop: ImageBitmap? = null,
    shape: Shape = RoundedCornerShape(style.corner),
    tone: HomepageTone = HomepageTone.PRIMARY,
) {
    val height = size.fixedHeight()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier)
            .then(if (clickable) Modifier.pressScale(interactionSource, 0.975f) else Modifier)
            .clip(shape)
            .then(
                if (clickable) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = cardSurfaceColor(backdrop),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (backdrop == null) homepageCardBorder() else null,
    ) {
        Box {
            if (backdrop != null) CardBackdrop(backdrop)
            TileBody(
                item = item,
                size = size,
                style = style,
                checked = checked,
                onCheckedChange = onCheckedChange,
                interactive = clickable,
                searchHint = searchHint,
                tone = tone,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TileBody(
    item: HomepageItem,
    size: TileSize,
    style: TileStyle,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    interactive: Boolean,
    searchHint: String,
    tone: HomepageTone = HomepageTone.PRIMARY,
) {
    if (item.kind == ItemKind.SEARCH_BAR) {
        SearchBarBody(size = size, hint = searchHint)
        return
    }
    val summary = item.summary?.takeIf { style.showSummaries }
    val isToggle = item.kind == ItemKind.TOGGLE
    val iconColor = item.iconColor ?: style.iconColor
    val iconShape = (item.iconShape ?: style.iconShape).containerShape()
    val iconAtEnd = (item.iconPosition ?: style.iconPosition) == IconPosition.END
    val chevron = style.chevronStyle

    val iconSlot: @Composable (Dp, Dp) -> Unit = { containerSize, glyphSize ->
        HomepageIcon(
            icon = item.icon,
            iconRes = item.iconRes,
            iconBitmap = item.iconBitmap,
            style = style.iconStyle,
            tinted = item.tintIcon,
            containerSize = containerSize,
            glyphSize = glyphSize,
            color = iconColor,
            shape = iconShape,
            tone = tone,
        )
    }

    when (size) {
        TileSize.ROW -> {
            val showChevron = chevron != ChevronStyle.HIDDEN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!iconAtEnd) {
                    iconSlot(42.dp, 21.dp)
                    Spacer(Modifier.width(15.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    TileTitle(item.title)
                    if (summary != null) {
                        TileSummary(
                            text = summary,
                            color = if (isToggle) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 2,
                        )
                    }
                }
                if (iconAtEnd) {
                    Spacer(Modifier.width(16.dp))
                    iconSlot(40.dp, 22.dp)
                }
                if (isToggle) {
                    Spacer(Modifier.width(8.dp))
                    HomepageSwitch(checked, onCheckedChange, interactive)
                } else if (showChevron) {
                    Spacer(Modifier.width(8.dp))
                    Chevron(chevron)
                }
            }
        }

        TileSize.SMALL -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                iconSlot(38.dp, 19.dp)
                if (isToggle) {
                    HomepageSwitch(checked, onCheckedChange, interactive, compact = true)
                } else if (chevron != ChevronStyle.HIDDEN) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column {
                TileTitle(item.title)
                if (summary != null) TileSummary(summary, small = true)
            }
        }

        TileSize.MEDIUM, TileSize.LARGE -> {
            val large = size == TileSize.LARGE
            val showChevron = large && chevron != ChevronStyle.HIDDEN
            val container = if (large) 52.dp else 44.dp
            val glyph = if (large) 28.dp else 24.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (large) 20.dp else 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (iconAtEnd) {
                        if (isToggle) {
                            HomepageSwitch(checked, onCheckedChange, interactive, compact = !large)
                        } else if (showChevron) {
                            Chevron(chevron)
                        }
                        Spacer(Modifier.weight(1f))
                        iconSlot(container, glyph)
                    } else {
                        iconSlot(container, glyph)
                        Spacer(Modifier.weight(1f))
                        if (isToggle) {
                            HomepageSwitch(checked, onCheckedChange, interactive, compact = !large)
                        } else if (showChevron) {
                            Chevron(chevron)
                        }
                    }
                }
                Column {
                    TileTitle(item.title, large = large)
                    if (summary != null) {
                        TileSummary(summary, small = !large, maxLines = if (large) 2 else 2)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomepageCard(
    entries: List<HomepageItem>,
    style: TileStyle,
    onEntryClick: (HomepageItem) -> Unit,
    checkedOf: (HomepageItem) -> Boolean,
    onToggle: (HomepageItem, Boolean) -> Unit,
    searchHint: String,
    modifier: Modifier = Modifier,
    backdrop: ImageBitmap? = null,
    tone: HomepageTone = HomepageTone.PRIMARY,
) {
    if (style.dividerStyle == DividerStyle.SPLIT) {
        val outer = style.corner
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SPLIT_CARD_GAP),
        ) {
            entries.forEachIndexed { index, item ->
                val itemShape = when {
                    entries.size == 1 -> RoundedCornerShape(outer)
                    index == 0 -> RoundedCornerShape(
                        topStart = outer,
                        topEnd = outer,
                        bottomStart = SPLIT_INNER_RADIUS,
                        bottomEnd = SPLIT_INNER_RADIUS,
                    )
                    index == entries.lastIndex -> RoundedCornerShape(
                        topStart = SPLIT_INNER_RADIUS,
                        topEnd = SPLIT_INNER_RADIUS,
                        bottomStart = outer,
                        bottomEnd = outer,
                    )
                    else -> RoundedCornerShape(SPLIT_INNER_RADIUS)
                }
                HomepageTile(
                    item = item,
                    size = TileSize.ROW,
                    style = style,
                    onClick = { onEntryClick(item) },
                    checked = checkedOf(item),
                    onCheckedChange = { onToggle(item, it) },
                    searchHint = searchHint,
                    backdrop = backdrop,
                    shape = itemShape,
                    tone = tone,
                )
            }
        }
        return
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(style.corner),
        color = cardSurfaceColor(backdrop),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = if (backdrop == null) homepageCardBorder() else null,
    ) {
        Box {
            if (backdrop != null) CardBackdrop(backdrop)
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                entries.forEachIndexed { index, item ->
                    Box(modifier = Modifier.clickable { onEntryClick(item) }) {
                        TileBody(
                            item = item,
                            size = TileSize.ROW,
                            style = style,
                            checked = checkedOf(item),
                            onCheckedChange = { onToggle(item, it) },
                            interactive = true,
                            searchHint = searchHint,
                            tone = tone,
                        )
                    }
                    if (index < entries.lastIndex) {
                        HomepageDivider(style.dividerStyle, style.iconPosition)
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomepageDivider(
    style: DividerStyle,
    iconPosition: IconPosition = IconPosition.START,
) {
    val scheme = MaterialTheme.colorScheme
    when (style) {
        DividerStyle.NONE -> Unit

        DividerStyle.GAP -> HorizontalDivider(
            thickness = ROW_GAP_THICKNESS,
            color = homepageCanvasColor(),
        )

        DividerStyle.INSET -> HorizontalDivider(
            modifier = if (iconPosition == IconPosition.END) {
                Modifier.padding(start = 16.dp, end = GROUP_DIVIDER_START_INSET)
            } else {
                Modifier.padding(start = GROUP_DIVIDER_START_INSET, end = 16.dp)
            },
            color = scheme.outlineVariant.copy(alpha = 0.4f),
        )

        DividerStyle.FULL -> HorizontalDivider(
            color = scheme.outlineVariant.copy(alpha = 0.4f),
        )

        DividerStyle.THICK -> HorizontalDivider(
            thickness = 2.dp,
            color = scheme.outlineVariant.copy(alpha = 0.8f),
        )

        DividerStyle.SPLIT -> Unit
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TileTitle(text: String, large: Boolean = false) {
    Text(
        text = text,
        style = if (large) {
            MaterialTheme.typography.titleLargeEmphasized
        } else {
            MaterialTheme.typography.titleMediumEmphasized
        },
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = if (large) 2 else 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun TileSummary(
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    small: Boolean = false,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        style = if (small) {
            MaterialTheme.typography.bodySmall
        } else {
            MaterialTheme.typography.bodyMedium
        },
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun Chevron(style: ChevronStyle, size: Dp = 24.dp) {
    val glyph: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(size),
        )
    }
    if (style == ChevronStyle.CONTAINED) {
        Box(
            modifier = Modifier
                .size(size + CHEVRON_CONTAINER_PADDING * 2)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            glyph()
        }
    } else {
        glyph()
    }
}

@Composable
internal fun HomepageSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    interactive: Boolean = true,
    compact: Boolean = false,
) {
    val light = homepageIsLight()
    val checkedTrack = if (light) Color(0xFF0F1116) else Color(0xFFF3F4F7)
    val checkedThumb = if (light) Color(0xFFFFFFFF) else Color(0xFF08090C)
    val uncheckedTrack = if (light) Color(0xFFE7E9EF) else Color(0xFF20232C)
    val uncheckedThumb = if (light) Color(0xFF596170) else Color(0xFFA0A8BA)
    val uncheckedBorder = if (light) Color(0xFFAEB5C2) else Color(0xFF3D4352)
    Switch(
        checked = checked,
        onCheckedChange = if (interactive) onCheckedChange else null,
        modifier = if (compact) Modifier.scale(0.75f) else Modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = checkedThumb,
            checkedTrackColor = checkedTrack,
            checkedBorderColor = checkedTrack,
            uncheckedThumbColor = uncheckedThumb,
            uncheckedTrackColor = uncheckedTrack,
            uncheckedBorderColor = uncheckedBorder,
        ),
    )
}

@Composable
private fun SearchBarBody(size: TileSize, hint: String) {
    val light = homepageIsLight()
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = if (size.width == TileWidth.FULL) 12.dp else 14.dp,
                end = if (size.width == TileWidth.FULL) 16.dp else 14.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (size.width == TileWidth.FULL) {
            Arrangement.Start
        } else {
            Arrangement.Center
        },
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (light) Color(0xFFF2F3F6) else Color(0xFF191C23)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = if (size.width == TileWidth.FULL) null else "Search",
                tint = if (light) Color(0xFF1B2029) else Color(0xFFE6E9F2),
                modifier = Modifier.size(17.dp),
            )
        }
        if (size.width == TileWidth.FULL) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = hint,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun PinnedSearchBar(
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    elevated: Boolean = true,
    glass: HomepageGlassBackdrop? = null,
) {
    val shape = RoundedCornerShape(SEARCH_BAR_RADIUS)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .height(SEARCH_BAR_HEIGHT)
            .pressScale(interactionSource, 0.975f)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = shape,
        color = homepageDockColor(),
        border = homepageCardBorder(),
        shadowElevation = if (elevated) {
            if (homepageIsLight()) 10.dp else 4.dp
        } else {
            0.dp
        },
        tonalElevation = 0.dp,
    ) {
        SearchBarBody(size = TileSize.ROW, hint = hint)
    }
}

@Composable
internal fun InlineSearchBarTile(
    size: TileSize,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    clickable: Boolean = true,
    backdrop: ImageBitmap? = null,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(size.fixedHeight() ?: SEARCH_BAR_HEIGHT)
            .clip(RoundedCornerShape(SEARCH_BAR_RADIUS))
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(SEARCH_BAR_RADIUS),
        color = cardSurfaceColor(backdrop),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
        ),
    ) {
        Box {
            if (backdrop != null) CardBackdrop(backdrop)
            SearchBarBody(size = size, hint = hint)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun HomepageHeader(
    config: HeaderConfig,
    title: String,
    greeting: String?,
    avatarBitmap: Bitmap?,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val compact = config.size == HeaderSize.COMPACT
    if (!config.showTitle && !config.showAvatar && greeting == null) {
        Spacer(modifier.height(if (compact) 16.dp else 32.dp))
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = if (compact) 14.dp else 18.dp,
                bottom = if (compact) 4.dp else 6.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (greeting != null) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
            }
            if (config.showTitle) {
                Text(
                    text = title,
                    style = if (compact) {
                        MaterialTheme.typography.headlineMediumEmphasized
                    } else {
                        MaterialTheme.typography.displayMediumEmphasized
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (config.showAvatar) {
            Spacer(Modifier.width(12.dp))
            val avatarSize = if (compact) 44.dp else 52.dp
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(config.avatarShape.containerShape())
                    .background(homepageElevatedCardColor())
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}
