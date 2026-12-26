package id.padel.shared.di

import android.content.Context
import id.padel.shared.data.db.AndroidDriverFactory
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.db.PadelDb
import id.padel.shared.data.source.CatalogDataSource
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** Modul Koin spesifik Android: driver DB + data source assets. */
fun androidModule(context: Context): Module = module {
    single {
        val driver = AndroidDriverFactory(context).createDriver()
        PadelDb.Schema.create(driver)
        WorkoutRepository(PadelDb(driver))
    }
    single<CatalogDataSource> {
        val assets = androidContext().assets
        CatalogDataSource {
            assets.open("data/catalog.json").use { it.readBytes().decodeToString() }
        }
    }
}
