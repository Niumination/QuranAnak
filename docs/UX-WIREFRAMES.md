# UX Wireframes & Design Tokens — QuranAnak

Status: dokumen desain Fase 2. Mengikat sebelum coding F3/F4.
Sumber kebenaran produk: [`LANDASAN-DAN-ROADMAP.md`](LANDASAN-DAN-ROADMAP.md).
Sumber layar nyata: `ui/QuranAnakApp.kt` dan `ui/LearningScreens.kt` (v0.1.0).
Bila wireframe dan kode berbeda, wireframe ini target — kode menyesuaikan saat F3/F4.

Cakupan: 12 layar (9 layar nyata v0.1 + 3 layar roadmap F4 yang belum ada).
Layar roadmap ditandai **[BARU — F4]**.

---

## 1. Design tokens

### 1.1 Palet

| Token | Hex | Pemakaian | Catatan |
|---|---|---|---|
| `Teal` | `#0F766E` | Aksi utama, tombol besar, progres, header aktif | Warna merek. Rasio kontras terhadap putih ≈ 5.4:1 (lolos AA teks normal) |
| `TealDark` | `#0B5A54` | Teks Arab, judul kartu | Turunan Teal, hanya untuk teks di atas putih/krem |
| `Cream` | `#FFF7E6` | Latar aplikasi | Latar hangat, tidak menyilaukan di ruangan gelap |
| `AmberSoft` | `#FFE8B3` | Kartu contoh huruf, kartu giliran anak, sorotan lembut | Bukan warna peringatan; hanya penguat perhatian |
| `Ink` | `#1F2937` | Teks utama | Kontras ≈ 14:1 di atas krem |
| `GraySoft` | `#6B7280` | Teks sekunder, label kecil, keterangan | Jangan dipakai untuk teks Arab |
| `White` | `#FFFFFF` | Permukaan kartu | Kartu selalu di atas Cream, jangan di atas gambar |
| `SuccessBg` | `#D9F2E3` | Status selesai / benar | Latar, bukan teks |
| `ErrorBg` | `#FDE8E8` | Status salah / zona hapus | Latar, bukan teks |
| `ErrorText` | `#B91C1C` | Teks salah, tombol hapus | Hanya untuk kegagalan, tidak untuk dekorasi |
| `SkyBg` | `#E3F2FD` | Kartu menu Dengar & Tiru | Dekorasi kategori |
| `RoseBg` | `#FCE4EC` | Kartu menu Hafalan | Dekorasi kategori |
| `LavenderBg` | `#EDE7F6` | Kartu menu Paham Makna | Dekorasi kategori |
| `MintBg` | `#E0F2F1` | Kartu potongan ayat, kartu menu huruf | Dekorasi kategori |
| `GreenLeafBg` | `#F1F8E9` | Kartu menu Orang Tua | Dekorasi kategori |
| `AmberAction` | `#F59E0B` | Tombol "Sekarang Giliranku" | Satu-satunya aksen oranye; jangan dipakai dua kali per layar |

Aturan paket warna: satu layar maksimal **satu** warna aksen kuat (Teal atau
AmberAction), sisanya netral Cream/White/Ink. Warna latar kategori hanya dekorasi
60% area; jangan dijadikan latar teks Arab.

### 1.2 Tipografi

| Peran | Ukuran | Berat | Line-height | Font | Aturan keras |
|---|---|---|---|---|---|
| Arab ayat utama | **38 sp** | Bold | 1.7× (≈65 sp) | LPMQ Isep Misbah / KFGQPC Uthman Taha Naskh | Tidak boleh < **32 sp** untuk ayat di layar belajar |
| Arab ayat sekunder | **34 sp** | Bold | 1.7× | sama | Layar makna/hafalan penuh |
| Arab potongan | **26–30 sp** | Bold | 1.6× | sama | Potongan per kata di kartu |
| Arab huruf tunggal | **110 sp** | Bold | 1.2× | sama | Hanya layar Detail Huruf |
| Arab grid huruf | **32 sp** | Bold | 1.2× | sama | Grid 4 kolom |
| Judul layar (header) | **23 sp** | ExtraBold | 1.2× | Sans sistem | Satu baris, jangan dipotong |
| Judul kartu / tombol besar | **17–19 sp** | ExtraBold / Bold | 1.3× | Sans sistem | |
| Tubuh | **14–16 sp** | Normal | 1.4× (20–24 sp) | Sans sistem | Jangan < 14 sp untuk teks yang harus dibaca anak |
| Label kecil / keterangan | **12–13 sp** | Normal / Bold | 1.4× | Sans sistem | Hanya untuk info sekunder orang tua |

**Aturan mutlak:** teks Arab di layar mana pun **tidak pernah di bawah 28 sp**.
Bila ruang sempit (grid, kartu kecil), perkecil jumlah kata per kartu — jangan
perkecil font. Angka 28 sp adalah lantai aksesibilitas, 32–38 sp adalah target.

### 1.3 Spasi, radius, sentuh

| Token | Nilai | Pakai |
|---|---|---|
| `space-xs` | 6 dp | Jarak label ke nilai |
| `space-s` | 10 dp | Jarak antar chip, antar tombol berdampingan, grid gap |
| `space-m` | 12–14 dp | Jarak antar kartu di daftar |
| `space-l` | 18–22 dp | Padding dalam kartu besar, padding layar horizontal 18 dp |
| `space-xl` | 28–36 dp | Jarak antar blok besar, padding hero |
| `radius-card` | 22–24 dp | Kartu standar |
| `radius-hero` | 28 dp | Kartu hero, kartu ayat |
| `radius-pill` | 50% | Chip, segmen pemilih |
| `radius-small` | 16–18 dp | Kotak opsi kuis, potongan ayat |
| `tap-min` | **48×48 dp** | Semua target sentuh, tanpa kecuali |
| `tap-primary` | 56 dp tinggi | Tombol besar anak |
| `stroke-focus` | 3 dp | Cincin fokus TalkBack/switch access |

Padding layar standar: horizontal **18 dp**, atas **16 dp**, bawah **16 dp**.
Jarak vertikal antar item daftar: **12–14 dp**.

### 1.4 Ikonografi

- Emoji statis benda/alam/objek saja (🌙 ⭐ 📖 🌱 🐘). Tidak ada avatar bernyawa
  yang berperan sebagai guru atau meniru ibadah (landasan §2.4).
- Ikon aksi memakai teks + emoji, bukan ikon garis tanpa label: `🔊 Dengar`,
  `🎤 Sekarang Giliranku`, `⭐ Aku Bisa!`.
- Setiap elemen emoji wajib punya `contentDescription` bernama barangnya, mis.
  "bintang", "bulan", "buku" — TalkBack tidak boleh membaca "emoji bintang".

---

## 2. Peta navigasi

```
Beranda
├── Peta Petualangan [BARU — F4]  → Dengar & Tiru (per surah)
├── Kenal Huruf                   → Detail Huruf
├── Baca Kata                     (daftar kata)
├── Dengar & Tiru                 (per surah, per ayat, per potongan)
├── Hafalan                       (2 level sembunyi kata)
├── Paham Makna                   (makna + amalan + kuis)
└── Untuk Orang Tua → Gerbang Matematika → Dasbor Orang Tua
```

Tombol kembali fisik = tombol `← Kembali` di header, perilaku sama:
Detail Huruf → Kenal Huruf; Dasbor → Gerbang; layar lain → Beranda.

---

## 3. Wireframes

Keterangan notasi: `▓` area tap, `▸` tombol, `[ ]` chip, `···` daftar menggulir,
`★` bintang, `✓` selesai, `🔒` terkunci. Lebar acuan 360 dp (ponsel kecil).

### 3.1 Beranda

```
┌────────────────────────────────────────────┐
│ ╔════════════════════════════════════════╗ │
│ ║ Assalamu'alaikum, Teman Kecil! 👋      ║ │  hero gradient #0F766E→#14919B
│ ║ Yuk belajar membaca, menghafal, dan    ║ │  radius 28, padding 22
│ ║ memahami Al-Qur'an — sedikit demi      ║ │  judul 26sp, body 15sp
│ ║ sedikit, setiap hari.                  ║ │
│ ║ [⭐ 12 bintang] [🔤 9 huruf dikenal]   ║ │  chip putih alpha 22%
│ ╚════════════════════════════════════════╝ │
│                                            │
│ ┌────────────────────────────────────────┐ │
│ │ 🎯 Misi Hari Ini                       │ │  kartu putih radius 24
│ │ Mulai dari Al-Fatihah ayat 1: dengar,  │ │  body 14sp gray
│ │ tiru, lalu tekan "Aku Bisa!"           │ │
│ │ ▓▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░  4/11 ayat  │ │  bar 10dp radius 8
│ └────────────────────────────────────────┘ │
│                                            │
│ ┌──────────────┐  ┌──────────────┐         │  2 kolom, tinggi 150
│ │ ابت  (36sp)  │  │ 📖           │         │  radius 24
│ │ Kenal Huruf  │  │ Baca Kata    │         │  judul 18sp, desk 13sp
│ │ 28 huruf     │  │ Huruf jadi   │         │  latar MintBg / AmberSoft
│ └──────────────┘  └──────────────┘         │
│ ┌──────────────┐  ┌──────────────┐         │
│ │ 👂           │  │ 🧠           │         │  SkyBg / RoseBg
│ │ Dengar&Tiru  │  │ Hafalan      │         │
│ └──────────────┘  └──────────────┘         │
│ ┌──────────────┐  ┌──────────────┐         │
│ │ 💡           │  │ 👨‍👩‍👧        │         │  LavenderBg / GreenLeafBg
│ │ Paham Makna  │  │ Untuk Orang  │         │
│ └──────────────┘  └──────────────┘         │
│                                            │
│   Tanpa iklan • Tanpa internet • Suara     │  12sp gray, tengah
│   contoh dibaca perangkat • v0.1.0         │
└────────────────────────────────────────────┘
```

Catatan: baris badge (bintang, huruf) wajib di atas lipatan. Misi harian
berganti teks: bila `0 ayat` → ajakan mulai; bila `>0` → ajakan mengulang.
Peta Petualangan masuk sebagai kartu lebar (full-width) **di atas** grid 6 menu
saat F4 mendarat.

### 3.2 Peta Petualangan **[BARU — F4]**

11 simpul: Al-Fatihah lalu An-Nas → Al-Fil (Juz 30 urut dari terpendek).
Jalur berkelok, satu simpul = satu surah, bukan labirin bebas.

```
┌────────────────────────────────────────────┐
│ ← Kembali            Peta Petualangan      │
│                                            │
│  Awan ☁        Bintang ⭐       Bulan 🌙   │  ornamen statis, no karakter
│                                            │
│   ╔══════════╗                             │
│   ║ ✓ Al-Fatihah 7 ayat   ★★★  ║  selesai  │  latar SuccessBg
│   ╚══════════╝                             │  radius 24
│        ╲                                   │
│         ╲                                  │
│      ╔══════════╗                          │
│      ║ ▶ An-Nas   6 ayat       ║  terbuka  │  latar putih, border Teal 2dp
│      ╚══════════╝                          │  tombol "Lanjut" di dalam
│           ╲                                │
│            ╲                               │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Falaq  5 ayat │  terkunci     │  latar krem, teks gray
│      └──────────────┘                      │  belum bisa diketuk
│            ⋮                               │
│      ┌──────────────┐                      │
│      │ 🔒 An-Nasr  3 ayat │                │
│      └──────────────┘                      │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Kafirun 6   │                │
│      └──────────────┘                      │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Kautsar 3   │                │
│      └──────────────┘                      │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Ma'un  7    │                │
│      └──────────────┘                      │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Quraisy 4   │                │
│      └──────────────┘                      │
│      ┌──────────────┐                      │
│      │ 🔒 Al-Fil    5    │  ← simpul 11    │
│      └──────────────┘                      │
│                                            │
│  Progres: 1/11 surah selesai               │  bar tipis 8dp
└────────────────────────────────────────────┘
```

Aturan status:
- **✓ selesai** — semua ayat surah ada di `completedAyahs()`; latar `SuccessBg`,
  ketuk = buka Dengar & Tiru surah itu (mode ulang).
- **▶ terbuka** — surah berikutnya setelah surah selesai; latar putih, border Teal
  2 dp, satu tombol jelas "Lanjut". **Selalu tepat satu** simpul terbuka.
- **🔒 terkunci** — sisanya; ketuk menampilkan pesan lembut "Selesaikan An-Nas
  dulu ya", bukan kunci mati tanpa penjelasan. `contentDescription` penuh:
  "Al-Falaq, terkunci".
- Al-Fatihah selalu terbuka sebagai simpul pertama; bintangnya menampilkan
  jumlah ayat yang dikuasai (maks 7), bukan angka kompetitif.

### 3.3 Kenal Huruf

```
┌────────────────────────────────────────────┐
│ ← Kembali              Kenal Huruf         │
│ Ketuk satu huruf untuk mendengar           │  14sp gray
│ sebutannya dan melihat contoh kata.        │
│                                            │
│ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐        │  grid 4 kolom
│ │  ا   │ │  ب   │ │  ت   │ │  ث   │        │  gap 10, tinggi ≥ 84
│ │ Alif │ │ Ba   │ │ Ta   │ │ Tsa  │        │  glyph 32sp, nama 12sp
│ │ ★🦁  │ │      │ │      │ │      │        │  ✔ dikenal = MintBg
│ └──────┘ └──────┘ └──────┘ └──────┘        │  belum = putih
│ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐        │
│ │  ج   │ │  ح   │ │  خ   │ │  د   │        │
│ │ Jim  │ │ Ha   │ │ Kha  │ │ Dal  │        │
│ └──────┘ └──────┘ └──────┘ └──────┘        │
│        ··· 28 huruf, 7 baris ···           │
│                                            │
│  [ 9 dari 28 huruf dikenal ]               │  13sp gray, tengah
└────────────────────────────────────────────┘
```

Catatan: kartu dikenal menampilkan `⭐` + emoji contoh (benda statis). Target
sentuh per sel minimal 48 dp **di kedua sumbu**; pada 360 dp, 4 kolom × 76 dp
masih lolos setelah padding 18 dp. Jangan naikkan ke 5 kolom di layar sempit.

### 3.4 Detail Huruf

```
┌────────────────────────────────────────────┐
│ ← Kembali                Huruf Ba           │
│ ┌────────────────────────────────────────┐ │
│ │                                        │ │  kartu putih radius 28
│ │                 ب                      │ │  glyph 110sp Teal
│ │                                        │ │
│ │        Ba  —  bunyi: b                 │ │  22sp ExtraBold
│ │                                        │ │
│ │ ▸ 🔊 Dengar Sebutan Huruf              │ │  BigButton Teal 56dp
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │  🦆        بَطَّة                        │ │  kartu AmberSoft radius 24
│ │            Baththah = Bebek            │ │  Arab 36sp kanan, arti 16sp
│ └────────────────────────────────────────┘ │
│                                            │
│ ▸ ⭐ Aku Sudah Kenal Huruf Ini             │  → setelah tekan:
│ ┌────────────────────────────────────────┐ │  kartu SuccessBg
│ │ MasyaAllah! Huruf Ba sudah kamu kenal ⭐│ │  "Huruf Ba sudah kamu kenal. Hebat!"
│ └────────────────────────────────────────┘ │
│                                            │
│ ┌────────────────┐  ┌────────────────┐     │
│ │ ← Alif         │  │ Ta →           │     │  tombol abu 48dp+
│ └────────────────┘  └────────────────┘     │
│         Huruf 2 dari 28                    │  13sp gray tengah
└────────────────────────────────────────────┘
```

Catatan: tombol "Aku Sudah Kenal" **hilang** setelah huruf dikenal dan diganti
kartu penguatan; jangan izinkan bintang dobel (sudah dijaga `awardOnce`).

### 3.5 Baca Kata

```
┌────────────────────────────────────────────┐
│ ← Kembali               Baca Kata          │
│ Ketuk kartu untuk mendengar kata Arabnya.  │
│ Baca latinnya, lalu cari artinya bersama   │
│ Ayah/Bunda.                                │
│                                            │
│ ┌────────────────────────────────────────┐ │  kartu putih radius 22
│ │ Allaah                       اللَّه     │ │  latin 19sp, Arab 30sp
│ │ Allah                          🔊      │ │  arti 14sp gray
│ │ dari Surah Al-Fatihah                  │ │  12sp Teal
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Ar-Rahmaani               الرَّحْمَٰنِ   │ │
│ │ Maha Pengasih                🔊        │ │
│ │ dari Surah Al-Fatihah                  │ │
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Al-Hamdu                 الْحَمْدُ      │ │
│ │ Segala puji                  🔊        │ │
│ └────────────────────────────────────────┘ │
│        ··· 10 kata, menggulir ···          │
└────────────────────────────────────────────┘
```

Catatan: seluruh kartu adalah target tap (bukan hanya ikon 🔊). Arab tetap
30 sp, tidak boleh mengecil walau judul latin panjang — biarkan latin memotong
baris, jangan Arab.

### 3.6 Dengar & Tiru

```
┌────────────────────────────────────────────┐
│ ← Kembali            Dengar & Tiru         │
│ ┌────────────────┐ ┌────────────────┐      │  pemilih surah, segmen
│ │  Al-Fatihah    │ │   Al-Ikhlas    │      │  aktif = Teal
│ └────────────────┘ └────────────────┘      │
│ ┌────────────────────────────────────────┐ │
│ │ Ayat 1 dari 7        ✓ Sudah dikuasai  │ │  13sp, status Teal
│ │                                        │ │  kartu radius 26
│ │        بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ  │ │  Arab 38sp, karaoke
│ │                                        │ │  ▓▓▓▓▒▒▒▒▒ = kata aktif
│ │        Bismillāhir-raḥmānir-raḥīm      │ │  latin 15sp
│ │                                        │ │
│ │  ▶ Putar   ⏹ Stop   ↻ 3x   ↻ 5x        │ │  kontrol audio (F3)
│ │  Suara: qari (berlisensi) / TTS        │ │  label kejujuran
│ └────────────────────────────────────────┘ │
│                                            │
│ 👂 Dengar potongan kecil, lalu ulangi:     │
│ ┌────────────────────────────────────────┐ │
│ │ 🔊           بِسْمِ اللَّهِ             │ │  MintBg radius 18
│ └────────────────────────────────────────┘ │  Arab 26sp, tinggi ≥ 48
│ ┌────────────────────────────────────────┐ │
│ │ 🔊        الرَّحْمَٰنِ الرَّحِيمِ        │ │
│ └────────────────────────────────────────┘ │
│                                            │
│ ▸ 🔊 Dengar Ayat Lengkap                   │  Teal
│ ▸ 🎤 Sekarang Giliranku                    │  AmberAction
│                                            │
│ ┌────────────────────────────────────────┐ │  panel giliran anak
│ │ Sekarang ulangi ayatnya dengan suara    │ │  AmberSoft
│ │ keras ya. Ayah/Bunda mendengarkan.      │ │
│ │ ▸ ⭐ Aku Bisa!   ▸ ↻ Ulang Lagi        │ │
│ │ ▸ 🎤 Rekam & Bandingkan (F4)           │ │  rekam lokal
│ └────────────────────────────────────────┘ │
│                                            │
│ ┌────────────────┐  ┌────────────────┐     │
│ │ ← Ayat Sebelum │  │ Ayat Berikut → │     │
│ └────────────────┘  └────────────────┘     │
└────────────────────────────────────────────┘
```

Catatan: label suara wajib jujur — bila masih TTS, tulis "Suara: TTS perangkat
(sementara)". Bila audio qari terunduh, tulis "Suara: qari — lisensi tercatat".
Status fallback tidak boleh disembunyikan di menu bantuan.

### 3.7 Hafalan (2 level sembunyi kata)

```
┌────────────────────────────────────────────┐
│ ← Kembali                Hafalan           │
│ ┌────────────────┐ ┌────────────────┐      │
│ │  Al-Fatihah    │ │   Al-Ikhlas    │      │
│ └────────────────┘ └────────────────┘      │
│ ┌──────────────────┐ ┌──────────────────┐  │
│ │ Mudah: 1 kata    │ │ Sulit: separuh   │  │  level aktif = Teal
│ │ hilang           │ │ hilang           │  │
│ └──────────────────┘ └──────────────────┘  │
│                                            │
│ ┌────────────────────────────────────────┐ │
│ │ Ayat 1                                 │ │
│ │                                        │ │
│ │   بِسْمِ ░░░░░░ الرَّحْمَٰنِ الرَّحِيمِ   │ │  kata hilang = kotak
│ │                                        │ │  Arab 32sp, JANGAN < 28
│ │ ▸ 🙈 Sembunyikan   ▸ 🔊 Dengar         │ │  toggle + TTS
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Ayat 2                                 │ │
│ │   الْحَمْدُ لِلَّهِ ░░░░░░ الْعَالَمِينَ   │ │
│ │ ▸ 👀 Intip Jawaban  ▸ 🔊 Dengar        │ │
│ └────────────────────────────────────────┘ │
│           ··· 7 ayat ···                   │
│ ┌────────────────────────────────────────┐ │
│ │ ✓ Ayat yang sudah dikuasai (3)         │ │  SuccessBg
│ │ • Al-Fatihah ayat 1                    │ │
│ │ • Al-Fatihah ayat 2                    │ │
│ │ • Al-Fatihah ayat 3                    │ │
│ └────────────────────────────────────────┘ │
└────────────────────────────────────────────┘
```

Aturan level: **Mudah** menyembunyikan 1 kata per ayat; **Sulit** menyembunyikan
separuh kata. Kata tersembunyi tetap memakan lebar glyph yang sama supaya
panjang ayat tidak "melompat" saat diintip. Intip = tampil penuh, bukan
menghapus progres.

### 3.8 Paham Makna

```
┌────────────────────────────────────────────┐
│ ← Kembali             Paham Makna          │
│ Makna disederhanakan dari terjemahan       │  12sp gray, jujur
│ Kemenag RI. Perlu diperiksa guru.          │
│ ┌────────────────┐ ┌────────────────┐      │
│ │  Al-Fatihah    │ │   Al-Ikhlas    │      │
│ └────────────────┘ └────────────────┘      │
│ ┌────────────────────────────────────────┐ │
│ │ 🌙                          Ayat 1     │ │  emoji statis 30sp
│ │        بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ  │ │  Arab 32sp
│ │        Bismillāhir-raḥmānir-raḥīm      │ │  14sp gray
│ │                                        │ │
│ │ Dengan nama Allah, aku mulai membaca.  │ │  makna anak 16sp/24
│ │                                        │ │
│ │ ┌────────────────────────────────────┐ │ │  kotak amal MintBg
│ │ │ 🌱 Amalkan: Mulai setiap pekerjaan │ │ │  radius 16
│ │ │    dengan bismillah.               │ │ │
│ │ └────────────────────────────────────┘ │ │
│ │                                        │ │
│ │ ❓ Siapa yang kita sebut saat mulai?    │ │  kuis 16sp
│ │ ┌────────────────────────────────────┐ │ │
│ │ │ Allah                              │ │ │  opsi 48dp
│ │ └────────────────────────────────────┘ │ │
│ │ ┌────────────────────────────────────┐ │ │
│ │ │ Burung                             │ │ │
│ │ └────────────────────────────────────┘ │ │
│ │ MasyaAllah, benar! ⭐                  │ │  atau "Belum tepat…"
│ └────────────────────────────────────────┘ │
│           ··· per ayat ···                 │
└────────────────────────────────────────────┘
```

Catatan: satu kartu = satu ayat, urut tidak boleh diacak. Opsi kuis diacak
posisinya (sudah `shuffled()` di kode), tapi jawaban benar selalu hijau setelah
dipilih. Kuis boleh diulang; bintang hanya sekali per kuis.

### 3.9 Gerbang Orang Tua

```
┌────────────────────────────────────────────┐
│ ← Kembali                Orang Tua         │
│ ┌────────────────────────────────────────┐ │
│ │ 🔒 Area orang tua                      │ │  kartu putih radius 24
│ │                                        │ │
│ │ Jawab dulu ya: 7 + 5 = ?               │ │  17sp gray
│ │                                        │ │
│ │ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐    │ │  4 opsi, 48dp+
│ │ │  10  │ │  11  │ │  12  │ │  13  │    │ │  benar = SuccessBg
│ │ └──────┘ └──────┘ └──────┘ └──────┘    │ │  salah = ErrorBg
│ │                                        │ │
│ │ ▸ Buka Panduan Orang Tua →             │ │  muncul setelah 12
│ │ Belum tepat — coba lagi ya, Ayah/Bunda.│ │  teks error
│ └────────────────────────────────────────┘ │
│                                            │
│ Catatan: gerbang ini menahan anak, bukan   │  12sp gray
│ mengunci orang tua. Soal diganti acak.     │
└────────────────────────────────────────────┘
```

Aturan: angka soal dan opsi **digenerate ulang** tiap kali layar dibuka (jangan
selalu 7+5); opsi salah tidak mengunci, hanya memberi pesan lembut. Tidak ada
batas percobaan — gerbang ini alat, bukan hukuman. Untuk Play Families, gerbang
harus lolos: tidak ada petunjuk jawaban di layar, tidak ada iklan di belakangnya.

### 3.10 Dasbor Orang Tua

```
┌────────────────────────────────────────────┐
│ ← Kembali          Panduan Orang Tua       │
│ ┌──────────────┐ ┌──────────────┐          │
│ │ ⭐ 12        │ │ 🔤 9/28      │          │  StatCard putih radius 20
│ │ bintang      │ │ huruf dikenal│          │  angka 22sp
│ └──────────────┘ └──────────────┘          │
│ ┌──────────────┐ ┌──────────────┐          │
│ │ 📖 4/11      │ │ 🎧 7         │          │
│ │ ayat dikuasai│ │ sesi belajar │          │
│ └──────────────┘ └──────────────┘          │
│                                            │
│ ┌────────────────────────────────────────┐ │  GuideCard putih
│ │ Cara mendampingi 10 menit setiap hari  │ │  judul 17sp TealDark
│ │ 1. Duduk bersama anak…                 │ │  14sp, 21 line-height
│ │ 2. Tahap urut: kenal huruf → …         │ │
│ │ 3. Bagi ayat menjadi potongan kecil…   │ │
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Setoran Hafalan (validasi ortu/guru)   │ │  [BARU — F4]
│ │ ┌────────────────────────────────────┐ │ │
│ │ │ ☐ Al-Fatihah ayat 1  [Dengar rekaman]│ │  centang 48dp
│ │ │ ☑ Al-Fatihah ayat 2  ✓ divalidasi  │ │  tanggal validasi
│ │ │ ☐ Al-Fatihah ayat 3                │ │
│ │ └────────────────────────────────────┘ │ │
│ │ ▸ Simpan validasi                      │ │
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Batas Waktu Layar                     │ │  [BARU — F4]
│ │ ( ) 15 menit  (•) 20 menit            │ │  radio 48dp
│ │ ( ) 30 menit  ( ) Mati                │ │
│ │ Istirahat otomatis setelah batas.     │ │
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Catatan kejujuran produk (v0.1)        │ │  GuideCard
│ └────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────┐ │
│ │ Privasi anak                           │ │  GuideCard
│ └────────────────────────────────────────┘ │
│                                            │
│ ▸ Atur Ulang Progres (merah #B91C1C)       │
│ ┌────────────────────────────────────────┐ │  konfirmasi inline
│ │ Hapus semua bintang dan progres?       │ │
│ │ ▸ Ya, hapus      ▸ Batal               │ │
│ └────────────────────────────────────────┘ │
└────────────────────────────────────────────┘
```

Aturan batas waktu: pilihan 15/20/30 menit/mati, default **20 menit**. Saat
tercapai: audio berhenti, layar istirahat penuh "Waktunya istirahat, teman
kecil 🌙" dengan satu tombol "Selesai" → Beranda; tidak ada tombol "lanjut
tanpa batas" di sisi anak. Orang tua dapat menaikkan batas hanya lewat gerbang.
Reset progres memakai konfirmasi dua tombol dan **tidak** bisa dibatalkan
setelah ditekan (sudah begitu di kode — pertahankan).

### 3.11 Layar Istirahat **[BARU — F4]**

```
┌────────────────────────────────────────────┐
│              (latar Cream penuh)           │
│                                            │
│                  🌙                        │  statis, 64sp
│                                            │
│         Waktunya istirahat,                │  26sp ExtraBold Ink
│            teman kecil                     │
│                                            │
│      Mata dan badan perlu istirahat.       │  15sp gray
│      Kita lanjut lagi nanti ya.            │
│                                            │
│         ▸ Selesai                          │  Teal 56dp
│                                            │
└────────────────────────────────────────────┘
```

Catatan: tanpa hitungan mundur kompetitif, tanpa suara cemas, tanpa nada gagal.

---

## 4. Interaction spec

### 4.1 Karaoke highlight

Dua mode, satu komponen:

1. **Mode ayat penuh** — seluruh ayat disorot sebagai satu blok saat audio
   berjalan: latar `AmberSoft` di belakang baris ayat aktif, teks tetap
   `TealDark`. Sorotan bergerak per ayat, bukan per karakter. Ini mode default
   bila audio tidak punya timestamp per kata.
2. **Mode potongan** — satu potongan/kata aktif diberi latar `AmberSoft` +
   `radius-small`; potongan lain `transparent`. Sorotan pindah mengikuti
   timestamp audio (`Media3 ExoPlayer` `onPositionChanged`), atau estimasi
   proporsional panjang kata bila timestamp tidak tersedia dari lisensi audio.

Aturan:
- Sorotan **tidak mengubah ukuran font** dan **tidak menggeser layout**
  (pakai latar/underlay, bukan padding yang berubah) — ayat tidak boleh
  melompat saat highlight berjalan.
- Saat audio berhenti/jeda, sorotan hilang dalam 150 ms; tidak ada highlight
  "nyangkut".
- Tap pada ayat = putar dari awal ayat itu. Tap pada satu potongan = putar
  potongan itu saja. Keduanya idempoten.

### 4.2 Umpan balik suara

- Sukses (benar, ayat selesai, huruf dikenal): **chime lembut** satu nada, durasi
  ≤ 400 ms, volume mengikuti media, tidak menutupi audio qari.
- Netral (tombol ditekan): klik halus opsional, sekali per tap.
- Salah (kuis/gerbang): **tanpa** suara buzzer. Hanya teks lembut + latar
  `ErrorBg`. Jangan pernah memakai nada "gagal".
- Semua suara mengikuti setelan sistem (mode senyap = senyap). Tidak ada musik
  latar.

### 4.3 Umpan balik taktil & visual

- Tombol besar turun 2 dp saat ditekan (skala 0.98), kembali 120 ms.
- Status selesai ditandai tiga lapis: ikon `✓`, warna `SuccessBg`, teks
  "Sudah dikuasai" — jangan hanya warna (buta warna).
- Tidak ada animasi berdenyut terus-menerus, tidak ada confetti yang bergerak
  lebih dari 1 detik, tidak ada karakter bernyawa merayakan.

### 4.4 Aturan permainan

- **Tanpa timer kompetitif** di layar anak. Tidak ada hitung mundur, tidak ada
  "kecepatan", tidak ada skor waktu.
- **Tanpa ranking** dan tanpa membandingkan anak dengan anak lain. Bintang
  bersifat pribadi dan kumulatif.
- Tidak ada nyawa/hati yang bisa habis; salah boleh diulang tanpa batas.
- Tidak ada notifikasi push, tidak ada pengingat harian yang mengejar anak
  (pengingat hanya untuk orang tua, dan itu opsional di F4).

### 4.5 Transisi

- Antar layar: fade 150 ms. Tidak ada slide horizontal agresif.
- Kembali selalu ke induk logis (lihat peta navigasi), bukan ke Beranda buta.
- Muat audio pertama kali: skeleton kartu + teks "Menyiapkan suara…", bukan
  spinner berputar di tengah layar.

---

## 5. Aksesibilitas

| Aturan | Angka / perilaku | Verifikasi |
|---|---|---|
| Font Arab minimum | **28 sp** di semua layar; target 32–38 sp | Uji di 360 dp: tidak ada ayat di bawah 32 sp |
| Ukuran teks sistem | Layout tidak pecah saat font sistem 130% | Uji TalkBack + font besar |
| Kontras teks | Teal di putih ≥ 4.5:1; Ink di Cream ≥ 12:1; GraySoft hanya ≥ 14 sp dan bukan teks Arab | Cek kontras tiap token |
| Target sentuh | ≥ **48×48 dp**, tombol utama ≥ 56 dp | Semua tombol, chip, opsi kuis, kotak centang |
| Jarak antar target | ≥ 8 dp | Grid huruf, opsi kuis |
| TalkBack — label | Setiap kontrol punya label bermakna: "Dengar sebutan huruf Ba", "Tandai huruf Ba sudah dikenal", "Putar ayat satu", "Ulang tiga kali" | Uji dengan TalkBack aktif di tiap layar |
| TalkBack — emoji | `contentDescription` = nama benda ("bintang", "bulan"), bukan "emoji" | Sapu Beranda + Detail Huruf |
| TalkBack — urutan | Urutan fokus = urutan visual; header dulu, aksi terakhir | Uji navigasi switch access |
| Status non-warna | Selesai/salah selalu ada ikon + teks, bukan warna saja | Buta warna simulasi |
| Teks Arab RTL | `textAlign = End`, arah paragraf RTL; latin tetap LTR | Ayat + latin bersebelahan tidak tertukar |
| Gerak | Hormati "hapus animasi" sistem; fade boleh, geser tidak wajib | Setelan developer |
| Suara | Semua aksi inti punya pasangan visual; aplikasi tetap bisa dipakai tanpa suara | Mode senyap |

---

## 6. Checklist implementasi F2 → F3/F4

- [ ] Token warna dipindah ke satu file `ui/Theme.kt` (sekarang tersebar di dua file).
- [ ] Ukuran Arab dijadikan token, bukan angka lepas per layar.
- [ ] Chip bintang/huruf di Beranda tetap di atas lipatan 360×640.
- [ ] Peta Petualangan ditambahkan sebagai layar baru dengan tepat satu simpul terbuka.
- [ ] Kontrol audio (putar/stop/repeat 3x/5x/loop) menggantikan tombol TTS tunggal.
- [ ] Label sumber suara tampil di setiap layar ber-audio (qari/TTS).
- [ ] Layar Istirahat + setelan batas waktu 15/20/30/mati.
- [ ] Panel setoran hafalan dengan centang validasi + tanggal.
- [ ] Semua target sentuh diaudit ≥ 48 dp.
- [ ] Semua kontrol diberi `contentDescription`.
