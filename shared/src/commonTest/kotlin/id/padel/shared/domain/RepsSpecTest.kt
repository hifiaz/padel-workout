package id.padel.shared.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class RepsSpecTest {

    @Test
    fun parse_plainCount() {
        assertEquals(RepsSpec(8, timed = false, perSide = false), RepsSpecCodec.parse("8"))
    }

    @Test
    fun parse_perSide() {
        assertEquals(RepsSpec(10, timed = false, perSide = true), RepsSpecCodec.parse("10/sisi"))
    }

    @Test
    fun parse_timed() {
        assertEquals(RepsSpec(20, timed = true, perSide = false), RepsSpecCodec.parse("20 detik"))
        assertEquals(RepsSpec(30, timed = true, perSide = true), RepsSpecCodec.parse("30 detik/sisi"))
    }

    @Test
    fun parse_stepsAndMeters() {
        assertEquals(RepsSpec(20, timed = false, perSide = false, unitLabel = "langkah"), RepsSpecCodec.parse("20 langkah"))
        assertEquals(RepsSpec(30, timed = false, perSide = true, unitLabel = "m"), RepsSpecCodec.parse("30 m/sisi"))
    }

    @Test
    fun parse_english() {
        assertEquals(RepsSpec(10, timed = false, perSide = true), RepsSpecCodec.parse("10/side"))
        assertEquals(RepsSpec(45, timed = true, perSide = false), RepsSpecCodec.parse("45 sec"))
    }

    @Test
    fun format_roundTrip() {
        assertEquals("8", RepsSpecCodec.format(RepsSpec(8, false, false), indonesian = true))
        assertEquals("10 /sisi", RepsSpecCodec.format(RepsSpec(10, false, true), indonesian = true))
        assertEquals("20 detik", RepsSpecCodec.format(RepsSpec(20, true, false), indonesian = true))
        assertEquals("10 /side", RepsSpecCodec.format(RepsSpec(10, false, true), indonesian = false))
    }
}
