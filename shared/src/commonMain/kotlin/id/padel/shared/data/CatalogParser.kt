package id.padel.shared.data

import id.padel.shared.data.model.Exercise
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/** Parser catalog.json TalktoFit (array 680 latihan). */
object CatalogParser {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(raw: String): List<Exercise> = json.decodeFromString(raw)
}
