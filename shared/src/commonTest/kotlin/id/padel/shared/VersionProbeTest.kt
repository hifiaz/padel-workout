package id.padel.shared.di

import kotlin.test.Test
import kotlin.test.assertEquals

class VersionProbeTest {
    @Test
    fun appNameIsSet() {
        assertEquals("Padel Workout", VersionProbe.APP_NAME)
    }
}
