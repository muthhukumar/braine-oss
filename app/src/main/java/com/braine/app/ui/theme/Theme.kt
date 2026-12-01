package com.braine.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object BrainColors {
    val Bg = Color(0xFF0E1016)
    val Surface = Color(0xFF171A24)
    val SurfaceHigh = Color(0xFF212636)
    val Outline = Color(0xFF2E3448)
    val Text = Color(0xFFE9ECF5)
    val TextDim = Color(0xFF9AA1B8)

    val Violet = Color(0xFF8B7CFF)
    val Teal = Color(0xFF4DD7C0)
    val Sky = Color(0xFF5AB4FF)
    val Amber = Color(0xFFFFB84D)
    val Rose = Color(0xFFFF6B8B)
    val Green = Color(0xFF5BE38A)
    val Red = Color(0xFFFF5C5C)
    val Flame = Color(0xFFFF8A3D)
}

private val scheme = darkColorScheme(
    primary = BrainColors.Violet,
    onPrimary = Color(0xFF14102E),
    secondary = BrainColors.Teal,
    onSecondary = Color(0xFF062520),
    tertiary = BrainColors.Amber,
    background = BrainColors.Bg,
    onBackground = BrainColors.Text,
    surface = BrainColors.Surface,
    onSurface = BrainColors.Text,
    surfaceVariant = BrainColors.SurfaceHigh,
    onSurfaceVariant = BrainColors.TextDim,
    surfaceContainer = BrainColors.Surface,
    surfaceContainerHigh = BrainColors.SurfaceHigh,
    surfaceContainerHighest = BrainColors.SurfaceHigh,
    outline = BrainColors.Outline,
    error = BrainColors.Red,
)

private val base = Typography()
private val typography = base.copy(
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun BraineTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
