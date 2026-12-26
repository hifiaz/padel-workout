package id.padel.shared.di

import id.padel.shared.data.db.IosDriverFactory
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.db.PadelDb
import id.padel.shared.data.source.CatalogDataSource
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Foundation.dataWithData
import platform.posix.memcpy

/** Modul Koin spesifik iOS: driver DB + data source bundle. */
@OptIn(ExperimentalForeignApi::class)
fun iosModule(): Module = module {
    single {
        val driver = IosDriverFactory().createDriver()
        PadelDb.Schema.create(driver)
        WorkoutRepository(PadelDb(driver))
    }
    single<CatalogDataSource> {
        val bundle = NSBundle.mainBundle
        CatalogDataSource {
            @OptIn(ExperimentalForeignApi::class)            // catalog.json di-bundle sebagai folder data/ (folder reference biru di Xcode)
            val path = bundle.pathForResource("catalog", "json", "data")
                ?: error("data/catalog.json tidak ada di bundle")
            val data = NSData.create(contentsOfFile = path)
                ?: error("Gagal membaca $path")
            val bytes = ByteArray(data.length.toInt())
            if (bytes.isNotEmpty()) {
                bytes.usePinned { pinned ->
                    memcpy(pinned.addressOf(0), data.bytes, data.length)
                }
            }
            bytes.decodeToString()
        }
    }
}
