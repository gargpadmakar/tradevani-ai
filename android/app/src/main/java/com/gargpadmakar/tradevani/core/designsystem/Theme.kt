package com.gargpadmakar.tradevani.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import com.gargpadmakar.tradevani.domain.model.ThemeMode

/** Semantic colours that Material 3 has no slot for. Every pair keeps 4.5:1 on its surface. */
@Immutable
data class ExtraColors(
    val gain: Color,
    val loss: Color,
    val paper: Color,
    val onPaper: Color,
    val orbIdle: Color,
    val orbListening: Color,
    val orbThinking: Color,
    val orbSpeaking: Color,
    val orbAwaiting: Color,
    val orbError: Color,
)

private val LightExtra = ExtraColors(
    gain = Color(0xFF059669),
    loss = Color(0xFFE11D48),
    paper = Color(0xFFFEF3C7),
    onPaper = Color(0xFF78350F),
    orbIdle = Color(0xFF6366F1),
    orbListening = Color(0xFF0284C7),
    orbThinking = Color(0xFF7C3AED),
    orbSpeaking = Color(0xFF059669),
    orbAwaiting = Color(0xFFD97706),
    orbError = Color(0xFFDC2626),
)

private val DarkExtra = ExtraColors(
    gain = Color(0xFF10B981),
    loss = Color(0xFFF43F5E),
    paper = Color(0xFF3B2A07),
    onPaper = Color(0xFFFCD34D),
    orbIdle = Color(0xFF38BDF8),
    orbListening = Color(0xFF60A5FA),
    orbThinking = Color(0xFFA78BFA),
    orbSpeaking = Color(0xFF34D399),
    orbAwaiting = Color(0xFFFBBF24),
    orbError = Color(0xFFFB7185),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEEF2FF),
    onSecondaryContainer = Color(0xFF3730A3),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF1F5F9),
    outline = Color(0xFF64748B),
    error = Color(0xFFE11D48),
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF9F1239),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = Color(0xFF818CF8),
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    background = Color(0xFF0B0F19),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0B0F19),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF060911),
    surfaceContainerLow = Color(0xFF0F172A),
    surfaceContainer = Color(0xFF141E33),
    surfaceContainerHigh = Color(0xFF1E293B),
    outline = Color(0xFF64748B),
    error = Color(0xFFF43F5E),
    errorContainer = Color(0xFF881337),
    onErrorContainer = Color(0xFFFECDD3),
)

val LocalExtraColors = staticCompositionLocalOf { LightExtra }

val MaterialTheme.extra: ExtraColors
    @Composable get() = LocalExtraColors.current

/** Whether the app is showing its dark palette: the user's choice, or the phone's own setting for "System". */
@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/** Material 3's shape scale, with the corner radii the app's cards, chips and sheets use. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp), extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TradeVaniTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = themeMode.isDark()
    val density = LocalDensity.current
    val scaled = if (largeText) Density(density.density, density.fontScale * 1.3f) else density
    CompositionLocalProvider(
        LocalExtraColors provides if (dark) DarkExtra else LightExtra,
        LocalDensity provides scaled,
    ) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = TradeVaniTypography, shapes = AppShapes, content = content)
    }
}
