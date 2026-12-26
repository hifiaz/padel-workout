package id.padel.shared.data.source

/**
 * Sumber JSON katalog. Implementasi platform:
 * - Android: baca dari assets (AssetCatalogDataSource)
 * - iOS: baca dari app bundle (BundleCatalogDataSource)
 * - jvm (test): baca dari classpath resources
 */
fun interface CatalogDataSource {
    suspend fun loadJson(): String
}
