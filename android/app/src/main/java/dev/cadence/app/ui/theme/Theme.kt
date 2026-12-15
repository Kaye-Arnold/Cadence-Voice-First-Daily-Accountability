package dev.cadence.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.cadence.app.R

private val DisplayFont = FontFamily(Font(R.font.bebas_neue))
private val BodyFont = FontFamily(Font(R.font.dm_sans))

private val LightColors = lightColorScheme(
    primary = CadencePrimary,
    onPrimary = CadenceOnPrimary,
    primaryContainer = CadencePrimaryContainer,
    onPrimaryContainer = CadenceOnPrimaryContainer,
    secondary = CadenceSecondary,
    onSecondary = CadenceOnSecondary,
    secondaryContainer = CadenceSecondaryContainer,
    onSecondaryContainer = CadenceOnPrimaryContainer,
    tertiary = CadenceTertiary,
    onTertiary = CadenceOnTertiary,
    tertiaryContainer = CadenceTertiaryContainer,
    onTertiaryContainer = CadenceOnPrimaryContainer,
    surface = CadenceSurface,
    surfaceVariant = CadenceSurfaceContainer,
    onSurface = CadenceOnSurface,
    onSurfaceVariant = CadenceOnSurfaceVariant,
    outline = CadenceOutline,
    outlineVariant = CadenceOutlineVariant,
    background = CadenceSurface,
    onBackground = CadenceOnSurface,
    error = androidx.compose.ui.graphics.Color(0xFFBA1A1A)
)

private val DarkColors = darkColorScheme(
    primary = CadenceDarkPrimary,
    onPrimary = CadenceDarkOnPrimary,
    primaryContainer = CadenceDarkPrimaryContainer,
    onPrimaryContainer = CadenceDarkOnPrimaryContainer,
    secondary = CadenceDarkSecondary,
    onSecondary = CadenceDarkOnSecondary,
    secondaryContainer = CadenceDarkSecondaryContainer,
    onSecondaryContainer = CadenceDarkOnSurface,
    tertiary = CadenceDarkTertiary,
    onTertiary = CadenceDarkOnTertiary,
    tertiaryContainer = CadenceDarkTertiaryContainer,
    onTertiaryContainer = CadenceDarkOnSurface,
    surface = CadenceDarkSurface,
    surfaceVariant = CadenceDarkSurfaceContainer,
    onSurface = CadenceDarkOnSurface,
    onSurfaceVariant = CadenceDarkOnSurfaceVariant,
    outline = CadenceDarkOutline,
    outlineVariant = CadenceDarkOutlineVariant,
    background = CadenceDarkSurface,
    onBackground = CadenceDarkOnSurface,
    error = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
)

private val CadenceTypography = Typography(
    displayLarge = TextStyle(fontFamily = DisplayFont, fontSize = 56.sp, lineHeight = 58.sp, letterSpacing = 0.5.sp),
    displayMedium = TextStyle(fontFamily = DisplayFont, fontSize = 48.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = DisplayFont, fontSize = 40.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = DisplayFont, fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = 0.3.sp),
    headlineMedium = TextStyle(fontFamily = DisplayFont, fontSize = 32.sp, lineHeight = 36.sp),
    headlineSmall = TextStyle(fontFamily = DisplayFont, fontSize = 27.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = BodyFont, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BodyFont, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = BodyFont, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.8.sp)
)

/** mode: "system", "light" or "dark". Design palettes deliberately avoid Android dynamic colors. */
@Composable
fun CadenceTheme(mode: String = "system", content: @Composable () -> Unit) {
    val dark = when (mode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = CadenceTypography, content = content)
}
