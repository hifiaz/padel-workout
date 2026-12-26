package id.padel.shared.data.repo

import id.padel.db.PadelDb
import app.cash.sqldelight.coroutines.asFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Baris workout untuk UI. */
data class WorkoutRecord(
    val id: Long,
    val name: String,
    val date: String,
    val programId: String?,
    val source: String,
    val entriesJson: String,
    val totalSeconds: Long,
    val createdAt: Long,
)

/**
 * Repository lokal: riwayat workout + settings (bahasa, level).
 * Layer data hanya tahu string ISO tanggal; format UI dipecahkan di lapisan UI.
 */
class WorkoutRepository(private val db: PadelDb) {

    fun workouts(): Flow<List<WorkoutRecord>> =
        db.padelQueries.selectAllWorkouts().asFlow().map { rows ->
            rows.executeAsList().map {
                WorkoutRecord(
                    id = it.id,
                    name = it.name,
                    date = it.date,
                    programId = it.programId,
                    source = it.source,
                    entriesJson = it.entriesJson,
                    totalSeconds = it.totalSeconds,
                    createdAt = it.createdAt,
                )
            }
        }

    fun workoutCount(): Flow<Int> =
        db.padelQueries.countWorkouts().asFlow().map { it.executeAsOne().toInt() }

    fun totalVolumeSeconds(): Flow<Long?> =
        db.padelQueries.sumTotalSeconds().asFlow().map { it.executeAsOneOrNull()?.totalSeconds }

    fun addWorkout(
        name: String,
        dateIso: String,
        programId: String?,
        source: String,
        entriesJson: String,
        totalSeconds: Long,
    ): Long {
        val now = currentEpochMillis()
        db.padelQueries.insertWorkout(name, dateIso, programId, source, entriesJson, totalSeconds, now)
        return db.padelQueries.selectLastInserted().executeAsOne()
    }

    fun deleteWorkout(id: Long) {
        db.padelQueries.deleteWorkout(id)
    }

    /** Ubah workout tersimpan di tempat (name/date/entries/durasi). */
    fun updateWorkout(
        id: Long,
        name: String,
        dateIso: String,
        entriesJson: String,
        totalSeconds: Long,
    ) {
        db.padelQueries.updateWorkout(name, dateIso, entriesJson, totalSeconds, id)
    }

    fun favoriteIds(): Flow<Set<String>> =
        db.padelQueries.selectAllFavorites().asFlow().map { query ->
            query.executeAsList().toSet()
        }

    fun isFavorite(exerciseId: String): Flow<Boolean> =
        db.padelQueries.isFavorite(exerciseId).asFlow().map { it.executeAsOne() > 0 }

    fun toggleFavorite(exerciseId: String) {
        val count = db.padelQueries.isFavorite(exerciseId).executeAsOne()
        if (count > 0) {
            db.padelQueries.deleteFavorite(exerciseId)
        } else {
            db.padelQueries.insertFavorite(exerciseId, currentEpochMillis())
        }
    }

    fun setSetting(key: String, value: String) {
        db.padelQueries.upsertSetting(key, value)
    }

    fun getSetting(key: String): String? =
        db.padelQueries.selectSetting(key).executeAsOneOrNull()

    /** Dimuat lewat expect/actual per platform agar test JVM juga jalan. */
    internal fun lastInserted(): Long = db.padelQueries.selectLastInserted().executeAsOne()
}

internal expect fun currentEpochMillis(): Long
