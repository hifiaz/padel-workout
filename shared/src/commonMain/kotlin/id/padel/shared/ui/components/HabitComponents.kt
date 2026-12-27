package id.padel.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.padel.shared.data.DailyTip
import id.padel.shared.domain.StreakSummary
import id.padel.shared.ui.strings.Strings
import id.padel.shared.ui.theme.BallLime

/** Kartu streak di Beranda: "N hari berturut-turut" + status hari ini. */
@Composable
fun StreakCard(summary: StreakSummary, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (summary.didToday) "🔥" else "🎾",
                style = MaterialTheme.typography.headlineSmall,
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    if (summary.current > 0) Strings.streakDays(summary.current)
                    else Strings.streakNoHistory,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    when {
                        summary.didToday -> Strings.streakDayDone
                        summary.current > 0 -> Strings.streakKeepGoing
                        else -> Strings.streakStart
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Kartu tips harian (dwibahasa). */
@Composable
fun TipCard(tip: DailyTip, indonesian: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                Strings.tipToday,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 1.5f,
                color = BallLime,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (indonesian) tip.id else tip.en,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Kalender 30 hari (6 baris × 5 kolom) di tab Progres. */
@Composable
fun StreakHeatmap(summary: StreakSummary, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(
            Strings.streakHeatTitle,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 1.5f,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        val cells = summary.heat.takeLast(30)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            cells.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { day ->
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (day.trained) BallLime else MaterialTheme.colorScheme.surfaceVariant),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            Strings.streakLongest(summary.longest),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
