package id.padel.shared.data

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Validasi statis: semua id di ExerciseCatalog.BUNDLED_CLIP_IDS
 * (yang menentukan clip mana yang di-bundle ke assets)
 * HARUS ada di katalog asli 680 latihan.
 */
class BundledClipIdsTest {

    @Test
    fun allBundledIdsExistInRealCatalog() {
        val realJson = this::class.java.classLoader
            .getResourceAsStream("catalog.json")!!
            .readBytes().decodeToString()
        val realIds = CatalogParser.parse(realJson).map { it.id }.toSet()
        val missing = ExerciseCatalog.BUNDLED_CLIP_IDS - realIds
        assertTrue(missing.isEmpty(), "Id tidak ada di katalog asli: $missing")
    }

    @Test
    fun bundledIdsSizeIsReasonable() {
        // subset harus masuk akal untuk di-bundle (±60 latihan = ±11 MB)
        assertTrue(
            ExerciseCatalog.BUNDLED_CLIP_IDS.size in 10..80,
            "Jumlah bundled ids aneh: ${ExerciseCatalog.BUNDLED_CLIP_IDS.size}",
        )
    }
}
