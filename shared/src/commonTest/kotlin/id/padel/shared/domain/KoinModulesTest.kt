package id.padel.shared.domain

import id.padel.shared.data.CatalogParser
import id.padel.shared.data.ExerciseCatalog
import id.padel.shared.data.repo.SettingsRepository
import id.padel.shared.data.repo.WorkoutRepository
import id.padel.db.PadelDb
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import id.padel.shared.di.sharedModule
import id.padel.shared.data.source.CatalogDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class KoinModulesTest {

    private fun testModules(): List<Module> = listOf(
        module {
            single<CatalogDataSource> {
                CatalogDataSource {
                    this::class.java.classLoader.getResourceAsStream("catalog.json")!!
                        .readBytes().decodeToString()
                }
            }
            single {
                val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
                PadelDb.Schema.create(driver)
                WorkoutRepository(PadelDb(driver))
            }
        },
        sharedModule(),
    )

    private fun koin(): KoinApplication = koinApplication { modules(testModules()) }

    @Test
    fun allSingleResolve() = runTest {
        val koin = koin().koin
        assertNotNull(koin.get<ExerciseCatalog>())
        assertNotNull(koin.get<WorkoutRepository>())
        assertNotNull(koin.get<SettingsRepository>())
        koin.close()
    }

    @Test
    fun allUseCasesResolve() = runTest {
        val koin = koin().koin
        assertNotNull(koin.get<GetExercises>())
        assertNotNull(koin.get<SearchExercises>())
        assertNotNull(koin.get<GetExerciseDetail>())
        assertNotNull(koin.get<GetPrograms>())
        assertNotNull(koin.get<GetHomeSummary>())
        assertNotNull(koin.get<ToggleFavorite>())
        koin.close()
    }

    @Test
    fun getExercisesReturnsRealCatalog() = runTest {
        val koin = koin().koin
        val exercises = koin.get<GetExercises>()()
        assertEquals(680, exercises.size)
        koin.close()
    }

    @Test
    fun getHomeSummaryByLevel() = runTest {
        val koin = koin().koin
        val settings = koin.get<SettingsRepository>()
        val summary = koin.get<GetHomeSummary>()()
        assertEquals(0, summary.workoutCount)
        assertNotNull(summary.recommendedProgramId)
        settings.setLevel(id.padel.shared.data.repo.PlayerLevel.ADVANCED)
        val summary2 = koin.get<GetHomeSummary>()()
        assertEquals("lower-body-power-lateral", summary2.recommendedProgramId)
        koin.close()
    }
}

class EntriesCodecTest {

    @Test
    fun encodeDecodeRoundtrip() {
        val entries = listOf(
            WorkoutEntry("box-jump", 4, "5", 90),
            WorkoutEntry("pallof-press", 3, "12/sisi", 45),
        )
        val json = EntriesCodec.encode(entries)
        assertEquals(entries, EntriesCodec.decode(json))
    }

    @Test
    fun decodeGarbageReturnsEmpty() {
        assertTrue(EntriesCodec.decode("bukan json").isEmpty())
    }
}
