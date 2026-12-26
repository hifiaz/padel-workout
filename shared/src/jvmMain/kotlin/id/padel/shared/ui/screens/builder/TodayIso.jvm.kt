package id.padel.shared.ui.screens.builder

import java.time.LocalDate

internal actual fun todayIso(): String = LocalDate.now().toString()
