package id.padel.shared.ui.screens.home

import java.time.LocalTime

internal actual fun nowHour24(): Int = LocalTime.now().hour
