package id.padel.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import padel_workout.shared.generated.resources.Res
import padel_workout.shared.generated.resources.spacegrotesk

// ─────────────────────────────────────────────────────────────────────────────
// "NIGHT COURT" — lapangan padel kaca di malam hari.
// Rumput biru lapangan malam, kaca biru, dan bola padel kuning-lime menyala
// sebagai warna aksi: semua CTA "putar/latihan" memakai warna bola.
// ─────────────────────────────────────────────────────────────────────────────

// Latar: biru-malam, bukan hitam pekat — lapangan di bawah lampu sorot.
val CourtNight = Color(0xFF0B1420)
val CourtSurface = Color(0xFF121E2E)
val CourtSurfaceHigh = Color(0xFF1A2940)
val CourtGlass = Color(0xFF6FB7FF) // panel kaca lapangan
val BallLime = Color(0xFFE0FF4F) // bola padel — warna aksi utama
val BallLimeDim = Color(0xFFB8CC33)
val OnBall = Color(0xFF10240A) // teks di atas bola: hijau tua pekat
val LineWhite = Color(0xFFEAF2FB)
val MutedText = Color(0xFF9DB2C9)
val NetLine = Color(0xFF22344E) // garis "net" tipis
val ErrorCoral = Color(0xFFFF7A7A)

/** Skema gelap tunggal (dark-first). */
private val NightCourtScheme: ColorScheme = darkColorScheme(
    primary = BallLime,
    onPrimary = OnBall,
    primaryContainer = Color(0xFF2E3D14),
    onPrimaryContainer = BallLime,
    secondary = CourtGlass,
    onSecondary = Color(0xFF08213A),
    secondaryContainer = Color(0xFF173A5E),
    onSecondaryContainer = Color(0xFFC8E2FF),
    tertiary = BallLimeDim,
    background = CourtNight,
    onBackground = LineWhite,
    surface = CourtNight,
    onSurface = LineWhite,
    surfaceVariant = CourtSurface,
    onSurfaceVariant = MutedText,
    surfaceContainer = CourtSurface,
    surfaceContainerHigh = CourtSurfaceHigh,
    outline = NetLine,
    outlineVariant = NetLine,
    error = ErrorCoral,
)

@Composable
private fun nightFontFamily(): FontFamily = FontFamily(
    Font(Res.font.spacegrotesk, weight = FontWeight.Light),
    Font(Res.font.spacegrotesk, weight = FontWeight.Normal),
    Font(Res.font.spacegrotesk, weight = FontWeight.Medium),
    Font(Res.font.spacegrotesk, weight = FontWeight.SemiBold),
    Font(Res.font.spacegrotesk, weight = FontWeight.Bold),
)

@Composable
private fun nightTypography(): Typography {
    val base = Typography()
    val sg = nightFontFamily()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = sg, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = sg, fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontFamily = sg, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = sg, fontWeight = FontWeight.Medium),
    )
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NightCourtScheme,
        typography = nightTypography(),
    ) {
        // Teks tanpa warna eksplisit (mis. di luar Surface/Scaffold) tetap terang
        // di tema gelap — bukan hitam bawaan Compose.
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides NightCourtScheme.onBackground,
            content = content,
        )
    }
}
