package id.padel.shared.di

import id.padel.shared.data.ExerciseCatalog
import id.padel.shared.data.source.CatalogDataSource
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.shared.domain.GetExerciseDetail
import id.padel.shared.domain.GetExercises
import id.padel.shared.domain.GetHomeSummary
import id.padel.shared.domain.GetPrograms
import id.padel.shared.domain.SearchExercises
import id.padel.shared.domain.ToggleFavorite
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Semua singleton bersama (non-platform). Dibutuhkan sebuah
 * CatalogDataSource + WorkoutRepository dari module platform/test.
 */
fun sharedModule(): Module = module {
    single { ExerciseCatalog(get()) }
    single { SettingsRepository(get()) }

    single { GetExercises(get()) }
    single { SearchExercises(get()) }
    single { GetExerciseDetail(get()) }
    single { GetPrograms() }
    single { GetHomeSummary(get(), get()) }
    single { ToggleFavorite(get()) }
}
