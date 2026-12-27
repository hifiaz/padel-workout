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
    PadelProgram(
        id = "speed-agility",
        nameId = "Speed & Agility",
        nameEn = "Speed & Agility",
        descId = "Akselerasi, deselerasi, dan gerak lateral cepat untuk mengejar bola.",
        descEn = "Acceleration, deceleration and fast lateral movement to chase the ball.",
        level = "Menengah",
        icon = "speed",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Sprint & Lateral",
                nameEn = "Session A — Sprint & Lateral",
                exercises = listOf(
                    ProgramEntry("lunge-sprint", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 75),
                    ProgramEntry("skater-bound", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("high-knees-running", sets = 3, repsOrSeconds = "30 detik", restSeconds = 45),
                    ProgramEntry("running-intervals", sets = 3, repsOrSeconds = "30 detik", restSeconds = 90),
                    ProgramEntry("suspension-sprinter-start", sets = 3, repsOrSeconds = "6", restSeconds = 60),
                    ProgramEntry("timed-side-hop-test", sets = 3, repsOrSeconds = "20 detik", restSeconds = 45),
                    ProgramEntry("jump-rope", sets = 2, repsOrSeconds = "60 detik", restSeconds = 30),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Lompat & Bound",
                nameEn = "Session B — Jump & Bound",
                exercises = listOf(
                    ProgramEntry("bounds", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("single-leg-bound", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 60),
                    ProgramEntry("vertical-jump", sets = 3, repsOrSeconds = "5", restSeconds = 75),
                    ProgramEntry("tuck-jump", sets = 3, repsOrSeconds = "5", restSeconds = 75),
                    ProgramEntry("snap-down-landing", sets = 3, repsOrSeconds = "6", restSeconds = 45),
                    ProgramEntry("broad-jump", sets = 3, repsOrSeconds = "5", restSeconds = 75),
                    ProgramEntry("2-to-1-landing", sets = 2, repsOrSeconds = "6/sisi", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "grip-wrist-forearm",
        nameId = "Grip, Wrist & Forearm",
        nameEn = "Grip, Wrist & Forearm",
        descId = "Pegangan raket lebih kuat dan cedera tennis elbow dicegah.",
        descEn = "Stronger racket grip and tennis-elbow prevention.",
        level = "Pemula",
        icon = "grip",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Kekuatan Pergelangan",
                nameEn = "Session A — Wrist Strength",
                exercises = listOf(
                    ProgramEntry("barbell-wrist-curl", sets = 3, repsOrSeconds = "12", restSeconds = 45),
                    ProgramEntry("dumbbell-wrist-extension", sets = 3, repsOrSeconds = "12", restSeconds = 45),
                    ProgramEntry("cable-wrist-curl", sets = 3, repsOrSeconds = "12", restSeconds = 45),
                    ProgramEntry("controlled-forearm-pronation-supination", sets = 3, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("wrist-roller", sets = 2, repsOrSeconds = "30 detik", restSeconds = 30),
                    ProgramEntry("plate-pinch", sets = 3, repsOrSeconds = "20 detik", restSeconds = 30),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Cengkeraman & Tarik",
                nameEn = "Session B — Grip & Hang",
                exercises = listOf(
                    ProgramEntry("dead-hang", sets = 3, repsOrSeconds = "20 detik", restSeconds = 60),
                    ProgramEntry("towel-hang", sets = 3, repsOrSeconds = "15 detik", restSeconds = 60),
                    ProgramEntry("loaded-wrist-flexor-eccentric", sets = 2, repsOrSeconds = "10", restSeconds = 30),
                    ProgramEntry("loaded-wrist-extensor-eccentric", sets = 2, repsOrSeconds = "10", restSeconds = 30),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "rotator-cuff-smash",
        nameId = "Rotator Cuff & Smash Power",
        nameEn = "Rotator Cuff & Smash Power",
        descId = "Bahu eksplosif untuk smash dan bandeja yang lebih keras.",
        descEn = "Explosive shoulder for harder smashes and bandejas.",
        level = "Menengah",
        icon = "shoulder",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Rotasi & Kontrol Bahu",
                nameEn = "Session A — Rotation & Shoulder Control",
                exercises = listOf(
                    ProgramEntry("cuban-press", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("landmine-press", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("single-arm-landmine-press", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("cable-external-rotation", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("band-shoulder-dislocates", sets = 2, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("broomstick-pass-throughs", sets = 2, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("prone-y-t-raises", sets = 3, repsOrSeconds = "10", restSeconds = 45),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Power Overhead",
                nameEn = "Session B — Overhead Power",
                exercises = listOf(
                    ProgramEntry("single-arm-dumbbell-snatch", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 75),
                    ProgramEntry("dumbbell-halo", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 30),
                    ProgramEntry("kettlebell-halo", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 30),
                    ProgramEntry("arm-circles-front-back", sets = 2, repsOrSeconds = "15", restSeconds = 20),
                    ProgramEntry("cable-rope-face-pulls", sets = 3, repsOrSeconds = "15", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "knee-ankle-resilience",
        nameId = "Knee & Ankle Resilience",
        nameEn = "Knee & Ankle Resilience",
        descId = "Kekuatan lutut dan pergelangan kaki untuk pijakan yang berubah arah.",
        descEn = "Knee and ankle strength for changing-direction footwork.",
        level = "Pemula",
        icon = "legs",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Tibialis & Kaki",
                nameEn = "Session A — Tibialis & Foot",
                exercises = listOf(
                    ProgramEntry("tibialis-raise", sets = 3, repsOrSeconds = "15", restSeconds = 30),
                    ProgramEntry("banded-eccentric-tibialis-raise", sets = 3, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("dumbbell-tibialis-raise", sets = 3, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("seated-ankle-circles", sets = 2, repsOrSeconds = "10/sisi", restSeconds = 20),
                    ProgramEntry("banded-ankle-dorsiflexion-mobilization", sets = 2, repsOrSeconds = "10/sisi", restSeconds = 20),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Calf & Keseimbangan",
                nameEn = "Session B — Calf & Balance",
                exercises = listOf(
                    ProgramEntry("eccentric-calf-lowers", sets = 3, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("single-leg-standing-calf-raise", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 30),
                    ProgramEntry("kettlebell-calf-raise", sets = 3, repsOrSeconds = "12", restSeconds = 30),
                    ProgramEntry("bodyweight-donkey-calf-raise", sets = 2, repsOrSeconds = "15", restSeconds = 30),
                    ProgramEntry("knee-to-wall-ankle-dorsiflexion-test", sets = 2, repsOrSeconds = "10/sisi", restSeconds = 20),
                    ProgramEntry("heel-and-toe-walks", sets = 2, repsOrSeconds = "20 langkah", restSeconds = 20),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "hip-mobility-deep",
        nameId = "Hip Mobility Deep",
        nameEn = "Hip Mobility Deep",
        descId = "Pinggul dan thoracal untuk split-step dan rotasi yang lebih dalam.",
        descEn = "Hips and thoracal for deeper split-steps and rotation.",
        level = "Pemula",
        icon = "mobility",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Pinggul & Thoracal",
                nameEn = "Session A — Hip & Thoracal",
                exercises = listOf(
                    ProgramEntry("cat-camel", sets = 2, repsOrSeconds = "10", restSeconds = 20),
                    ProgramEntry("prone-press-up-spinal-extension", sets = 2, repsOrSeconds = "8", restSeconds = 20),
                    ProgramEntry("thoracic-extension-over-foam-roller", sets = 2, repsOrSeconds = "8", restSeconds = 20),
                    ProgramEntry("frog-rock-backs", sets = 2, repsOrSeconds = "8", restSeconds = 20),
                    ProgramEntry("half-kneeling-hip-flexor-rock", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("pilates-mermaid", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Rotasi & Rentang",
                nameEn = "Session B — Rotation & Range",
                exercises = listOf(
                    ProgramEntry("walking-knee-hugs", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("thomas-test-hip-extension", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("seated-hip-rotation-range-test", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                    ProgramEntry("seated-thoracic-extension-chest-opener", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 20),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "conditioning-court",
        nameId = "Conditioning for the Court",
        nameEn = "Conditioning for the Court",
        descId = "Ketahanan cardio untuk set ketiga yang panjang.",
        descEn = "Cardio endurance for long third sets.",
        level = "Lanjut",
        icon = "cardio",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Interval Berat",
                nameEn = "Session A — Heavy Intervals",
                exercises = listOf(
                    ProgramEntry("battle-ropes", sets = 3, repsOrSeconds = "30 detik", restSeconds = 60),
                    ProgramEntry("sled-push-pull", sets = 3, repsOrSeconds = "40 m", restSeconds = 75),
                    ProgramEntry("rowing-intervals", sets = 3, repsOrSeconds = "60 detik", restSeconds = 60),
                    ProgramEntry("assault-bike", sets = 3, repsOrSeconds = "30 detik", restSeconds = 60),
                    ProgramEntry("ski-erg", sets = 3, repsOrSeconds = "30 detik", restSeconds = 60),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Ketahanan & Pendinginan",
                nameEn = "Session B — Endurance & Cooldown",
                exercises = listOf(
                    ProgramEntry("sled-pull", sets = 3, repsOrSeconds = "40 m", restSeconds = 60),
                    ProgramEntry("rowing-sprint", sets = 3, repsOrSeconds = "30 detik", restSeconds = 60),
                    ProgramEntry("shadow-boxing", sets = 3, repsOrSeconds = "30 detik", restSeconds = 45),
                    ProgramEntry("stair-climber", sets = 3, repsOrSeconds = "60 detik", restSeconds = 45),
                    ProgramEntry("versaclimber", sets = 2, repsOrSeconds = "45 detik", restSeconds = 45),
                    ProgramEntry("running-cooldown", sets = 1, repsOrSeconds = "120 detik", restSeconds = 30),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "anti-extension-core",
        nameId = "Anti-Extension Core",
        nameEn = "Anti-Extension Core",
        descId = "Core anti-ekstensi untuk punggung bawah yang terlindungi.",
        descEn = "Anti-extension core to protect the lower back.",
        level = "Menengah",
        icon = "core",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Anti-Ekstensi",
                nameEn = "Session A — Anti-Extension",
                exercises = listOf(
                    ProgramEntry("dead-bug", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 30),
                    ProgramEntry("dead-bug-weighted", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 30),
                    ProgramEntry("bird-dog", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 30),
                    ProgramEntry("body-saw", sets = 3, repsOrSeconds = "8", restSeconds = 30),
                    ProgramEntry("hand-plank", sets = 3, repsOrSeconds = "30 detik", restSeconds = 30),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Lateral & Adductor",
                nameEn = "Session B — Lateral & Adductor",
                exercises = listOf(
                    ProgramEntry("copenhagen-plank", sets = 3, repsOrSeconds = "20 detik/sisi", restSeconds = 30),
                    ProgramEntry("side-plank-lateral-raise", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 30),
                    ProgramEntry("mountain-climber", sets = 3, repsOrSeconds = "30 detik", restSeconds = 30),
                    ProgramEntry("bear-crawl", sets = 3, repsOrSeconds = "20 detik", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "glute-hip-power",
        nameId = "Glute & Hip Power",
        nameEn = "Glute & Hip Power",
        descId = "Hip thrust, abduksi, dan ekstensi pinggul untuk power langkah.",
        descEn = "Hip thrusts, abduction and hip extension for a powerful first step.",
        level = "Menengah",
        icon = "glutes",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Hip Thrust",
                nameEn = "Session A — Hip Thrust",
                exercises = listOf(
                    ProgramEntry("barbell-hip-thrust", sets = 4, repsOrSeconds = "8", restSeconds = 75),
                    ProgramEntry("single-leg-hip-thrust", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("kettlebell-hip-thrust", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("single-leg-glute-bridge", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 45),
                    ProgramEntry("dumbbell-feet-elevated-glute-bridge", sets = 3, repsOrSeconds = "12", restSeconds = 45),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Abduksi & Adduksi",
                nameEn = "Session B — Abduction & Adduction",
                exercises = listOf(
                    ProgramEntry("barbell-glute-bridge", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("b-stance-hip-thrust", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 60),
                    ProgramEntry("glute-kickback-machine", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("cable-hip-abduction", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("band-hip-abduction", sets = 3, repsOrSeconds = "15/sisi", restSeconds = 30),
                    ProgramEntry("slider-adductor-slide", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "explosive-upper-body",
        nameId = "Explosive Upper Body",
        nameEn = "Explosive Upper Body",
        descId = "Press eksplosif dan stabilitas bahu untuk pukulan atas.",
        descEn = "Explosive press and shoulder stability for overhead shots.",
        level = "Lanjut",
        icon = "power",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Push Eksplosif",
                nameEn = "Session A — Explosive Push",
                exercises = listOf(
                    ProgramEntry("push-jerk", sets = 4, repsOrSeconds = "5", restSeconds = 90),
                    ProgramEntry("split-jerk", sets = 3, repsOrSeconds = "5/sisi", restSeconds = 90),
                    ProgramEntry("dumbbell-overhead-squat", sets = 3, repsOrSeconds = "10", restSeconds = 75),
                    ProgramEntry("wall-ball", sets = 3, repsOrSeconds = "12", restSeconds = 60),
                    ProgramEntry("landmine-press", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Power & Kontrol",
                nameEn = "Session B — Power & Control",
                exercises = listOf(
                    ProgramEntry("single-arm-dumbbell-snatch", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 75),
                    ProgramEntry("kettlebell-turkish-get-up", sets = 3, repsOrSeconds = "3/sisi", restSeconds = 75),
                    ProgramEntry("dumbbell-windmill", sets = 3, repsOrSeconds = "6/sisi", restSeconds = 60),
                    ProgramEntry("cable-bar-face-pull", sets = 3, repsOrSeconds = "15", restSeconds = 45),
                    ProgramEntry("band-high-face-pull", sets = 3, repsOrSeconds = "15", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "posterior-chain",
        nameId = "Posterior Chain Strength",
        nameEn = "Posterior Chain Strength",
        descId = "Hinge, hamstring, dan punggung bawah untuk kekuatan ledak.",
        descEn = "Hinge, hamstrings and lower back for explosive strength.",
        level = "Lanjut",
        icon = "posterior",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Hinge Berat",
                nameEn = "Session A — Heavy Hinge",
                exercises = listOf(
                    ProgramEntry("sumo-deadlift", sets = 4, repsOrSeconds = "6", restSeconds = 90),
                    ProgramEntry("barbell-romanian-deadlift", sets = 4, repsOrSeconds = "8", restSeconds = 90),
                    ProgramEntry("hip-hinge-speed-romanian-deadlift", sets = 3, repsOrSeconds = "8", restSeconds = 75),
                    ProgramEntry("deficit-barbell-romanian-deadlift", sets = 3, repsOrSeconds = "8", restSeconds = 75),
                    ProgramEntry("back-extension", sets = 3, repsOrSeconds = "12", restSeconds = 60),
                    ProgramEntry("good-mornings", sets = 3, repsOrSeconds = "10", restSeconds = 75),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Hamstring & Lunge",
                nameEn = "Session B — Hamstring & Lunge",
                exercises = listOf(
                    ProgramEntry("barbell-stiff-leg-deadlifts", sets = 3, repsOrSeconds = "10", restSeconds = 75),
                    ProgramEntry("dumbbell-stiff-leg-deadlift", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 60),
                    ProgramEntry("deficit-dumbbell-romanian-deadlift", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("dumbbell-good-morning", sets = 3, repsOrSeconds = "10", restSeconds = 60),
                    ProgramEntry("dumbbell-lateral-lunge", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 60),
                    ProgramEntry("bodyweight-alternating-lateral-lunge", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 45),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "balance-proprioception",
        nameId = "Balance & Proprioception",
        nameEn = "Balance & Proprioception",
        descId = "Keseimbangan satu kaki dan kontrol tubuh untuk gerak di lapangan.",
        descEn = "Single-leg balance and body control for on-court movement.",
        level = "Pemula",
        icon = "balance",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Dasar Keseimbangan",
                nameEn = "Session A — Balance Basics",
                exercises = listOf(
                    ProgramEntry("single-leg-balance", sets = 3, repsOrSeconds = "30 detik/sisi", restSeconds = 30),
                    ProgramEntry("single-leg-balance-reach", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 30),
                    ProgramEntry("bodyweight-step-up", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 30),
                    ProgramEntry("dumbbell-step-up-high", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 45),
                    ProgramEntry("step-up-with-knee-drive", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 45),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Lateral & Kuat",
                nameEn = "Session B — Lateral & Strong",
                exercises = listOf(
                    ProgramEntry("standing-cable-hip-abduction", sets = 3, repsOrSeconds = "12/sisi", restSeconds = 45),
                    ProgramEntry("band-hip-abduction", sets = 3, repsOrSeconds = "15/sisi", restSeconds = 30),
                    ProgramEntry("dumbbell-lateral-lunge", sets = 3, repsOrSeconds = "8/sisi", restSeconds = 45),
                    ProgramEntry("bodyweight-alternating-reverse-lunges", sets = 3, repsOrSeconds = "10/sisi", restSeconds = 45),
                    ProgramEntry("dumbbell-goblet-bulgarian-split-squat", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 60),
                ),
            ),
        ),
    ),
    PadelProgram(
        id = "recovery-desk-reset",
        nameId = "Recovery & Desk Reset",
        nameEn = "Recovery & Desk Reset",
        descId = "Peregangan leher, punggung, dan pergelangan untuk pemulihan harian.",
        descEn = "Neck, back and wrist stretches for daily recovery.",
        level = "Pemula",
        icon = "recovery",
        sessions = listOf(
            ProgramSession(
                nameId = "Sesi A — Leher & Bahu",
                nameEn = "Session A — Neck & Shoulders",
                exercises = listOf(
                    ProgramEntry("seated-chin-tuck-neck-retraction", sets = 2, repsOrSeconds = "10", restSeconds = 15),
                    ProgramEntry("seated-lateral-neck-flexion-hold", sets = 2, repsOrSeconds = "20 detik/sisi", restSeconds = 15),
                    ProgramEntry("neck-curl", sets = 2, repsOrSeconds = "10", restSeconds = 15),
                    ProgramEntry("neck-extension", sets = 2, repsOrSeconds = "10", restSeconds = 15),
                    ProgramEntry("seated-shoulder-rolls-scapular-retraction", sets = 2, repsOrSeconds = "10", restSeconds = 15),
                    ProgramEntry("arm-circles-front-back", sets = 2, repsOrSeconds = "10/sisi", restSeconds = 15),
                ),
            ),
            ProgramSession(
                nameId = "Sesi B — Punggung & Pergelangan",
                nameEn = "Session B — Back & Wrists",
                exercises = listOf(
                    ProgramEntry("seated-pelvic-tilt-anterior-posterior", sets = 2, repsOrSeconds = "10", restSeconds = 15),
                    ProgramEntry("seated-thoracic-extension-chest-opener", sets = 2, repsOrSeconds = "8/sisi", restSeconds = 15),
                    ProgramEntry("seated-wrist-extensor-stretch", sets = 2, repsOrSeconds = "20 detik/sisi", restSeconds = 15),
                    ProgramEntry("seated-wrist-flexor-stretch", sets = 2, repsOrSeconds = "20 detik/sisi", restSeconds = 15),
                    ProgramEntry("abdominals-stretch-variation-one", sets = 2, repsOrSeconds = "20 detik", restSeconds = 15),
                    ProgramEntry("abdominals-stretch-variation-two", sets = 2, repsOrSeconds = "20 detik", restSeconds = 15),
                ),
            ),
        ),
    ),
)

val PROGRAM_LEVELS: List<String> = listOf("Pemula", "Menengah", "Lanjut")

fun programsOfLevel(level: String): List<PadelProgram> =
    padelPrograms().filter { it.level == level }

fun programById(id: String): PadelProgram? =
    padelPrograms().firstOrNull { it.id == id }
