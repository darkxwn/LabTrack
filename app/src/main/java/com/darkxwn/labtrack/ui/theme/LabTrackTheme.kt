package com.darkxwn.labtrack.ui.theme

import android.app.WallpaperManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppFont
import com.darkxwn.labtrack.domain.model.AppThemeMode
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.FontScaleRange
import com.darkxwn.labtrack.domain.model.PaletteStyle

private val LabTrackShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@OptIn(ExperimentalTextApi::class)
private fun variableFontFamily(resId: Int): FontFamily = FontFamily(
    Font(
        resId = resId,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = resId,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = resId,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = resId,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

private val RobotoFontFamily = variableFontFamily(R.font.roboto_variable)
private val InterFontFamily = variableFontFamily(R.font.inter_variable)
private val NunitoSansFontFamily = FontFamily(
    Font(resId = R.font.nunito_sans_regular, weight = FontWeight.Normal),
    Font(resId = R.font.nunito_sans_medium, weight = FontWeight.Medium),
    Font(resId = R.font.nunito_sans_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.nunito_sans_bold, weight = FontWeight.Bold)
)

fun fontFamilyFor(appFont: AppFont): FontFamily = when (appFont) {
    AppFont.SYSTEM -> FontFamily.Default
    AppFont.ROBOTO -> RobotoFontFamily
    AppFont.INTER -> InterFontFamily
    AppFont.NUNITO_SANS -> NunitoSansFontFamily
}

private fun buildTypography(fontFamily: FontFamily): Typography {
    if (fontFamily == FontFamily.Default) return Typography()
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}

@Composable
fun isLabTrackDarkTheme(themeMode: AppThemeMode): Boolean = when (themeMode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.LIGHT -> false
    AppThemeMode.DARK -> true
}

private val ThemeColorTransitionSpec = tween<Color>(
    durationMillis = 380,
    easing = FastOutSlowInEasing
)

@Composable
private fun animateThemeColor(target: Color): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = ThemeColorTransitionSpec,
        label = "themeColor"
    ).value

@Composable
private fun rememberAnimatedColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animateThemeColor(target.primary),
    onPrimary = animateThemeColor(target.onPrimary),
    primaryContainer = animateThemeColor(target.primaryContainer),
    onPrimaryContainer = animateThemeColor(target.onPrimaryContainer),
    inversePrimary = animateThemeColor(target.inversePrimary),
    secondary = animateThemeColor(target.secondary),
    onSecondary = animateThemeColor(target.onSecondary),
    secondaryContainer = animateThemeColor(target.secondaryContainer),
    onSecondaryContainer = animateThemeColor(target.onSecondaryContainer),
    tertiary = animateThemeColor(target.tertiary),
    onTertiary = animateThemeColor(target.onTertiary),
    tertiaryContainer = animateThemeColor(target.tertiaryContainer),
    onTertiaryContainer = animateThemeColor(target.onTertiaryContainer),
    background = animateThemeColor(target.background),
    onBackground = animateThemeColor(target.onBackground),
    surface = animateThemeColor(target.surface),
    onSurface = animateThemeColor(target.onSurface),
    surfaceVariant = animateThemeColor(target.surfaceVariant),
    onSurfaceVariant = animateThemeColor(target.onSurfaceVariant),
    surfaceTint = animateThemeColor(target.surfaceTint),
    inverseSurface = animateThemeColor(target.inverseSurface),
    inverseOnSurface = animateThemeColor(target.inverseOnSurface),
    error = animateThemeColor(target.error),
    onError = animateThemeColor(target.onError),
    errorContainer = animateThemeColor(target.errorContainer),
    onErrorContainer = animateThemeColor(target.onErrorContainer),
    outline = animateThemeColor(target.outline),
    outlineVariant = animateThemeColor(target.outlineVariant),
    scrim = animateThemeColor(target.scrim),
    surfaceBright = animateThemeColor(target.surfaceBright),
    surfaceDim = animateThemeColor(target.surfaceDim),
    surfaceContainerLowest = animateThemeColor(target.surfaceContainerLowest),
    surfaceContainerLow = animateThemeColor(target.surfaceContainerLow),
    surfaceContainer = animateThemeColor(target.surfaceContainer),
    surfaceContainerHigh = animateThemeColor(target.surfaceContainerHigh),
    surfaceContainerHighest = animateThemeColor(target.surfaceContainerHighest)
)

fun resolveWallpaperSeedColorArgb(context: Context): Long? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            val raw = dynamicLightColorScheme(context).primary.toArgb()
            BaseAccentColor.normalizeOpaqueArgb(raw.toLong())
        }.getOrElse {
            runCatching {
                val fallback = context.getColor(android.R.color.system_accent1_600)
                BaseAccentColor.normalizeOpaqueArgb(fallback.toLong())
            }.getOrNull()
        }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        runCatching {
            val wallpaperColors = WallpaperManager.getInstance(context)
                .getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            wallpaperColors?.primaryColor?.toArgb()?.let {
                BaseAccentColor.normalizeOpaqueArgb(it.toLong())
            }
        }.getOrNull()
    } else {
        null
    }
}

@Composable
fun rememberWallpaperSeedColorArgb(): Long? {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var seedArgb by remember(context, configuration) {
        mutableStateOf(resolveWallpaperSeedColorArgb(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val refreshed = resolveWallpaperSeedColorArgb(context)
                if (refreshed != seedArgb) {
                    seedArgb = refreshed
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return seedArgb
}

@Composable
fun LabTrackTheme(
    themeMode: AppThemeMode,
    pureBlack: Boolean = false,
    useDynamicColor: Boolean = true,
    useWallpaperSeedColor: Boolean = false,
    accentColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    paletteStyle: PaletteStyle = PaletteStyle.VIBRANT,
    appFont: AppFont = AppFont.SYSTEM,
    useSystemFontScale: Boolean = true,
    fontScalePercent: Int = 100,
    content: @Composable () -> Unit
) {
    val useDark = isLabTrackDarkTheme(themeMode)
    val context = LocalContext.current
    val wallpaperSeedArgb = rememberWallpaperSeedColorArgb()
    val baseDensity = LocalDensity.current
    val appliedDensity = if (useSystemFontScale) {
        baseDensity
    } else {
        Density(
            density = baseDensity.density,
            fontScale = fontScalePercent.coerceIn(FontScaleRange.MIN_PERCENT, FontScaleRange.MAX_PERCENT) / 100f
        )
    }

    val baseScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            remember(context, useDark, wallpaperSeedArgb) {
                if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
        }
        useWallpaperSeedColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            remember(context, useDark, paletteStyle, wallpaperSeedArgb) {
                val dynamicBase = if (useDark) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
                dynamicBase.withPaletteStyle(paletteStyle = paletteStyle, useDark = useDark)
            }
        }
        else -> {
            val effectiveAccentArgb = if (useWallpaperSeedColor && wallpaperSeedArgb != null) {
                wallpaperSeedArgb
            } else {
                accentColorArgb
            }
            remember(effectiveAccentArgb, useDark, paletteStyle) {
                buildAccentColorScheme(
                    accentColorArgb = effectiveAccentArgb,
                    useDark = useDark,
                    paletteStyle = paletteStyle
                )
            }
        }
    }
    val targetScheme = remember(baseScheme, useDark, pureBlack) {
        if (useDark && pureBlack) baseScheme.withPureBlackSurfaces() else baseScheme
    }
    val colorScheme = rememberAnimatedColorScheme(targetScheme)

    val typography = remember(appFont) {
        buildTypography(fontFamilyFor(appFont))
    }

    CompositionLocalProvider(LocalDensity provides appliedDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = LabTrackShapes
        ) {
            CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
                content()
            }
        }
    }
}

private fun blendColor(base: Color, overlay: Color, ratio: Float): Color =
    Color(ColorUtils.blendARGB(base.toArgb(), overlay.toArgb(), ratio.coerceIn(0f, 1f)))

private fun Color.scaleSaturation(factor: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(toArgb(), hsl)
    hsl[1] = (hsl[1] * factor).coerceIn(0f, 1f)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun Color.toGrayscale(): Color = scaleSaturation(0f)

private fun ColorScheme.withPaletteStyle(
    paletteStyle: PaletteStyle,
    useDark: Boolean
): ColorScheme = when (paletteStyle) {
    PaletteStyle.VIBRANT -> this

    PaletteStyle.TINTED -> {
        val tint = if (useDark) primaryContainer else primary
        val bgRatio = if (useDark) 0.16f else 0.06f
        val lowRatio = if (useDark) 0.18f else 0.07f
        val midRatio = if (useDark) 0.21f else 0.10f
        val highRatio = if (useDark) 0.24f else 0.13f
        val highestRatio = if (useDark) 0.28f else 0.16f
        copy(
            background = blendColor(background, tint, bgRatio),
            surface = blendColor(surface, tint, bgRatio),
            surfaceDim = blendColor(surfaceDim, tint, if (useDark) 0.14f else 0.10f),
            surfaceBright = blendColor(surfaceBright, tint, if (useDark) 0.22f else 0.04f),
            surfaceContainerLowest = blendColor(surfaceContainerLowest, tint, if (useDark) 0.12f else 0.02f),
            surfaceContainerLow = blendColor(surfaceContainerLow, tint, lowRatio),
            surfaceContainer = blendColor(surfaceContainer, tint, midRatio),
            surfaceContainerHigh = blendColor(surfaceContainerHigh, tint, highRatio),
            surfaceContainerHighest = blendColor(surfaceContainerHighest, tint, highestRatio),
            surfaceVariant = blendColor(surfaceVariant, tint, if (useDark) 0.24f else 0.14f),
            secondaryContainer = blendColor(secondaryContainer, primaryContainer, if (useDark) 0.30f else 0.35f),
            outlineVariant = blendColor(outlineVariant, primary, if (useDark) 0.18f else 0.20f)
        )
    }

    PaletteStyle.SOFT -> {
        val softPrimary = primary.scaleSaturation(0.45f)
        val softPrimaryContainer = primaryContainer.scaleSaturation(0.42f)
        val softSecondary = secondary.scaleSaturation(0.45f)
        val softSecondaryContainer = secondaryContainer.scaleSaturation(0.42f)
        val softTertiary = tertiary.scaleSaturation(0.42f)
        val softTertiaryContainer = tertiaryContainer.scaleSaturation(0.40f)
        copy(
            primary = softPrimary,
            onPrimary = contrastingContentColor(softPrimary, Color(0xFF141615), Color.White),
            primaryContainer = softPrimaryContainer,
            onPrimaryContainer = contrastingContentColor(softPrimaryContainer, Color(0xFF141615), Color(0xFFECEEEF)),
            secondary = softSecondary,
            onSecondary = contrastingContentColor(softSecondary, Color(0xFF141615), Color.White),
            secondaryContainer = softSecondaryContainer,
            onSecondaryContainer = contrastingContentColor(softSecondaryContainer, Color(0xFF141615), Color(0xFFECEEEF)),
            tertiary = softTertiary,
            onTertiary = contrastingContentColor(softTertiary, Color(0xFF141615), Color.White),
            tertiaryContainer = softTertiaryContainer,
            onTertiaryContainer = contrastingContentColor(softTertiaryContainer, Color(0xFF141615), Color(0xFFECEEEF)),
            background = background.scaleSaturation(0.32f),
            surface = surface.scaleSaturation(0.32f),
            surfaceDim = surfaceDim.scaleSaturation(0.32f),
            surfaceBright = surfaceBright.scaleSaturation(0.32f),
            surfaceContainerLowest = surfaceContainerLowest.scaleSaturation(0.32f),
            surfaceContainerLow = surfaceContainerLow.scaleSaturation(0.32f),
            surfaceContainer = surfaceContainer.scaleSaturation(0.32f),
            surfaceContainerHigh = surfaceContainerHigh.scaleSaturation(0.32f),
            surfaceContainerHighest = surfaceContainerHighest.scaleSaturation(0.32f),
            surfaceVariant = surfaceVariant.scaleSaturation(0.32f),
            outline = outline.scaleSaturation(0.35f),
            outlineVariant = outlineVariant.scaleSaturation(0.35f)
        )
    }

    PaletteStyle.MONOCHROME -> {
        val monoPrimary = if (useDark) Color(0xFFE6E6E6) else Color(0xFF242424)
        val monoPrimaryContainer = primaryContainer.toGrayscale()
        val monoSecondary = secondary.toGrayscale()
        val monoSecondaryContainer = secondaryContainer.toGrayscale()
        val monoTertiary = tertiary.toGrayscale()
        val monoTertiaryContainer = tertiaryContainer.toGrayscale()
        copy(
            primary = monoPrimary,
            onPrimary = contrastingContentColor(monoPrimary, Color(0xFF111111), Color.White),
            primaryContainer = monoPrimaryContainer,
            onPrimaryContainer = contrastingContentColor(monoPrimaryContainer, Color(0xFF111111), Color(0xFFF0F0F0)),
            inversePrimary = inversePrimary.toGrayscale(),
            secondary = monoSecondary,
            onSecondary = contrastingContentColor(monoSecondary, Color(0xFF111111), Color.White),
            secondaryContainer = monoSecondaryContainer,
            onSecondaryContainer = contrastingContentColor(monoSecondaryContainer, Color(0xFF111111), Color(0xFFF0F0F0)),
            tertiary = monoTertiary,
            onTertiary = contrastingContentColor(monoTertiary, Color(0xFF111111), Color.White),
            tertiaryContainer = monoTertiaryContainer,
            onTertiaryContainer = contrastingContentColor(monoTertiaryContainer, Color(0xFF111111), Color(0xFFF0F0F0)),
            background = background.toGrayscale(),
            onBackground = onBackground.toGrayscale(),
            surface = surface.toGrayscale(),
            onSurface = onSurface.toGrayscale(),
            surfaceVariant = surfaceVariant.toGrayscale(),
            onSurfaceVariant = onSurfaceVariant.toGrayscale(),
            surfaceTint = monoPrimary,
            inverseSurface = inverseSurface.toGrayscale(),
            inverseOnSurface = inverseOnSurface.toGrayscale(),
            surfaceDim = surfaceDim.toGrayscale(),
            surfaceBright = surfaceBright.toGrayscale(),
            surfaceContainerLowest = surfaceContainerLowest.toGrayscale(),
            surfaceContainerLow = surfaceContainerLow.toGrayscale(),
            surfaceContainer = surfaceContainer.toGrayscale(),
            surfaceContainerHigh = surfaceContainerHigh.toGrayscale(),
            surfaceContainerHighest = surfaceContainerHighest.toGrayscale(),
            outline = outline.toGrayscale(),
            outlineVariant = outlineVariant.toGrayscale()
        )
    }
}

private fun ColorScheme.withPureBlackSurfaces(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF141414),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222),
    surfaceVariant = Color(0xFF1A1A1A),
    outlineVariant = Color(0xFF2A2A2A)
)

private data class PaletteSpec(
    val primarySat: Float,
    val primaryLightnessDark: Float,
    val primaryLightnessLight: Float,
    val primaryContainerSat: Float,
    val primaryContainerLightnessDark: Float,
    val primaryContainerLightnessLight: Float,
    val secondarySat: Float,
    val secondaryLightnessDark: Float,
    val secondaryLightnessLight: Float,
    val secondaryContainerSat: Float,
    val tertiarySat: Float,
    val tertiaryHueShift: Float,
    val surfaceSat: Float,
    val darkSurfaceLightness: Float,
    val lightSurfaceLightness: Float,
    val darkContainerStep: Float,
    val lightContainerStep: Float
)

private fun paletteSpecFor(
    paletteStyle: PaletteStyle,
    seedSat: Float,
    seedLit: Float
): PaletteSpec {
    val isNeutralSeed = seedSat < 0.08f
    return when (paletteStyle) {
        PaletteStyle.VIBRANT -> {
            val primarySat = when {
                isNeutralSeed -> seedSat
                seedSat < 0.25f -> (seedSat * 1.25f).coerceAtMost(0.32f)
                else -> (seedSat * 1.35f).coerceIn(0.50f, 0.90f)
            }
            PaletteSpec(
                primarySat = primarySat,
                primaryLightnessDark = 0.74f,
                primaryLightnessLight = seedLit.coerceIn(0.28f, 0.43f),
                primaryContainerSat = (primarySat * 0.94f).coerceAtMost(0.90f),
                primaryContainerLightnessDark = 0.25f,
                primaryContainerLightnessLight = 0.89f,
                secondarySat = (primarySat * 0.48f).coerceAtMost(0.56f),
                secondaryLightnessDark = 0.74f,
                secondaryLightnessLight = 0.37f,
                secondaryContainerSat = (primarySat * 0.50f).coerceAtMost(0.58f),
                tertiarySat = (primarySat * 0.72f).coerceAtMost(0.78f),
                tertiaryHueShift = 52f,
                surfaceSat = if (isNeutralSeed) 0f else (seedSat * 0.12f).coerceIn(0.02f, 0.07f),
                darkSurfaceLightness = 0.070f,
                lightSurfaceLightness = 0.975f,
                darkContainerStep = 0.025f,
                lightContainerStep = 0.020f
            )
        }

        PaletteStyle.TINTED -> {
            val primarySat = when {
                isNeutralSeed -> seedSat
                seedSat < 0.25f -> seedSat
                else -> (seedSat * 0.95f).coerceIn(0.34f, 0.76f)
            }
            PaletteSpec(
                primarySat = primarySat,
                primaryLightnessDark = 0.68f,
                primaryLightnessLight = seedLit.coerceIn(0.27f, 0.41f),
                primaryContainerSat = (seedSat * 0.80f).coerceAtMost(0.82f),
                primaryContainerLightnessDark = 0.24f,
                primaryContainerLightnessLight = 0.86f,
                secondarySat = (seedSat * 0.42f).coerceAtMost(0.48f),
                secondaryLightnessDark = 0.72f,
                secondaryLightnessLight = 0.36f,
                secondaryContainerSat = (seedSat * 0.45f).coerceAtMost(0.52f),
                tertiarySat = (seedSat * 0.56f).coerceAtMost(0.66f),
                tertiaryHueShift = 28f,
                surfaceSat = if (isNeutralSeed) 0f else (seedSat * 0.50f).coerceIn(0.18f, 0.28f),
                darkSurfaceLightness = 0.088f,
                lightSurfaceLightness = 0.945f,
                darkContainerStep = 0.026f,
                lightContainerStep = 0.024f
            )
        }

        PaletteStyle.SOFT -> {
            val primarySat = if (isNeutralSeed) seedSat else (seedSat * 0.50f).coerceIn(0.16f, 0.40f)
            PaletteSpec(
                primarySat = primarySat,
                primaryLightnessDark = 0.74f,
                primaryLightnessLight = seedLit.coerceIn(0.36f, 0.46f),
                primaryContainerSat = (seedSat * 0.38f).coerceAtMost(0.38f),
                primaryContainerLightnessDark = 0.22f,
                primaryContainerLightnessLight = 0.91f,
                secondarySat = (seedSat * 0.26f).coerceAtMost(0.30f),
                secondaryLightnessDark = 0.73f,
                secondaryLightnessLight = 0.40f,
                secondaryContainerSat = (seedSat * 0.28f).coerceAtMost(0.34f),
                tertiarySat = (seedSat * 0.34f).coerceAtMost(0.38f),
                tertiaryHueShift = 20f,
                surfaceSat = if (isNeutralSeed) 0f else (seedSat * 0.05f).coerceIn(0.01f, 0.04f),
                darkSurfaceLightness = 0.085f,
                lightSurfaceLightness = 0.970f,
                darkContainerStep = 0.022f,
                lightContainerStep = 0.018f
            )
        }

        PaletteStyle.MONOCHROME -> PaletteSpec(
            primarySat = 0f,
            primaryLightnessDark = 0.90f,
            primaryLightnessLight = 0.14f,
            primaryContainerSat = 0f,
            primaryContainerLightnessDark = 0.22f,
            primaryContainerLightnessLight = 0.88f,
            secondarySat = 0f,
            secondaryLightnessDark = 0.72f,
            secondaryLightnessLight = 0.34f,
            secondaryContainerSat = 0f,
            tertiarySat = 0f,
            tertiaryHueShift = 0f,
            surfaceSat = 0f,
            darkSurfaceLightness = 0.070f,
            lightSurfaceLightness = 0.972f,
            darkContainerStep = 0.024f,
            lightContainerStep = 0.022f
        )
    }
}

private fun buildAccentColorScheme(
    accentColorArgb: Long,
    useDark: Boolean,
    paletteStyle: PaletteStyle
): ColorScheme {
    val normalized = BaseAccentColor.normalizeOpaqueArgb(accentColorArgb)
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL((normalized and 0xFFFFFFFFL).toInt(), hsl)
    val hue = if (paletteStyle == PaletteStyle.MONOCHROME) 0f else hsl[0]
    val spec = paletteSpecFor(paletteStyle = paletteStyle, seedSat = hsl[1], seedLit = hsl[2])
    val tertiaryHue = (hue + spec.tertiaryHueShift) % 360f

    return if (useDark) {
        val primary = hslColor(hue, spec.primarySat, spec.primaryLightnessDark)
        val primaryContainer = hslColor(hue, spec.primaryContainerSat, spec.primaryContainerLightnessDark)
        val secondary = hslColor(hue, spec.secondarySat, spec.secondaryLightnessDark)
        val secondaryContainer = hslColor(hue, spec.secondaryContainerSat, 0.24f)
        val tertiary = hslColor(tertiaryHue, spec.tertiarySat, 0.74f)
        val tertiaryContainer = hslColor(tertiaryHue, (spec.tertiarySat * 0.92f).coerceAtMost(0.75f), 0.24f)
        val surface = hslColor(hue, spec.surfaceSat, spec.darkSurfaceLightness)
        val onSurface = hslColor(hue, spec.surfaceSat * 0.55f, 0.90f)

        darkColorScheme(
            primary = primary,
            onPrimary = contrastingContentColor(primary, hslColor(hue, spec.primarySat * 0.7f, 0.12f), Color.White),
            primaryContainer = primaryContainer,
            onPrimaryContainer = contrastingContentColor(
                primaryContainer,
                hslColor(hue, spec.surfaceSat, 0.14f),
                hslColor(hue, (spec.primaryContainerSat * 0.9f).coerceAtMost(0.92f), 0.91f)
            ),
            inversePrimary = hslColor(hue, spec.primarySat * 0.9f, spec.primaryLightnessLight),
            secondary = secondary,
            onSecondary = contrastingContentColor(secondary, hslColor(hue, spec.secondarySat * 0.7f, 0.14f), Color.White),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastingContentColor(
                secondaryContainer,
                hslColor(hue, spec.surfaceSat, 0.14f),
                hslColor(hue, spec.secondaryContainerSat, 0.89f)
            ),
            tertiary = tertiary,
            onTertiary = contrastingContentColor(tertiary, hslColor(tertiaryHue, spec.tertiarySat * 0.65f, 0.14f), Color.White),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = contrastingContentColor(
                tertiaryContainer,
                hslColor(tertiaryHue, spec.surfaceSat, 0.14f),
                hslColor(tertiaryHue, spec.tertiarySat, 0.90f)
            ),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = surface,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = hslColor(hue, spec.surfaceSat * 1.2f, 0.25f),
            onSurfaceVariant = hslColor(hue, spec.surfaceSat * 0.75f, 0.76f),
            surfaceTint = primary,
            inverseSurface = hslColor(hue, spec.surfaceSat * 0.45f, 0.90f),
            inverseOnSurface = hslColor(hue, spec.surfaceSat * 0.7f, 0.16f),
            surfaceDim = hslColor(hue, spec.surfaceSat, (spec.darkSurfaceLightness - 0.015f).coerceAtLeast(0.03f)),
            surfaceBright = hslColor(hue, spec.surfaceSat * 1.15f, spec.darkSurfaceLightness + spec.darkContainerStep * 5.2f),
            surfaceContainerLowest = hslColor(hue, spec.surfaceSat, (spec.darkSurfaceLightness - 0.022f).coerceAtLeast(0.025f)),
            surfaceContainerLow = hslColor(hue, spec.surfaceSat * 1.05f, spec.darkSurfaceLightness + spec.darkContainerStep),
            surfaceContainer = hslColor(hue, spec.surfaceSat * 1.10f, spec.darkSurfaceLightness + spec.darkContainerStep * 2.0f),
            surfaceContainerHigh = hslColor(hue, spec.surfaceSat * 1.15f, spec.darkSurfaceLightness + spec.darkContainerStep * 3.1f),
            surfaceContainerHighest = hslColor(hue, spec.surfaceSat * 1.20f, spec.darkSurfaceLightness + spec.darkContainerStep * 4.2f),
            outline = hslColor(hue, spec.surfaceSat * 0.85f, 0.56f),
            outlineVariant = hslColor(hue, spec.surfaceSat * 1.05f, 0.26f)
        )
    } else {
        val primary = hslColor(hue, spec.primarySat, spec.primaryLightnessLight)
        val primaryContainer = hslColor(hue, spec.primaryContainerSat, spec.primaryContainerLightnessLight)
        val secondary = hslColor(hue, spec.secondarySat, spec.secondaryLightnessLight)
        val secondaryContainer = hslColor(hue, spec.secondaryContainerSat, 0.88f)
        val tertiary = hslColor(tertiaryHue, spec.tertiarySat, 0.39f)
        val tertiaryContainer = hslColor(tertiaryHue, (spec.tertiarySat * 0.95f).coerceAtMost(0.80f), 0.89f)
        val surface = hslColor(hue, spec.surfaceSat, spec.lightSurfaceLightness)
        val onSurface = hslColor(hue, spec.surfaceSat * 0.70f, 0.11f)

        lightColorScheme(
            primary = primary,
            onPrimary = contrastingContentColor(primary, Color(0xFF111413), Color.White),
            primaryContainer = primaryContainer,
            onPrimaryContainer = contrastingContentColor(
                primaryContainer,
                hslColor(hue, spec.primaryContainerSat, 0.14f),
                Color.White
            ),
            inversePrimary = hslColor(hue, spec.primarySat * 0.9f, spec.primaryLightnessDark),
            secondary = secondary,
            onSecondary = contrastingContentColor(secondary, Color(0xFF111413), Color.White),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = contrastingContentColor(
                secondaryContainer,
                hslColor(hue, spec.secondaryContainerSat, 0.15f),
                Color.White
            ),
            tertiary = tertiary,
            onTertiary = contrastingContentColor(tertiary, Color(0xFF111413), Color.White),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = contrastingContentColor(
                tertiaryContainer,
                hslColor(tertiaryHue, spec.tertiarySat, 0.15f),
                Color.White
            ),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002),
            background = surface,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = hslColor(hue, spec.surfaceSat * 1.35f, 0.89f),
            onSurfaceVariant = hslColor(hue, spec.surfaceSat * 0.90f, 0.28f),
            surfaceTint = primary,
            inverseSurface = hslColor(hue, spec.surfaceSat * 0.70f, 0.18f),
            inverseOnSurface = hslColor(hue, spec.surfaceSat * 0.45f, 0.94f),
            surfaceBright = hslColor(hue, spec.surfaceSat * 0.85f, (spec.lightSurfaceLightness + 0.015f).coerceAtMost(0.99f)),
            surfaceDim = hslColor(hue, spec.surfaceSat * 1.25f, spec.lightSurfaceLightness - spec.lightContainerStep * 4.5f),
            surfaceContainerLowest = hslColor(hue, spec.surfaceSat * 0.7f, 0.99f),
            surfaceContainerLow = hslColor(hue, spec.surfaceSat * 1.05f, spec.lightSurfaceLightness - spec.lightContainerStep),
            surfaceContainer = hslColor(hue, spec.surfaceSat * 1.15f, spec.lightSurfaceLightness - spec.lightContainerStep * 2.0f),
            surfaceContainerHigh = hslColor(hue, spec.surfaceSat * 1.25f, spec.lightSurfaceLightness - spec.lightContainerStep * 3.0f),
            surfaceContainerHighest = hslColor(hue, spec.surfaceSat * 1.35f, spec.lightSurfaceLightness - spec.lightContainerStep * 4.0f),
            outline = hslColor(hue, spec.surfaceSat * 0.95f, 0.46f),
            outlineVariant = hslColor(hue, spec.surfaceSat * 1.10f, 0.78f)
        )
    }
}

private fun hslColor(hue: Float, sat: Float, lit: Float): Color =
    Color(ColorUtils.HSLToColor(floatArrayOf(hue, sat.coerceIn(0f, 1f), lit.coerceIn(0f, 1f))))

private fun contrastingContentColor(
    background: Color,
    darkCandidate: Color,
    lightCandidate: Color
): Color {
    val bgArgb = background.toArgb()
    val darkContrast = ColorUtils.calculateContrast(darkCandidate.toArgb(), bgArgb)
    val lightContrast = ColorUtils.calculateContrast(lightCandidate.toArgb(), bgArgb)
    return if (darkContrast >= lightContrast) darkCandidate else lightCandidate
}
