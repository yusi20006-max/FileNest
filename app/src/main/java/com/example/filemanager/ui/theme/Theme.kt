package com.example.filemanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.filemanager.R
import com.example.filemanager.ui.settings.ThemeMode

private val DastkhatFont = FontFamily(
    Font(R.font.dastkhat_regular, FontWeight.Normal),
    Font(R.font.dastkhat_bold, FontWeight.Bold)
)

private val BaseTypography = Typography()
private val DastkhatTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = DastkhatFont),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = DastkhatFont),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = DastkhatFont),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = DastkhatFont),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = DastkhatFont),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = DastkhatFont),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = DastkhatFont),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = DastkhatFont),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = DastkhatFont),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = DastkhatFont),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = DastkhatFont),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = DastkhatFont),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = DastkhatFont),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = DastkhatFont),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = DastkhatFont)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF174EA6),
    onPrimary = Color.White,
    secondary = Color(0xFF315FAD),
    tertiary = Color(0xFF7656B8),
    background = Color(0xFFF5F7FC),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9EEF8),
    outline = Color(0xFFD1D9E8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FB8FF),
    onPrimary = Color(0xFF06132E),
    secondary = Color(0xFF236BFF),
    onSecondary = Color.White,
    tertiary = Color(0xFF9B83E8),
    background = Color(0xFF02040A),
    onBackground = Color(0xFFEFF4FF),
    surface = Color(0xFF07132B),
    onSurface = Color(0xFFEFF4FF),
    surfaceVariant = Color(0xFF0B152A),
    onSurfaceVariant = Color(0xFF8999B5),
    outline = Color(0xFF182743),
    surfaceTint = Color.Transparent
)

@Composable
fun FileNestTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DastkhatTypography,
        content = content
    )
}
