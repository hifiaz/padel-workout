package id.padel.shared.ui.screens.home

import id.padel.shared.data.PadelProgram
import id.padel.shared.data.padelPrograms
import id.padel.shared.data.repo.PlayerLevel
import id.padel.shared.data.repo.WorkoutRecord

/** Sesi program berikutnya: hari ke-N dan indeks sesi. */
data class NextSession(val dayNumber: Int, val sessionIndex: Int, val programId: String)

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

    /**
     * Sesi program berikutnya berdasarkan jumlah sesi yang sudah selesai:
     * dayNumber = n + 1, sessionIndex = n mod jumlah sesi.
     * Riwayat cocok bila programId sama, atau programId null tapi nama sesinya
     * berakhiran " — <nama sesi ID/EN>" (sesi lama sebelum programId dicatat).
     */
    fun nextSession(program: PadelProgram, records: List<WorkoutRecord>): NextSession {
        val sessionNames = program.sessions.flatMap { listOf(it.nameId, it.nameEn) }.toSet()
        val n = records.count { r ->
            r.programId == program.id || (
                r.programId == null &&
                    sessionNames.any { name -> r.name.endsWith(" — $name") }
                )
        }
        val count = program.sessions.size.coerceAtLeast(1)
        return NextSession(
            dayNumber = n + 1,
            sessionIndex = n % count,
            programId = program.id,
        )
    }
}
