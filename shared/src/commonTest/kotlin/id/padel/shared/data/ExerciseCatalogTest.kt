package id.padel.shared.data

import id.padel.shared.data.source.CatalogDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ExerciseCatalogTest {

    private class FakeSource(private val json: String) : CatalogDataSource {
        override suspend fun loadJson(): String = json
    }

    private val sample = """
    [
      {"id":"bodyweight-squat","name":"Bodyweight Squat","muscles":[{"name":"Quads","share":1.0},{"name":"Glutes","share":0.85}]},
      {"id":"pallof-press","name":"Pallof Press","muscles":[{"name":"Core","share":1.0}]},
      {"id":"worlds-greatest-stretch","name":"World's Greatest Stretch"},
      {"id":"dumbbell-lateral-lunge","name":"Dumbbell Lateral Lunge","muscles":[{"name":"Adductors","share":0.9}]}
    ]
    """.trimIndent()

    private fun catalog() = ExerciseCatalog(FakeSource(sample))

    @Test
    fun getByIdFindsExercise() = runTest {
        assertNotNull(catalog().getById("bodyweight-squat"))
    }

    @Test
    fun getByIdReturnsNullForUnknown() = runTest {
        assertEquals(null, catalog().getById("tidak-ada"))
    }

    @Test
    fun searchByKeywordMatchesIdAndName() = runTest {
        val result = catalog().search("squat")
        assertEquals(1, result.size)
        assertEquals("bodyweight-squat", result[0].id)
    }

    @Test
    fun searchByMuscleName() = runTest {
        val result = catalog().search("glutes")
        assertEquals(1, result.size)
        assertEquals("bodyweight-squat", result[0].id)
    }

    @Test
    fun emptySearchReturnsAll() = runTest {
        assertEquals(4, catalog().search("").size)
    }

    @Test
    fun multiWordSearchIsAndSemantics() = runTest {
        assertEquals(1, catalog().search("dumbbell lunge").size)
    }

    @Test
    fun byCategoryLateral() = runTest {
        val result = catalog().byCategory("Lateral")
        assertTrue("dumbbell-lateral-lunge" in result.map { it.id })
    }

    @Test
    fun loadOnlyHappensOnce() = runTest {
        val source = CountingSource(sample)
        val c = ExerciseCatalog(source)
        c.getAll()
        c.getAll()
        assertEquals(1, source.calls)
    }

    private class CountingSource(private val json: String) : CatalogDataSource {
        var calls = 0
        override suspend fun loadJson(): String {
            calls += 1
            return json
        }
    }
}
