package id.padel.shared.ui.strings

import id.padel.shared.data.repo.AppLanguage
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StringsTest {
    @AfterTest fun reset() { Strings.language = AppLanguage.INDONESIAN }

    @Test fun settingsTitleBilingual() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("Pengaturan", Strings.settingsTitle)
        Strings.language = AppLanguage.ENGLISH
        assertEquals("Settings", Strings.settingsTitle)
    }

    @Test fun resumeLastIncludesName() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("Terakhir: Sesi A", Strings.resumeLast("Sesi A"))
        Strings.language = AppLanguage.ENGLISH
        assertEquals("Last: Sesi A", Strings.resumeLast("Sesi A"))
    }

    @Test fun quickCountsFormatted() {
        Strings.language = AppLanguage.INDONESIAN
        assertEquals("680 latihan", Strings.quickLibrarySub(680))
        assertEquals("5 program", Strings.quickProgramsSub(5))
        Strings.language = AppLanguage.ENGLISH
        assertEquals("680 exercises", Strings.quickLibrarySub(680))
        assertEquals("5 programs", Strings.quickProgramsSub(5))
    }
}
