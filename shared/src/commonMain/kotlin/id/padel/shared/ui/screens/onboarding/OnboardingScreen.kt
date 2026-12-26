package id.padel.shared.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.ui.components.BallButton
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime
import id.padel.shared.ui.theme.CourtGlass
import id.padel.shared.ui.theme.LineWhite

/**
 * Onboarding 3 halaman sebelum Home — kontras tinggi:
 * kartu ilustrasi kaca biru dengan teks Putih di dalamnya, judul & isi
 * selalu Putih/abu-terang eksplisit di latar malam.
 */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }

    val titles = listOf(Strings.onb1Title, Strings.onb2Title, Strings.onb3Title)
    val bodies = listOf(Strings.onb1Body, Strings.onb2Body, Strings.onb3Body)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            // Bar atas: langkah + Lewati (warna eksplisit)
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "0" + (page + 1),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BallLime,
                )
                Text(
                    " / 03",
                    style = MaterialTheme.typography.titleMedium,
                    color = LineWhite.copy(alpha = 0.6f),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    Strings.onbSkip,
                    style = MaterialTheme.typography.labelLarge,
                    color = LineWhite.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onDone)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            // Kartu ilustrasi: panel kaca biru (gradient) — menempati sisa ruang
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .height(340.dp)
                    .padding(top = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                OnboardingArt(page)
            }

            Spacer(Modifier.height(28.dp))

            // Teks halaman — warna eksplisit terang
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                },
                label = "onbText",
            ) { p ->
                Column {
                    Text(
                        titles[p],
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = LineWhite,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        bodies[p],
                        style = MaterialTheme.typography.bodyLarge,
                        color = LineWhite.copy(alpha = 0.78f),
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Dots + tombol satu baris
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .padding(horizontal = 5.dp)
                            .size(width = if (i == page) 24.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (i == page) BallLime else LineWhite.copy(alpha = 0.25f)),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            BallButton(
                label = if (page < 2) Strings.onbNext else Strings.onbDone,
                onClick = { if (page < 2) page++ else onDone() },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.navigationBarsPadding().height(16.dp))
        }
    }
}

/** Ilustrasi per halaman: panel kaca biru malam dengan elemen lime — teks tak diperlukan. */
@Composable
private fun OnboardingArt(page: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        CourtGlass.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ),
            )
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center,
    ) {
        val line = LineWhite.copy(alpha = 0.35f)
        when (page) {
            0 -> {
                // Lapangan + net + bola lime besar di depan
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(340.dp)) {
                    drawLine(
                        line,
                        Offset(0f, size.height * 0.62f),
                        Offset(size.width, size.height * 0.62f),
                        strokeWidth = 4f,
                    )
                    repeat(13) { i ->
                        val x = size.width * (i + 1) / 14f
                        drawLine(
                            line.copy(alpha = 0.55f),
                            Offset(x, size.height * 0.34f),
                            Offset(x, size.height * 0.9f),
                            strokeWidth = 2.5f,
                        )
                    }
                }
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(BallLime, BallLime.copy(alpha = 0.75f))),
                        ),
                )
            }
            1 -> {
                // Tiga kartu program bertumpuk, yang depan lime
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(width = 150.dp, height = 44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(line.copy(alpha = 0.45f)),
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.size(width = 195.dp, height = 44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(line.copy(alpha = 0.75f)),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.size(width = 240.dp, height = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BallLime),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("▶", color = id.padel.shared.ui.theme.OnBall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.size(10.dp))
                        Box(
                            Modifier.size(width = 120.dp, height = 12.dp)
                                .clip(CircleShape)
                                .background(id.padel.shared.ui.theme.OnBall.copy(alpha = 0.35f)),
                        )
                    }
                }
            }
            else -> {
                // Grafik batang naik + angka
                val bars = listOf(0.4f, 0.55f, 0.45f, 0.7f, 0.85f, 1f)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    bars.forEachIndexed { i, h ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height((150 * h).dp)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .background(
                                    if (i == bars.lastIndex) BallLime
                                    else line.copy(alpha = 0.7f),
                                ),
                        )
                    }
                }
            }
        }
    }
}
