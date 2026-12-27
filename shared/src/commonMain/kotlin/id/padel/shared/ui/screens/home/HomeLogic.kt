package id.padel.shared.ui.screens.home

import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.WorkoutRecord

/** Logika murni Beranda (mudah diuji). */
object HomeLogic {
    private val levelIds = mapOf(
        PlayerLevel.BEGINNER to "Pemula",
        PlayerLevel.INTERMEDIATE to "Menengah",
        PlayerLevel.ADVANCED to "Lanjut",
    )

    fun recommendedFor(level: PlayerLevel): PadelProgram =
        padelPrograms().firstOrNull { it.level == levelIds[level] } ?: padelPrograms().first()

    fun latestWorkout(records: List<WorkoutRecord>): WorkoutRecord? = records.firstOrNull()
}
