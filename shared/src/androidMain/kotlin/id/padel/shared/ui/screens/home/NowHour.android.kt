package id.padel.shared.ui.screens.home

import java.util.Calendar

internal actual fun nowHour24(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
