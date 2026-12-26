package id.padel.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet padel: hijau lapangan (primary) + oranye bola (secondary).
private val CourtGreen = Color(0xFF2E7D46)
private val CourtGreenDim = Color(0xFF1B4D2A)
private val BallOrange = Color(0xFFF5921D)
private val BallOrangeDim = Color(0xFFB86410)
private val CourtBlue = Color(0xFF3A7CA5) // glass/backwall
private val SurfaceDark = Color(0xFF141B16)
private val SurfaceContainer = Color(0xFF1E2721)
private val LineWhite = Color(0xFFE8EFE9)

/** Skema gelap default (dark-first app). */
private val PadelDarkScheme: ColorScheme = darkColorScheme(
    primary = CourtGreen,
    onPrimary = LineWhite,
    primaryContainer = CourtGreenDim,
    onPrimaryContainer = LineWhite,
    secondary = BallOrange,
    onSecondary = Color(0xFF241505),
    secondaryContainer = BallOrangeDim,
    onSecondaryContainer = LineWhite,
    tertiary = CourtBlue,
    background = SurfaceDark,
    onBackground = LineWhite,
    surface = SurfaceDark,
    onSurface = LineWhite,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = Color(0xFFBDC8BF),
    error = Color(0xFFCF6679),
)

/** Skema terang (opsional, dipakai bila user pilih light di masa depan). */
private val PadelLightScheme: ColorScheme = darkColorScheme(
    primary = CourtGreen,
    secondary = BallOrange,
    background = Color(0xFFFAFBF8),
)

@Composable
fun AppTheme(
    dark: Boolean = true, // dark default sesuai keputusan desain
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) PadelDarkScheme else PadelLightScheme,
        content = content,
    )
}
