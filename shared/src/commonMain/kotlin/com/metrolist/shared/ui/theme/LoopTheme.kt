/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.space_grotesk
import org.jetbrains.compose.resources.Font

internal val Lime = Color(0xFFCFFF50)
private val Ink = Color(0xFF161614)
private val Paper = Color(0xFFF4F2EC)

private val LoopLightColors =
    lightColorScheme(
        primary = Ink,
        onPrimary = Lime,
        primaryContainer = Ink,
        onPrimaryContainer = Lime,
        inversePrimary = Lime,
        primaryFixed = Lime,
        primaryFixedDim = Color(0xFFB9E545),
        onPrimaryFixed = Ink,
        onPrimaryFixedVariant = Ink,
        secondary = Color(0xFF3B3D34),
        onSecondary = Paper,
        secondaryContainer = Color(0xFFE3E1D8),
        onSecondaryContainer = Ink,
        tertiary = Color(0xFFB3246A),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF9C9DF),
        onTertiaryContainer = Color(0xFF3D0A22),
        background = Lime,
        onBackground = Ink,
        surface = Lime,
        onSurface = Ink,
        surfaceVariant = Color(0xFFE6E4DA),
        onSurfaceVariant = Color(0xFF45483A),
        surfaceTint = Lime,
        inverseSurface = Ink,
        inverseOnSurface = Paper,
        outline = Color(0xFF5F634F),
        outlineVariant = Color(0xFFC9C8BC),
        surfaceBright = Lime,
        surfaceDim = Color(0xFFB9E545),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF8F6F1),
        surfaceContainer = Paper,
        surfaceContainerHigh = Color(0xFFECEAE2),
        surfaceContainerHighest = Color(0xFFE3E1D8),
    )

private val LoopDarkColors =
    darkColorScheme(
        primary = Lime,
        onPrimary = Ink,
        primaryContainer = Color(0xFF3A4718),
        onPrimaryContainer = Lime,
        inversePrimary = Ink,
        primaryFixed = Lime,
        primaryFixedDim = Color(0xFFB9E545),
        onPrimaryFixed = Ink,
        onPrimaryFixedVariant = Ink,
        secondary = Color(0xFFC9CCBD),
        onSecondary = Ink,
        secondaryContainer = Color(0xFF34342F),
        onSecondaryContainer = Paper,
        tertiary = Color(0xFFEF5DA0),
        onTertiary = Ink,
        tertiaryContainer = Color(0xFF5C1D3C),
        onTertiaryContainer = Color(0xFFF9C9DF),
        background = Ink,
        onBackground = Paper,
        surface = Ink,
        onSurface = Paper,
        surfaceVariant = Color(0xFF34342F),
        onSurfaceVariant = Color(0xFFA9A99F),
        surfaceTint = Ink,
        inverseSurface = Paper,
        inverseOnSurface = Ink,
        outline = Color(0xFF7C7C72),
        outlineVariant = Color(0xFF34342F),
        surfaceBright = Color(0xFF34342F),
        surfaceDim = Ink,
        surfaceContainerLowest = Color(0xFF0F0F0E),
        surfaceContainerLow = Color(0xFF1C1C1A),
        surfaceContainer = Color(0xFF22221F),
        surfaceContainerHigh = Color(0xFF2A2A26),
        surfaceContainerHighest = Color(0xFF34342F),
    )

private val LoopPureBlackColors =
    LoopDarkColors.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceTint = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0D0D0C),
        surfaceContainer = Ink,
        surfaceContainerHigh = Color(0xFF1E1E1B),
        surfaceContainerHighest = Color(0xFF282824),
    )

val LoopInkColors = LoopDarkColors.copy(surfaceContainer = Ink)

fun loopColorScheme(
    isDark: Boolean,
    pureBlack: Boolean = false,
): ColorScheme =
    when {
        !isDark -> LoopLightColors
        pureBlack -> LoopPureBlackColors
        else -> LoopDarkColors
    }

@Composable
fun spaceGroteskFontFamily(): FontFamily =
    FontFamily(
        listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { weight ->
            Font(Res.font.space_grotesk, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
        },
    )
