package id.padel.shared.ui.screens.home

import kotlinx.datetime.TimeZone
import kotlinx.datetime.offsetAt
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal actual fun nowHour24(): Int {
    val instant = Clock.System.now()
    val zoneOffset = TimeZone.currentSystemDefault().offsetAt(instant)
    return ((instant.epochSeconds + zoneOffset.totalSeconds) / 3600 % 24).toInt()
}
