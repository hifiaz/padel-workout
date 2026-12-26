package id.padel.shared.data.repo

import kotlin.time.Clock

internal actual fun currentEpochMillis(): Long = Clock.System.now().toEpochMilliseconds()
