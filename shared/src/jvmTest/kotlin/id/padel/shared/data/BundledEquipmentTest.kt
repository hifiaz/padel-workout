package id.padel.shared.data

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Regresi: AAR TalktoFit membaca `data/equipment/<prop>.json|bin` untuk setiap
 * nama di header klip (prop, pieces, rigid, stationary). Bila file itu tidak
 * ikut di-bundle, ExerciseLibrary melempar FileNotFoundException dan pemain
 * 3D jatuh ke fallback web ("Buka di browser").
 *
 * Test ini memastikan setiap klip yang di-bundle punya seluruh file
 * equipment yang dirujuknya.
 */
class BundledEquipmentTest {

    private val assetsData: File by lazy {
        var dir: File? = File(System.getProperty("user.dir"))
        while (dir != null) {
            val candidate = File(dir, "androidApp/src/main/assets/data")
            if (candidate.isDirectory) return@lazy candidate
            dir = dir.parentFile
        }
        error("Tidak menemukan androidApp/src/main/assets/data dari ${System.getProperty("user.dir")}")
    }

    private fun headerOf(clip: File): Map<String, Any?> {
        val b = clip.readBytes()
        require(b.size > 8 && String(b, 0, 4, Charsets.US_ASCII) == "TTF1") { "Bukan TTF1: ${clip.name}" }
        val len = (b[4].toInt() and 0xFF) or
            ((b[5].toInt() and 0xFF) shl 8) or
            ((b[6].toInt() and 0xFF) shl 16) or
            ((b[7].toInt() and 0xFF) shl 24)
        val json = String(b, 8, minOf(len, b.size - 8), Charsets.UTF_8).trimStart()
        // Header bisa diikuti byte biner; ambil objek JSON pertama saja.
        val end = matchingBrace(json)
        require(end > 0) { "Header JSON rusak: ${clip.name}" }
        return MiniJson.parseObject(json.substring(0, end + 1))
    }

    private fun matchingBrace(s: String): Int {
        var depth = 0
        var inStr = false
        var esc = false
        for (i in s.indices) {
            val c = s[i]
            if (inStr) {
                when {
                    esc -> esc = false
                    c == '\\' -> esc = true
                    c == '"' -> inStr = false
                }
            } else {
                when (c) {
                    '"' -> inStr = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) return i
                    }
                }
            }
        }
        return -1
    }

    @Test
    fun everyBundledClipHasItsEquipmentFiles() {
        val clipsDir = File(assetsData, "clips")
        val clips = clipsDir.listFiles { f -> f.name.endsWith(".bin") }?.toList().orEmpty()
        assertTrue(clips.isNotEmpty(), "Tidak ada klip di $clipsDir")

        val missing = mutableListOf<String>()
        for (clip in clips) {
            val h = headerOf(clip)
            val names = mutableListOf<String>()
            (h["prop"] as? String)?.let { names += it }
            (h["stationary"] as? String)?.let { names += it }
            for (key in listOf("pieces", "rigid")) {
                (h[key] as? List<*>)?.forEach { item ->
                    // `rigid` = daftar nama string; `pieces` = [nama, x, y, z, qx, qy, qz, qw]
                    // sehingga nama equipment ada di elemen pertama tiap array.
                    when (item) {
                        is String -> names += item
                        is List<*> -> (item.firstOrNull() as? String)?.let { names += it }
                    }
                }
            }
            for (n in names) {
                for (suf in listOf(".json", ".bin")) {
                    val f = File(assetsData, "equipment/$n$suf")
                    if (!f.isFile) missing += "${clip.name} -> equipment/$n$suf"
                }
            }
        }
        assertTrue(missing.isEmpty(), "Equipment belum di-bundle:\n" + missing.take(20).joinToString("\n"))
    }
}

/** Parser JSON minimal untuk header klip (objek/array/string/number/bool/null). */
private object MiniJson {
    fun parseObject(s: String): Map<String, Any?> {
        val v = Parser(s).parseValue()
        @Suppress("UNCHECKED_CAST")
        return v as Map<String, Any?>
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun parseValue(): Any? {
            skipWs()
            return when (s[i]) {
                '{' -> parseObj()
                '[' -> parseArr()
                '"' -> parseStr()
                't' -> { i += 4; true }
                'f' -> { i += 5; false }
                'n' -> { i += 4; null }
                else -> parseNum()
            }
        }

        private fun skipWs() { while (i < s.length && s[i].isWhitespace()) i++ }

        private fun parseObj(): Map<String, Any?> {
            val m = LinkedHashMap<String, Any?>()
            i++ // {
            skipWs()
            if (s[i] == '}') { i++; return m }
            while (true) {
                skipWs()
                val k = parseStr()
                skipWs(); i++ // :
                m[k] = parseValue()
                skipWs()
                if (s[i] == ',') { i++; continue }
                i++ // }
                return m
            }
        }

        private fun parseArr(): List<Any?> {
            val l = ArrayList<Any?>()
            i++ // [
            skipWs()
            if (s[i] == ']') { i++; return l }
            while (true) {
                l += parseValue()
                skipWs()
                if (s[i] == ',') { i++; continue }
                i++ // ]
                return l
            }
        }

        private fun parseStr(): String {
            i++ // "
            val sb = StringBuilder()
            while (s[i] != '"') {
                if (s[i] == '\\') {
                    i++
                    sb.append(s[i])
                } else {
                    sb.append(s[i])
                }
                i++
            }
            i++ // "
            return sb.toString()
        }

        private fun parseNum(): Double {
            val start = i
            while (i < s.length && (s[i].isDigit() || s[i] in "-+.eE")) i++
            return s.substring(start, i).toDouble()
        }
    }
}
