package com.koledev.aircob.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.koledev.aircob.data.AircobAppearanceMode
import com.koledev.aircob.data.AircobAppearanceSettings

data class AircobPalette(
    val paper: Color,
    val ink: Color,
    val mutedInk: Color,
    val accent: Color,
    val progressTrack: Color,
    val cardSurface: Color,
    val cardOutline: Color,
    val selectedSurface: Color
)

private fun readableOnColor(color: Color): Color {
    val luminance = color.luminance()
    val blackContrast = (luminance + 0.05f) / 0.05f
    val whiteContrast = 1.05f / (luminance + 0.05f)
    return if (blackContrast >= whiteContrast) Color(0xFF17151D) else Color.White
}

private val DefaultLightPalette = AircobPalette(
    paper = Color(0xFFFCFBFE),
    ink = Color(0xFF244B68),
    mutedInk = Color(0xFF777481),
    accent = Color(0xFF2F6387),
    progressTrack = Color(0xFFE8E5EC),
    cardSurface = Color.White,
    cardOutline = Color(0xFFEAE7EF),
    selectedSurface = Color(0xFFF0EDF5)
)

private val LocalAircobPalette = compositionLocalOf { DefaultLightPalette }
val LocalAircobAppearance = compositionLocalOf { AircobAppearanceSettings.DEFAULT }

val Ink: Color @Composable get() = LocalAircobPalette.current.ink
val MutedInk: Color @Composable get() = LocalAircobPalette.current.mutedInk
val Paper: Color @Composable get() = LocalAircobPalette.current.paper
val PurpleAccent: Color @Composable get() = LocalAircobPalette.current.accent
val ProgressTrack: Color @Composable get() = LocalAircobPalette.current.progressTrack
val AircobCardSurface: Color @Composable get() = LocalAircobPalette.current.cardSurface
val AircobCardOutline: Color @Composable get() = LocalAircobPalette.current.cardOutline
val AircobSelectedSurface: Color @Composable get() = LocalAircobPalette.current.selectedSurface

@Composable
fun AircobTheme(
    appearance: AircobAppearanceSettings = AircobAppearanceSettings.DEFAULT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (appearance.mode) {
        AircobAppearanceMode.LIGHT -> false
        AircobAppearanceMode.DARK -> true
        AircobAppearanceMode.SYSTEM -> systemDark
    }
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useDynamic = appearance.dynamicColours && dynamicAvailable
    val accent = Color(appearance.accent.hex)
    val baseScheme = when {
        useDynamic && dark -> dynamicDarkColorScheme(context)
        useDynamic -> dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = accent,
            onPrimary = readableOnColor(accent),
            secondary = accent,
            onSecondary = readableOnColor(accent),
            background = if (appearance.amoledBlack) Color.Black else Color(0xFF121116),
            onBackground = Color(0xFFF2F0F7),
            surface = if (appearance.amoledBlack) Color(0xFF09090C) else Color(0xFF1C1A21),
            onSurface = Color(0xFFF2F0F7),
            surfaceVariant = if (appearance.amoledBlack) Color(0xFF17171C) else Color(0xFF292630),
            onSurfaceVariant = Color(0xFFC2BEC9),
            outline = Color(0xFF48434F),
            outlineVariant = Color(0xFF37333D)
        )
        else -> lightColorScheme(
            primary = accent,
            onPrimary = readableOnColor(accent),
            secondary = accent,
            onSecondary = readableOnColor(accent),
            background = Color(0xFFFCFBFE),
            onBackground = Color(0xFF244B68),
            surface = Color.White,
            onSurface = Color(0xFF244B68),
            surfaceVariant = Color(0xFFF0EDF5),
            onSurfaceVariant = Color(0xFF777481),
            outline = Color(0xFFB8B2C1),
            outlineVariant = Color(0xFFEAE7EF)
        )
    }
    val scheme = if (appearance.amoledBlack && dark) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color(0xFF09090C),
            surfaceVariant = Color(0xFF17171C)
        )
    } else baseScheme

    val palette = remember(scheme, accent, useDynamic, dark) {
        val activeAccent = if (useDynamic) scheme.primary else accent
        val paper = scheme.background
        val ink = scheme.onBackground
        val muted = scheme.onSurfaceVariant
        AircobPalette(
            paper = paper,
            ink = ink,
            mutedInk = muted,
            accent = activeAccent,
            progressTrack = scheme.surfaceVariant,
            cardSurface = scheme.surface,
            cardOutline = scheme.outlineVariant,
            selectedSurface = activeAccent.copy(alpha = if (dark) 0.24f else 0.12f)
        )
    }

    CompositionLocalProvider(
        LocalAircobPalette provides palette,
        LocalAircobAppearance provides appearance
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AircobTypography,
            content = content
        )
    }
}



@Composable
fun aircobShadowModifier(shape: Shape, baseElevation: Dp): Modifier {
    val appearance = LocalAircobAppearance.current
    val accent = LocalAircobPalette.current.accent
    val elevation = when {
        appearance.depthShadows -> baseElevation
        appearance.ambientGlow -> baseElevation * 0.65f
        else -> 0.dp
    }
    val glow = if (appearance.ambientGlow) accent.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.10f)
    return Modifier.shadow(elevation, shape, ambientColor = glow, spotColor = glow)
}

@Composable
fun aircobSurfaceColor(baseColor: Color): Color {
    return baseColor
}

@Composable
fun aircobSurfaceElevation(baseElevation: Dp): Dp =
    if (LocalAircobAppearance.current.depthShadows) baseElevation else 0.dp

/** Solid, opaque Aircob surface with restrained Android elevation. */
@Composable
fun aircobSurfaceModifier(
    shape: Shape = RoundedCornerShape(22.dp),
    solidColor: Color = MaterialTheme.colorScheme.surface,
    baseElevation: Dp = 2.dp
): Modifier {
    val appearance = LocalAircobAppearance.current
    val palette = LocalAircobPalette.current
    val elevation = when {
        appearance.depthShadows -> baseElevation
        appearance.ambientGlow -> baseElevation * 0.65f
        else -> 0.dp
    }
    val shadowColor = if (appearance.ambientGlow) palette.accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.10f)
    return Modifier
        .shadow(elevation, shape, ambientColor = shadowColor, spotColor = shadowColor)
        .background(solidColor, shape)
}

@Composable
fun aircobHeroBrush(): Brush {
    val appearance = LocalAircobAppearance.current
    val accent = LocalAircobPalette.current.accent
    return if (appearance.dynamicGradients) {
        val end = if (readableOnColor(accent) == Color(0xFF17151D)) {
            androidx.compose.ui.graphics.lerp(accent, Color.White, 0.16f)
        } else {
            androidx.compose.ui.graphics.lerp(accent, Color.Black, 0.28f)
        }
        Brush.linearGradient(listOf(accent, end))
    } else Brush.linearGradient(listOf(accent, accent))
}

@Composable
fun aircobAnimateColorAsState(targetValue: Color, label: String): State<Color> {
    return if (LocalAircobAppearance.current.smoothAnimations) {
        animateColorAsState(targetValue = targetValue, label = label)
    } else rememberUpdatedState(targetValue)
}

@Composable
fun aircobAnimateDpAsState(targetValue: Dp, label: String): State<Dp> {
    val effectiveTarget = if (LocalAircobAppearance.current.depthShadows) targetValue else 0.dp
    return if (LocalAircobAppearance.current.smoothAnimations) {
        animateDpAsState(targetValue = effectiveTarget, label = label)
    } else rememberUpdatedState(effectiveTarget)
}
