package id.padel.shared.data

/**
 * 5 program latihan khusus padel, hardcoded sesuai spec.
 * Semua exerciseId sudah divalidasi test terhadap katalog asli 680 latihan.
 */
data class ProgramEntry(
    val exerciseId: String,
    val sets: Int,
    val repsOrSeconds: String,
    val restSeconds: Int,
)

data class ProgramSession(
    val nameId: String,
    val nameEn: String,
    val exercises: List<ProgramEntry>,
)

data class PadelProgram(
    val id: String,
    val nameId: String,
    val nameEn: String,
    val descId: String,
    val descEn: String,
    val level: String,
    val icon: String,
    val sessions: List<ProgramSession>,
)

fun padelPrograms(): List<PadelProgram> = listOf(
    PadelProgram(
        id = "lower-body-power-lateral",
        nameId = "Lower Body: Power & Lateral",
        nameEn = "Lower Body: Power & Lateral",
        descId = "Bangun kekuatan kaki dan power lateral untuk jangkauan bola di luar lintasan.",
        descEn = "Build leg strength and lateral power for reaching balls off court.",
        level = "Menengah",
        icon = "legs",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Power Lateral",
                nameEn = "Session A — Lateral Power",
                exercises = listOf(
                    ProgramEntry("bodyweight-alternating-lateral-lunge", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 60),
                    ProgramEntry("jump-squats", sets = 3, repsOrSeconds = "8", restSeconds = 75),
                    ProgramEntry("box-jump", sets = 4, repsOrSeconds = "5", restSeconds = 90),
                    ProgramEntry("cossack-squat", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("single-leg-hop", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 60),
                    ProgramEntry("pogo-hops", sets = 3, repsOrSeconds = "20 detik", restSeconds = 45),
                    ProgramEntry("dumbbell-single-leg-calf-raise", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Kekuatan Single-Leg",
                nameEn = "Session B — Single-Leg Strength",
                exercises = listOf(
                    ProgramEntry("dumbbell-bulgarian-split-squat", sets = 4, repsOrSeconds = "8/sisi", restSeconds = 90),
                    ProgramEntry("dumbbell-cossack-squat", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 75),
                    ProgramEntry("single-leg-step-down", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 60),
                    ProgramEntry("walking-lunge", sets = 3, repsOrSeconds = "20 langkah", restSeconds = 75),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "core-rotation-stability",
        nameId = "Core Rotation & Stability",
        nameEn = "Core Rotation & Stability",
        descId = "Rotasi inti yang aman dan anti-rotasi untuk smash dan bandeja yang lebih keras.",
        descEn = "Safe core rotation and anti-rotation for harder smashes and bandejas.",
        level = "Menengah",
        icon = "core",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Rotasi & Anti-Rotasi",
                nameEn = "Session A — Rotation & Anti-Rotation",
                exercises = listOf(
                    ProgramEntry("pallof-press", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("cable-wood-chopper", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 60),
                    ProgramEntry("band-wood-chopper", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("bodyweight-russian-twist", sets = 3, repsOrSeconds = "16", restSeconds = 45),
                    ProgramEntry("medicine-ball-throw", sets = 4, repsOrSeconds = "6/sisi", restSeconds = 75),
                    ProgramEntry("quadruped-thoracic-rotation", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 30),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Stabilitas Inti",
                nameEn = "Session B — Core Stability",
                exercises = listOf(
                    ProgramEntry("front-plank-on-elbows", sets = 3, repsOrSeconds = "45 detik", restSeconds = 45),
                    ProgramEntry("elbow-side-plank", sets = 3, repsOrSeconds = "30 detik/sisi", restSeconds = 45),
                    ProgramEntry("rkc-plank", sets = 3, repsOrSeconds = "20 detik", restSeconds = 45),
                    ProgramEntry("hollow-body-hold", sets = 3, repsOrSeconds = "30 detik", restSeconds = 45),
                    ProgramEntry("dumbbell-side-plank", sets = 2, repsOrSeconds = "30 detik/sisi", restSeconds = 45),
                    ProgramEntry("kettlebell-suitcase-carry", sets = 3, repsOrSeconds = "30 m/sisi", restSeconds = 60),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "shoulder-health",
        nameId = "Shoulder Health",
        nameEn = "Shoulder Health",
        descId = "Pencegahan cedera bahu: rotator cuff, scapular control, dan posture.",
        descEn = "Shoulder injury prevention: rotator cuff, scapular control, posture.",
        level = "Pemula",
        icon = "shoulder",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Rotator Cuff & Scapula",
                nameEn = "Session A — Rotator Cuff & Scapula",
                exercises = listOf(
                    ProgramEntry("band-external-rotation", sets = 3, repsOrSeconds = "15/sisi", restSeconds = 45),
                    ProgramEntry("band-internal-rotation-endurance-test", sets = 2, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("band-row", sets = 3, repsOrSeconds = "15", restSeconds = 45),
                    ProgramEntry("dumbbell-lateral-raise", sets = 3, repsOrSeconds = "12", restSeconds = 45),
                    ProgramEntry("standing-wall-shoulder-opening-stretch", sets = 2, repsOrSeconds = "30 detik", restSeconds = 30),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Kekuatan Tarik",
                nameEn = "Session B — Pulling Strength",
                exercises = listOf(
                    ProgramEntry("inverted-row", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("suspension-row", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("cable-single-arm-neutral-grip-row", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 60),
                    ProgramEntry("band-external-rotation", sets = 2, repsOrSeconds = "15/sisi", restSeconds = 30),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "full-body-strength",
        nameId = "Full Body Strength for Padel",
        nameEn = "Full Body Strength for Padel",
        descId = "Kekuatan seluruh tubuh sebagai fondasi performa dan ketahanan cedera.",
        descEn = "Full-body strength as the base for performance and injury resilience.",
        level = "Lanjut",
        icon = "fullbody",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Lower Fokus",
                nameEn = "Session A — Lower Focus",
                exercises = listOf(
                    ProgramEntry("dumbbell-goblet-squat", sets = 4, repsOrSeconds = "10", restSeconds = 90),
                    ProgramEntry("kettlebell-romanian-deadlift", sets = 4, repsOrSeconds = "10", restSeconds = 90),
                    ProgramEntry("single-leg-dumbbell-romanian-deadlift", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 75),
                    ProgramEntry("glute-bridge", sets = 3, repsOrSeconds = "12", restSeconds = 60),
                    ProgramEntry("dumbbell-farmer-carry", sets = 3, repsOrSeconds = "40 m", restSeconds = 75),
                    ProgramEntry("push-up", sets = 3, repsOrSeconds = "12", restSeconds = 60),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Total Body",
                nameEn = "Session B — Total Body",
                exercises = listOf(
                    ProgramEntry("kettlebell-goblet-squat", sets = 4, repsOrSeconds = "10", restSeconds = 90),
                    ProgramEntry("kettlebell-swing", sets = 4, repsOrSeconds = "15", restSeconds = 75),
                    ProgramEntry("burpee", sets = 3, repsOrSeconds = "10", restSeconds = 75),
                    ProgramEntry("band-glute-bridge", sets = 3, repsOrSeconds = "15", restSeconds = 45),
                    ProgramEntry("kettlebell-suitcase-carry", sets = 3, repsOrSeconds = "30 m/sisi", restSeconds = 60),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "warmup-mobility",
        nameId = "Warm-up & Mobility",
        nameEn = "Warm-up & Mobility",
        descId = "Pemanasan sebelum main dan pemulihan setelahnya: mobilitas pinggul, bahu, pergelangan.",
        descEn = "Pre-match warm-up and post-play recovery: hips, shoulders, wrists.",
        level = "Pemula",
        icon = "mobility",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Pra-Match",
                nameEn = "Session A — Pre-Match",
                exercises = listOf(
                    ProgramEntry("jumping-jack", sets = 1, repsOrSeconds = "60 detik", restSeconds = 15),
                    ProgramEntry("leg-swings-front-to-back", sets = 1, repsOrSeconds = "10/sisi", restSeconds = 15),
                    ProgramEntry("hip-circles", sets = 1, repsOrSeconds = "8/sisi", restSeconds = 15),
                    ProgramEntry("90-90-hip-switches", sets = 1, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("worlds-greatest-stretch", sets = 1, repsOrSeconds = "5/sisi", restSeconds = 20),
                    ProgramEntry("hip-hinge-drill", sets = 1, repsOrSeconds = "10", restSeconds = 20),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Pemulihan",
                nameEn = "Session B — Recovery",
                exercises = listOf(
                    ProgramEntry("spiderman-stretch", sets = 2, repsOrSeconds = "5/sisi", restSeconds = 20),
                    ProgramEntry("open-book-rotation", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("adductor-groin-stretch", sets = 2, repsOrSeconds = "30 detik", restSeconds = 20),
                    ProgramEntry("bodyweight-squat-to-stand", sets = 2, repsOrSeconds = "8", restSeconds = 20),
                    ProgramEntry("suspension-half-kneeling-hip-flexor-stretch", sets = 2, repsOrSeconds = "30 detik/sisi", restSeconds = 20),
                ),
            ),
        ),
    ),
)
