package id.padel.shared.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.ui.components.BallButton
import id.padel.shared.ui.strings.Strings

/**
 * Onboarding 3 halaman sebelum Home. Swipe/ketuk Lanjut; Lewati untuk langsung masuk.
 * Selesai → [onDone] (menandai settings "onboarded").
 */
@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }

    val titles = listOf(Strings.onb1Title, Strings.onb2Title, Strings.onb3Title)
    val bodies = listOf(Strings.onb1Body, Strings.onb2Body, Strings.onb3Body)

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        // Bar atas: langkah + Lewati
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "0" + (page + 1),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                " / 03",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            Text(
                Strings.onbSkip,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(onClick = onDone).padding(8.dp),
            )
        }

        // Ilustrasi abstrak (persegi lapangan + garis net + bola)
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            OnboardingArt(page)
        }

        // Teks halaman (transisi halus)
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
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    bodies[p],
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // Dots
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(3) { i ->
                Box(
                    Modifier
                        .padding(horizontal = 5.dp)
                        .size(if (i == page) 22.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == page) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        BallButton(
            label = if (page < 2) Strings.onbNext else Strings.onbDone,
            onClick = { if (page < 2) page++ else onDone() },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.navigationBarsPadding().height(12.dp))
    }
}

/** Ilustrasi vektor sederhana per halaman: motif lapangan malam + bola lime. */
@Composable
private fun OnboardingArt(page: Int) {
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val line = MaterialTheme.colorScheme.outlineVariant
    val ball = MaterialTheme.colorScheme.primary

    Box(
        Modifier
            .size(width = 260.dp, height = 220.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(surface),
        contentAlignment = Alignment.Center,
    ) {
        when (page) {
            0 -> {
                // Lapangan + garis net, bola lime di depan
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                    drawLine(
                        line,
                        Offset(0f, size.height / 2),
                        Offset(size.width, size.height / 2),
                        strokeWidth = 3f,
                    )
                    repeat(11) { i ->
                        val x = size.width * (i + 1) / 12f
                        drawLine(
                            line.copy(alpha = 0.6f),
                            Offset(x, size.height * 0.2f),
                            Offset(x, size.height * 0.8f),
                            strokeWidth = 2f,
                        )
                    }
                }
                Box(
                    Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(ball),
                )
            }
            1 -> {
                // Tiga kartu program bertumpuk
                Column {
                    Box(Modifier.size(width = 150.dp, height = 40.dp).clip(RoundedCornerShape(14.dp)).background(line.copy(alpha = 0.5f)))
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.size(width = 190.dp, height = 40.dp).clip(RoundedCornerShape(14.dp)).background(line.copy(alpha = 0.8f)))
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.size(width = 230.dp, height = 40.dp).clip(RoundedCornerShape(14.dp)).background(ball))
                }
            }
            else -> {
                // Grafik batang naik
                val bars = listOf(0.4f, 0.55f, 0.45f, 0.7f, 0.85f, 1f)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    bars.forEachIndexed { i, h ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height((110 * h).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(if (i == bars.lastIndex) ball else line.copy(alpha = 0.7f)),
                        )
                    }
                }
            }
        }
    }
}
