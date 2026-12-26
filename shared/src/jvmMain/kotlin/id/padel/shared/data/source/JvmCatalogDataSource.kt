package id.padel.shared.data.source

/**
 * Implementasi JVM untuk test: baca catalog.json dari classpath resources.
 */
class JvmCatalogDataSource(
    private val resourcePath: String = "catalog.json",
) : CatalogDataSource {
    override suspend fun loadJson(): String =
        this::class.java.classLoader
            .getResourceAsStream(resourcePath)!!
            .readBytes().decodeToString()
}
