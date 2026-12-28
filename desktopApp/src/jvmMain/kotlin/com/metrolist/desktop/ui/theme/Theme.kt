/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.desktop.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.utils.DesktopFontManager
import com.metrolist.desktop.utils.MatugenColors
import com.metrolist.shared.settings.FontOption
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.LoopInkColors
import com.metrolist.shared.ui.theme.MetrolistTypography
import com.metrolist.shared.ui.theme.currentAppLocaleList
import com.metrolist.shared.ui.theme.loopColorScheme
import com.metrolist.shared.ui.theme.spaceGroteskFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.metrolist.shared.ui.theme.MetrolistTheme as SharedMetrolistTheme

/** Ink surfaces with lime accents, which the player bar and search field keep on the light theme's lime background. */
@Composable
fun InkTheme(content: @Composable () -> Unit) {
    val keepScheme = Settings.shared.getCurrentThemeIsDark() || MatugenColors.palette != null
    MaterialTheme(
        colorScheme = if (keepScheme) MaterialTheme.colorScheme else LoopInkColors,
        content = content,
    )
}

private const val SPACE_GROTESK = "composeResources/com.metrolist.shared.generated.resources/font/space_grotesk.ttf"

/** Draws lyrics in the font selected in settings; the interface itself always prefers Space Grotesk. */
@Composable
fun LyricsFontTheme(content: @Composable () -> Unit) {
    MaterialTheme(typography = appTypography(interfaceText = false), content = content)
}

@Composable
private fun appFontFamily(
    systemFamily: FontFamily,
    languageTag: String,
): FontFamily {
    val option = Settings.shared.appFont
    val revision = DesktopFontManager.revision
    val family by produceState(systemFamily, option, revision, systemFamily to languageTag) {
        value = systemFamily
        if (option != FontOption.SYSTEM) {
            value =
                withContext(Dispatchers.IO) {
                    // Compose does not pass TextStyle locales to Skia; keep the locale-matched system font as the fallback.
                    DesktopFontManager
                        .loadFontFamily(option)
                        ?.takeIf { DesktopFontManager.supportsLanguage(option, languageTag) }
                        ?: systemFamily
                }
        }
    }
    return family
}

@Composable
private fun appTypography(interfaceText: Boolean): Typography {
    val localeList = currentAppLocaleList()
    val sharedTypography = MetrolistTypography(localeList)
    val systemFamily = sharedTypography.bodyLarge.fontFamily ?: FontFamily.Default
    val languageTag = localeList[0].toLanguageTag()
    val useSpaceGrotesk =
        interfaceText && remember(languageTag) { DesktopFontManager.bundledFontSupportsLanguage(SPACE_GROTESK, languageTag) }
    val family = if (useSpaceGrotesk) spaceGroteskFontFamily() else appFontFamily(systemFamily, languageTag)
    return Typography(
        fontFamily = family,
        displayLarge = sharedTypography.displayLarge.copy(fontFamily = family),
        displayMedium = sharedTypography.displayMedium.copy(fontFamily = family),
        displaySmall = sharedTypography.displaySmall.copy(fontFamily = family),
        headlineLarge = sharedTypography.headlineLarge.copy(fontFamily = family),
        headlineMedium = sharedTypography.headlineMedium.copy(fontFamily = family),
        headlineSmall = sharedTypography.headlineSmall.copy(fontFamily = family),
        titleLarge = sharedTypography.titleLarge.copy(fontFamily = family),
        titleMedium = sharedTypography.titleMedium.copy(fontFamily = family),
        titleSmall = sharedTypography.titleSmall.copy(fontFamily = family),
        bodyLarge = sharedTypography.bodyLarge.copy(fontFamily = family),
        bodyMedium = sharedTypography.bodyMedium.copy(fontFamily = family),
        bodySmall = sharedTypography.bodySmall.copy(fontFamily = family),
        labelLarge = sharedTypography.labelLarge.copy(fontFamily = family),
        labelMedium = sharedTypography.labelMedium.copy(fontFamily = family),
        labelSmall = sharedTypography.labelSmall.copy(fontFamily = family),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistTheme(
    seedColor: Color = UiState.seedColor,
    pureBlack: Boolean = Settings.shared.isPureBlackTheme(),
    content: @Composable () -> Unit,
) {
    val isDark = Settings.shared.getCurrentThemeIsDark()
    val matugen = MatugenColors.palette

    SharedMetrolistTheme(
        seedColor = seedColor,
        darkTheme = isDark,
        pureBlack = pureBlack,
        seedFromArtwork = UiState.seedFromArtwork,
        colorScheme = matugen?.let { if (isDark) it.dark else it.light },
    ) {
        val resolvedScheme =
            when {
                matugen != null -> MaterialTheme.colorScheme
                else -> loopColorScheme(isDark, pureBlack)
            }
        MaterialExpressiveTheme(
            colorScheme = resolvedScheme,
            shapes = MaterialTheme.shapes,
            typography = appTypography(interfaceText = true),
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}
