# Riset UX: Custom Workout Builder Flow (Hevy · Strong · NTC)

Tanggal: 2026-12-26 · Sumber: Hevy Help Center, Strong Help Center, wigolo research (16 sumber).

## Temuan utama

| # | Temuan | Sumber |
|---|--------|--------|
| 1 | **"Add exercise" adalah aksi utama.** Hevy: tap **+ Add exercise** saat membuat/mengedit routine — membuka library yang bisa dicari, lalu latihan masuk ke daftar routine. | Hevy Help: *Build a Workout Program* |
| 2 | **Routine = daftar latihan berurutan**, tiap latihan punya sets/reps. Disimpan sekali, bisa dipakai berulang kapan pun. | Hevy Help: *What is a Routine?* |
| 3 | **Dua pintu masuk setara:** "Empty Workout" (mulai kosong lalu tambah latihan) dan "Workout Template/Routine" (mulai dari yang tersimpan). | Strong Help: *My First Workout* |
| 4 | **Saat sesi berjalan tetap bisa edit:** tambah/hapus latihan, tambah set, reorder (drag handle di nama latihan). | Strong Help: *Performing and Modifying a Workout* |
| 5 | **Save-as-template setelah selesai:** "If you expect to perform the same workout again, save it as a Template." — template bisa diubah/diperbarui. | Strong Help: *My First Workout* / *Update Template* |
| 6 | **Reorder wajib ada** (drag-and-drop di nama latihan) — urutan latihan adalah bagian dari desain latihan. | Hevy Help, Strong Help |
| 7 | **Routine dikelompokkan per folder/program** (Workout tab → folder), bukan daftar datar. | Hevy Help: *Build a Workout Program* |

## Kesimpulan desain untuk Padel Workout

Urutan flow yang dipakai aplikasi sejenis:

```
PUSTAKA (680 latihan)
  └─ tap latihan → detail → [＋ Tambah ke latihan kustom]
        ↓ (draft)
BUAT (Builder)
  ├─ header: nama latihan + tanggal
  ├─ daftar latihan (bisa diubah urutannya, tiap baris: nama, set, reps/detik, istirahat, 3D ▶, hapus)
  ├─ [＋ Tambah dari Pustaka]  ← CTA utama, membuka Pustaka dalam mode pilih
  ├─ ringkasan: total latihan · estimasi durasi
  └─ [Simpan latihan] → masuk daftar "Latihan tersimpan"
        ↓
LATIHAN TERSIMPAN (list di Builder / Progres)
  ├─ kartu: nama, jumlah latihan, tanggal, durasi
  ├─ [▶ Mulai] → putar latihan berurutan di Player 3D (satu per satu, navigasi lanjut/kembali)
  └─ [⋯] → edit / hapus
```

## Prinsip yang diambil

1. **Builder tidak pernah kosong tanpa jalan keluar.** Empty state = CTA besar "＋ Tambah dari Pustaka", bukan teks pasif.
2. **Dua pintu masuk**: dari Pustaka (pilih latihan → masuk draft) dan dari Builder (tombol tambah). Program → "Mulai sesi" tetap mengisi draft.
3. **Hasil simpan harus terlihat**: daftar "Latihan tersimpan" dengan tombol "▶ Mulai" — ini yang membuat Builder bernilai.
4. **Urutan latihan bisa diubah** (paling tidak: tombol naik/turun; drag & drop jika sempat).
5. **Edit setelah simpan** (buka kembali ke Builder) — sesuai Strong "update template".
6. **Autosave draft** — draft tidak hilang saat pindah tab.
