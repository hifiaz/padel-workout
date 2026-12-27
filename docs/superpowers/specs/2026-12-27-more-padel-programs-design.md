# Lebih Banyak Program Padel (Katalog Program)

Tanggal: 2026-12-27
Status: menunggu persetujuan

## Maksud & Kenapa

Saat ini hanya ada 5 program padel hardcoded, dan baru 52 dari 680 latihan katalog
yang terpakai. Pemain yang mau eksplorasi (atau mau fokus ke satu kebutuhan seperti
grip, kecepatan, kondisi fisik) tidak punya pilihan. Tujuan: **banyak program
terkurasi** sehingga halaman Program terasa seperti katalog yang bisa dijelajahi,
tanpa kehilangan kualitas kurasi dan tanpa membuat Beranda penuh.

## Tujuan

- Tambah 12 program baru → total **17 program** (5 lama + 12 baru), semua terkurasi.
- Setiap program punya 1–2 sesi, 5–8 latihan/sesi, dengan set/reps/istirahat yang wajar.
- Semua `exerciseId` valid terhadap katalog asli 680 latihan.
- Halaman Program dikelompokkan per level (Pemula / Menengah / Lanjut) + filter level ringan.
- Beranda hanya menampilkan **3 program** di daftar, plus "Lihat semua →" ke tab Program.
- Bilingual ID/EN.

## Non-tujuan

- Tidak ada generator program otomatis dari katalog (pendekatan C ditolak).
- Tidak ada data dinamis / remote / database untuk program (tetap hardcoded).
- Tidak mengubah alur sesi berjalan, builder, atau library.

## Anti-tujuan

- Daftar Program yang 17 kartu lurus tanpa pengelompokan (terlalu berat, tidak bisa dibedakan).
- Program baru yang sekadar "daftar semua latihan" tanpa tema yang jelas.

## Pendekatan yang Dipertimbangkan

- **A. Statis saja**: 10 program baru di `PadelPrograms.kt`, daftar Program satu kolom.
  Sederhana, tapi 15 program tanpa pengelompokan/search bikin daftar Beranda sangat
  panjang dan pengguna tidak bisa memilah. Ditolak.
- **B. Statis + katalog terkelompok per level (DIPILIH)**: 12 program baru hardcoded,
  daftar Program dikelompokkan per level dengan filter ringan, Beranda menampilkan 3
  program pilihan + "Lihat semua →". Cukup banyak, tetap terkurasi, risiko kecil.
- **C. Hybrid dengan generator otomatis dari katalog**: puluhan program otomatis
  berdasarkan tag otot/set. Paling "banyak", tapi kualitas kurasi rendah dan bisa
  menyesatkan pemula. Ditolak.

## Keputusan

### 1. Program baru (12)

| id | Nama (EN = ID) | Level | Tema |
|---|---|---|---|
| `speed-agility` | Speed & Agility | Menengah | Akselerasi, deselerasi, gerak lateral |
| `grip-wrist-forearm` | Grip, Wrist & Forearm | Pemula | Cegah tennis elbow, pegangan raket |
| `rotator-cuff-smash` | Rotator Cuff & Smash Power | Menengah | Bahu eksplosif untuk smash/bandeja |
| `knee-ankle-resilience` | Knee & Ankle Resilience | Pemula | Tibialis, calf, mobilitas pergelangan |
| `hip-mobility-deep` | Hip Mobility Deep | Pemula | Pinggul & thoracal untuk split-step/rotasi |
| `conditioning-court` | Conditioning for the Court | Lanjut | Ketahanan cardio set panjang |
| `anti-extension-core` | Anti-Extension Core | Menengah | Core anti-ekstensi & rotasi terkontrol |
| `glute-hip-power` | Glute & Hip Power | Menengah | Hip thrust, abduksi, ekstensi pinggul |
| `explosive-upper-body` | Explosive Upper Body | Lanjut | Push/press eksplosif & stabilitas bahu |
| `posterior-chain` | Posterior Chain Strength | Lanjut | Hinge, hamstring, lower back |
| `balance-proprioception` | Balance & Proprioception | Pemula | Single-leg balance, kontrol tubuh |
| `desktop-reset` | Recovery & Desk Reset | Pemula | Peregangan leher, punggung, pergelangan |

Catatan level: 6 Pemula, 5 Menengah, 1 Lanjut → distribusi lebih datar; `full-body-strength`
(Lanjut) tetap satu-satunya yang berat. Bila perlu, salah satu dari Menengah (mis.
`explosive-upper-body`) dinaikkan ke Lanjut agar tiap level punya ≥2 program.

Setiap program mengikuti pola `PadelProgram` yang ada: `nameId = nameEn`, `descId`/`descEn`
berbeda bahasa, `icon` string baru, `sessions` 1–2 dengan nama "Sesi A/B — ...".

### 2. Data & logika murni (`PadelPrograms.kt`)

- Tambah helper `fun programsByLevel(): Map<String, List<PadelProgram>>` (atau
  `fun programsOfLevel(level: String): List<PadelProgram>`) — urutan level tetap
  `Pemula, Menengah, Lanjut`, program dalam level urut seperti deklarasi.
- `HomeLogic.recommendedFor(level)` tetap: program pertama yang cocok level. Karena
  sekarang tiap level punya beberapa program, rekomendasi tetap deterministik.
- **Beranda**: `Program Padel` section menampilkan `padelPrograms().take(3)` + baris
  "Lihat semua →" yang pindah ke tab Program (memakai `PadelTabs.programs`). Kartu
  Quick "Program" tetap menampilkan total jumlah program.

### 3. Halaman Program

- Header: judul + segmented filter level (`Semua` · `Pemula` · `Menengah` · `Lanjut`)
  memakai `CourtComponents` yang ada (gaya segmented di Pengaturan).
- Default filter: `Semua`. Saat filter `Semua`, daftar diratakan; saat filter level
  dipilih, hanya program level itu. (Tidak perlu header grup terpisah bila filter sudah ada;
  bila `Semua`, tambahkan label kecil level di kartu — sudah ada "N sesi · LEVEL".)
- Kartu program tetap seperti sekarang (nama, deskripsi, "N sesi · LEVEL").
- Pencarian tidak ditambahkan (keputusan: filter level cukup; 17 item masih kecil).

### 4. String & terjemahan

- Tambah `Strings.programsAll` ("All"/"Semua"), `Strings.fewPrograms`? Tidak perlu.
- Nama & deskripsi program sudah bilingual di data.

### 5. Test

- `PadelProgramsTest`:
  - ganti `thereAreExactly5Programs` → `thereAreAtLeast5Programs` / jumlah persis 17
    (`assertEquals(17, padelPrograms().size)`).
  - `programIdsMatchSpec` → cek 5 ID lama tetap ada + 12 ID baru ada (set 17).
  - Semua test validasi lain (`everyProgramHasLevelAndName`, `everySessionHasEntries`,
    `everyExerciseIdExistsInRealCatalog`) otomatis berlaku ke 17 program.
  - Tambah test: setiap level (Pemula/Menengah/Lanjut) punya ≥1 program; id unik.
- `HomeLogicTest`: tetap lulus (rekomendasi level masih ada).
- Data baru ditulis test-first: tambahkan dulu ekspektasi 17 & ID baru (RED), lalu isi
  data (GREEN).

## Yang Diserahkan ke Builder

- Isi sesi/latihan tiap program baru (dipilih dari katalog, tema harus jelas).
- Penempatan helper `programsOfLevel` dan pemakaiannya di `ProgramsTab`.
- Gaya segmented control mengikuti komponen yang sudah ada di `SettingsScreen.kt`.
