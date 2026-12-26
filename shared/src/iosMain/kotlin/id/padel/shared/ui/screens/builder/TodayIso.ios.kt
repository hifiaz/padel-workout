package id.padel.shared.ui.screens.builder

import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

internal actual fun todayIso(): String =
    Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()
