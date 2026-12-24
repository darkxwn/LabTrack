package com.darkxwn.labtrack.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlin.math.abs

data class LabTrackDropdownOption<T>(
    val value: T,
    val label: String,
    val menuLabel: String = label,
    val fontFamily: FontFamily? = null
)

private val MorphExpandEasing = CubicBezierEasing(0.18f, 0f, 0f, 1f)

private class CapsuleMorphPositionProvider(
    private val marginPx: Int,
    private val shadowPadPx: Int,
    private val onGeometryResolved: (openUpward: Boolean, anchorRectInMenu: Rect) -> Unit
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val menuHeight = (popupContentSize.height - shadowPadPx * 2).coerceAtLeast(1)
        val spaceBelow = windowSize.height - anchorBounds.top - marginPx
        val spaceAbove = anchorBounds.bottom - marginPx
        val openUpward = spaceBelow < menuHeight && spaceAbove > spaceBelow

        val rawX = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.right - popupContentSize.width + shadowPadPx
        } else {
            anchorBounds.left - shadowPadPx
        }
        val x = rawX.coerceIn(
            marginPx - shadowPadPx,
            (windowSize.width - popupContentSize.width - marginPx + shadowPadPx).coerceAtLeast(marginPx - shadowPadPx)
        )
        val rawY = if (openUpward) {
            anchorBounds.bottom - popupContentSize.height + shadowPadPx
        } else {
            anchorBounds.top - shadowPadPx
        }
        val y = rawY.coerceIn(
            marginPx - shadowPadPx,
            (windowSize.height - popupContentSize.height - marginPx + shadowPadPx).coerceAtLeast(marginPx - shadowPadPx)
        )
        val anchorRectInMenu = Rect(
            left = (anchorBounds.left - (x + shadowPadPx)).toFloat(),
            top = (anchorBounds.top - (y + shadowPadPx)).toFloat(),
            right = (anchorBounds.right - (x + shadowPadPx)).toFloat(),
            bottom = (anchorBounds.bottom - (y + shadowPadPx)).toFloat()
        )
        onGeometryResolved(openUpward, anchorRectInMenu)
        return IntOffset(x, y)
    }
}

private class MorphClipShape(
    private val leftPx: Float,
    private val topPx: Float,
    private val rightPx: Float,
    private val bottomPx: Float,
    private val radiusPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline = Outline.Rounded(
        RoundRect(
            rect = Rect(left = leftPx, top = topPx, right = rightPx, bottom = bottomPx),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    )
}

@Composable
fun <T> LabTrackDropdownCapsule(
    options: List<LabTrackDropdownOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    labelOverride: String? = null,
    capsuleColor: Color = Color.Transparent,
    menuColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    compact: Boolean = false
) {
    val density = LocalDensity.current
    val marginPx = with(density) { 12.dp.roundToPx() }
    val shadowPadDp = 10.dp
    val shadowPadPx = with(density) { shadowPadDp.roundToPx() }

    val selectedOption = options.firstOrNull { it.value == selected }
    val activeLabel = labelOverride ?: selectedOption?.label.orEmpty()

    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    var keepPopupMounted by remember { mutableStateOf(false) }
    var openUpward by remember { mutableStateOf(false) }
    var anchorRectInMenu by remember { mutableStateOf<Rect?>(null) }
    var measuredMenuSize by remember { mutableStateOf(IntSize.Zero) }
    val morphProgress = remember { Animatable(0f) }

    val positionProvider = remember(marginPx, shadowPadPx) {
        CapsuleMorphPositionProvider(
            marginPx = marginPx,
            shadowPadPx = shadowPadPx,
            onGeometryResolved = { upward, rect ->
                if (openUpward != upward) openUpward = upward
                val prev = anchorRectInMenu
                if (
                    prev == null ||
                    abs(prev.left - rect.left) > 0.5f ||
                    abs(prev.top - rect.top) > 0.5f ||
                    abs(prev.right - rect.right) > 0.5f ||
                    abs(prev.bottom - rect.bottom) > 0.5f
                ) {
                    anchorRectInMenu = rect
                }
            }
        )
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            keepPopupMounted = true
            withFrameNanos { }
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 320, easing = LinearEasing)
            )
        } else if (keepPopupMounted) {
            morphProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 230, easing = LinearEasing)
            )
            keepPopupMounted = false
            measuredMenuSize = IntSize.Zero
            anchorRectInMenu = null
        }
    }

    val progress = morphProgress.value
    val menuReady = measuredMenuSize.width > 0 && measuredMenuSize.height > 0
    val baseCapsuleAlpha = if (keepPopupMounted && menuReady) 0f else 1f

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = capsuleColor,
            modifier = Modifier
                .onSizeChanged { anchorSize = it }
                .alpha(baseCapsuleAlpha)
                .clip(RoundedCornerShape(50))
                .clickable(enabled = enabled, role = Role.DropdownList) { onExpandedChange(true) }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(
                    start = if (compact) 12.dp else 16.dp,
                    end = if (compact) 8.dp else 12.dp,
                    top = if (compact) 6.dp else 10.dp,
                    bottom = if (compact) 6.dp else 10.dp
                )
            ) {
                Text(
                    text = activeLabel,
                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    fontFamily = selectedOption?.fontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(if (compact) 16.dp else 18.dp)
                        .graphicsLayer { rotationZ = 180f * progress }
                )
            }
        }

        if (keepPopupMounted) {
            val outlineColor = MaterialTheme.colorScheme.outlineVariant
            val selectedBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            val selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
            val normalTextColor = MaterialTheme.colorScheme.onSurface
            val checkTint = MaterialTheme.colorScheme.primary

            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = { onExpandedChange(false) },
                properties = PopupProperties(focusable = true)
            ) {
                val anchorWPx = anchorSize.width.toFloat().coerceAtLeast(with(density) { 88.dp.toPx() })
                val anchorHPx = anchorSize.height.toFloat().coerceAtLeast(with(density) { 40.dp.toPx() })
                val openRadiusPx = with(density) { 16.dp.toPx() }
                val closedRadiusPx = (anchorHPx / 2f).coerceAtLeast(with(density) { 20.dp.toPx() })
                val borderStrokePx = with(density) { 1.dp.toPx() }

                val menuWPx = measuredMenuSize.width.toFloat()
                val menuHPx = measuredMenuSize.height.toFloat()
                val ready = menuWPx > 0f && menuHPx > 0f

                val flyT = (progress / 0.46f).coerceIn(0f, 1f)
                val flyEased = FastOutSlowInEasing.transform(flyT)
                val expandT = ((progress - 0.34f) / 0.66f).coerceIn(0f, 1f)
                val expandEased = MorphExpandEasing.transform(expandT)

                val menuCx = menuWPx / 2f
                val menuCy = menuHPx / 2f
                val startRect = anchorRectInMenu ?: if (openUpward) {
                    Rect(
                        left = (menuWPx - anchorWPx).coerceAtLeast(0f),
                        top = (menuHPx - anchorHPx).coerceAtLeast(0f),
                        right = menuWPx,
                        bottom = menuHPx
                    )
                } else {
                    Rect(
                        left = (menuWPx - anchorWPx).coerceAtLeast(0f),
                        top = 0f,
                        right = menuWPx,
                        bottom = anchorHPx
                    )
                }
                val startCx = (startRect.left + startRect.right) / 2f
                val startCy = (startRect.top + startRect.bottom) / 2f
                val startW = startRect.width.coerceAtLeast(1f)
                val startH = startRect.height.coerceAtLeast(1f)

                val curCx = if (ready) lerp(startCx, menuCx, flyEased) else 0f
                val curCy = if (ready) lerp(startCy, menuCy, flyEased) else 0f
                val curW = if (ready) lerp(startW, menuWPx, expandEased).coerceAtLeast(1f) else 0f
                val curH = if (ready) lerp(startH, menuHPx, expandEased).coerceAtLeast(1f) else 0f

                val leftPx = curCx - curW / 2f
                val topPx = curCy - curH / 2f
                val rightPx = curCx + curW / 2f
                val bottomPx = curCy + curH / 2f
                val maxSafeRadius = (minOf(curW, curH) / 2f).coerceAtLeast(0f)
                val radiusPx = lerp(closedRadiusPx, openRadiusPx, expandEased).coerceAtMost(maxSafeRadius)

                val bgAlpha = if (ready) 1f else 0f
                val flyingLabelAlpha = if (ready) (1f - (expandEased / 0.42f)).coerceIn(0f, 1f) else 0f
                val contentAlpha = if (ready) ((expandEased - 0.18f) / 0.62f).coerceIn(0f, 1f) else 0f
                val shadowColor = Color.Black.copy(alpha = 0.18f * flyEased)

                val clipShape = MorphClipShape(leftPx, topPx, rightPx, bottomPx, radiusPx)

                Box(
                    modifier = Modifier
                        .padding(shadowPadDp)
                        .drawBehind {
                            if (!ready) return@drawBehind
                            val rectW = (rightPx - leftPx).coerceAtLeast(0f)
                            val rectH = (bottomPx - topPx).coerceAtLeast(0f)
                            val corner = CornerRadius(radiusPx, radiusPx)

                            if (flyEased > 0.02f) {
                                val spread = 3.dp.toPx() * (0.35f + 0.65f * expandEased)
                                val yDrop = 3.dp.toPx() * flyEased
                                drawRoundRect(
                                    color = shadowColor,
                                    topLeft = Offset(leftPx - spread * 0.4f, topPx + yDrop - spread * 0.3f),
                                    size = Size(rectW + spread * 0.8f, rectH + spread * 0.6f),
                                    cornerRadius = CornerRadius(radiusPx + spread * 0.4f, radiusPx + spread * 0.4f)
                                )
                            }

                            drawRoundRect(
                                color = menuColor.copy(alpha = bgAlpha),
                                topLeft = Offset(leftPx, topPx),
                                size = Size(rectW, rectH),
                                cornerRadius = corner
                            )
                            drawRoundRect(
                                color = outlineColor.copy(alpha = 0.38f),
                                topLeft = Offset(leftPx, topPx),
                                size = Size(rectW, rectH),
                                cornerRadius = corner,
                                style = Stroke(width = borderStrokePx)
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .widthIn(min = with(density) { anchorWPx.toDp() }.coerceAtLeast(164.dp), max = 280.dp)
                            .onSizeChanged { newSize ->
                                if (measuredMenuSize == IntSize.Zero && newSize.width > 0 && newSize.height > 0) {
                                    measuredMenuSize = newSize
                                }
                            }
                            .graphicsLayer {
                                if (ready) {
                                    shape = clipShape
                                    clip = true
                                }
                                alpha = contentAlpha
                            }
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        options.forEach { option ->
                            val isSelected = option.value == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) selectedBgColor else Color.Transparent)
                                    .clickable(enabled = expanded, role = Role.DropdownList) {
                                        onExpandedChange(false)
                                        onSelect(option.value)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option.menuLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontFamily = option.fontFamily,
                                    color = if (isSelected) selectedTextColor else normalTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = checkTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (ready && flyingLabelAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    translationX = curCx - menuCx
                                    translationY = curCy - menuCy
                                    alpha = flyingLabelAlpha
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(
                                    start = if (compact) 12.dp else 16.dp,
                                    end = if (compact) 8.dp else 12.dp
                                )
                            ) {
                                Text(
                                    text = activeLabel,
                                    style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = selectedOption?.fontFamily,
                                    color = normalTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(if (compact) 16.dp else 18.dp)
                                        .graphicsLayer { rotationZ = 180f * expandEased }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
