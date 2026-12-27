package id.padel.shared.data

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Validasi aset: SEMUA latihan di katalog harus punya klip 3D male
 * ter-bundle di APK; kalau tidak, pemain jatuh ke web.
 */
class BundledClipIdsTest {

    private fun assetsDataDir(): File {
        var dir = File(System.getProperty("user.dir")).absoluteFile
        while (!File(dir, "androidApp/src/main/assets/data/catalog.json").exists()) {
            dir = dir.parentFile ?: error("tidak menemukan androidApp/src/main/assets/data")
        }
        return File(dir, "androidApp/src/main/assets/data")
    }

    @Test
    fun everyCatalogExerciseHasBundledMaleClip() {
        val data = assetsDataDir()
        val ids = CatalogParser.parse(File(data, "catalog.json").readText()).map { it.id }
        assertTrue(ids.size >= 680, "katalog terlalu kecil: ${ids.size}")
        val clips = File(data, "clips").listFiles()?.map { it.name }?.toSet().orEmpty()
        val missing = ids.filter { "$it-male.bin" !in clips }
        assertTrue(missing.isEmpty(), "klip male belum ter-bundle (${missing.size}): ${missing.take(10)}")
    }
}
