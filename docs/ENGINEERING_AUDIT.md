# Audit rekayasa GuitarLab

Tanggal audit 30 Desember 2026. Penilaian didasarkan pada kode, konfigurasi, aset, tes dan dokumen di repositori. Tingkat keparahan menunjukkan dampak terhadap tujuan produk dan integritas fungsi. Tidak ada bukti cukup untuk menyatakan perangkat lunak siap produksi. Pemeriksaan perangkat, performa dan keamanan dinamis belum berhasil dilakukan.

## Critical

Tidak ditemukan kerentanan kritis yang terbukti dari inspeksi ini. Absennya temuan bukan bukti bahwa semua kemungkinan kerentanan telah diuji.

## High

| ID | Temuan dan dampak | Status |
|---|---|---|
| H01 | MVP tuner dan latihan audio tidak tersedia. YinPitchDetector tidak digunakan UI, tidak ada AudioRecord, izin mikrofon, penilaian nada, ring buffer atau feedback sinyal. Aplikasi tidak memenuhi tujuan utama latihan interaktif. | Terbuka |
| H02 | Hanya tiga pelajaran dan satu kuis per pelajaran. Jawaban tertulis menandai pelajaran selesai tanpa memverifikasi keterampilan praktik. Tujuh tingkat, mayoritas topik pemula, materi prasyarat, penilaian keterampilan, dan pembelajaran adaptif belum ada. | Terbuka. Istilah selesai saat ini hanya menandakan kuis terjawab |
| H03 | Tidak ada Room, skema migrasi, transaksi, ekspor atau impor. SharedPreferences menyimpan ID selesai dan profil, tetapi tidak ada riwayat, pengukuran, cadangan atau verifikasi migrasi yang dibutuhkan produk. Penggunaan apply bersifat asinkron dan pemulihan setelah kegagalan proses belum diuji. | Terbuka |
| H04 | Onboarding, penyimpanan ulang, perubahan bahasa, rotasi, aksesibilitas, audio, mode pesawat dan peluncuran belum diuji pada perangkat. ADB gagal memulai daemon di lingkungan ini. Tidak ada pengujian UI atau instrumentasi. | Terbuka |
| H05 | Audio hanya dihentikan saat fokus jendela hilang. Lifecycle berhenti adalah kejadian terpisah sehingga pemutaran berpotensi berlanjut saat Activity berhenti. | Diperbaiki dengan observer ON_STOP selain listener fokus. Perlu verifikasi perangkat |
| H06 | YinPitchDetector menggunakan buffer difference pada instance. Pemanggilan paralel pada instance yang sama dapat saling menimpa dan menghasilkan frekuensi salah. | Diperbaiki dengan buffer lokal setiap panggilan. Belum ada uji paralel perangkat |
| H07 | Beranda menyatakan semua pelajaran dasar selesai setelah tiga pelajaran yang tersedia, padahal kurikulum dasar belum lengkap. | Diperbaiki menjadi semua pelajaran yang tersedia selesai |
| H08 | Dokumentasi lisensi belum menyertakan inventaris dan pemberitahuan lisensi dependensi transitif yang didistribusikan. Telaah kerentanan dependensi juga belum dilakukan. | Terbuka sebelum rilis |

## Medium

| ID | Temuan dan dampak | Status |
|---|---|---|
| M01 | Struktur memiliki commonMain dan androidMain tetapi hanya target Android. Tidak ada target iOS atau pembuktian kompilasi iOS. Navigasi, parsing konten, pembacaan profil dan seluruh UI kecuali layar pelajaran berada di Android. | Terbuka |
| M02 | Activity menggabungkan IO aset, JSON, state, persistensi dan orkestrasi UI. Belum ada repository, ViewModel, event eksplisit atau batas domain/data yang ditetapkan Clean Architecture. | Terbuka |
| M03 | AGP 8.5.2 digunakan dengan compileSdk 35, melebihi maksimum API 34 yang diuji untuk AGP 8.5. Kotlin 2.0.21 dan Gradle 8.10.2 berada pada rentang yang didukung dengan pengecualian dokumentasi KMP tertentu. Jangan mengubah versi tanpa uji kompatibilitas dan dependensi. [Catatan rilis AGP](https://developer.android.com/build/releases/agp-8-5-0-release-notes), [kompatibilitas Kotlin](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html) | Terbuka |
| M04 | Detektor YIN hanya diuji sinus dan satu harmonik terkontrol, satu noise seed dan dua laju sampel. Akurasi pada rekaman gitar, amplitudo bervariasi, serangan nada, interferensi, pitch di luar rentang, clipping dan error oktaf belum diukur. Confidence adalah ukuran periodisitas YIN, belum dikalibrasi sebagai probabilitas. | Terbuka |
| M05 | Perhitungan YIN melakukan loop kuadratik dan mengalokasikan buffer tiap panggilan setelah H06 diperbaiki. Biaya CPU, alokasi dan latensi belum diprofilkan. Pakai instance atau workspace terisolasi per stream bila optimasi diperlukan. | Terbuka |
| M06 | Metronom membulatkan panjang satu birama lalu mengulangnya. Galat pembulatan fraksional berulang dan kemungkinan ketidakselarasan visual dengan keluaran perangkat belum diukur. Audio focus dan perubahan rute audio tidak ditangani secara eksplisit. | Terbuka |
| M07 | Diagram dan 20 voicing diuji terhadap pitch class serta bass. Pustaka tidak lengkap, rumus dan nama menggunakan sharp untuk enharmonik sehingga sebagian ejaan teori, misalnya seventh tertentu, bisa keliru secara notasi. Tidak ada pengujian audio aktual atau validasi pedagogis penjarian oleh pengajar. | Terbuka |
| M08 | Materi JSON memiliki tujuan dan prasyarat tetapi tidak menyediakan sebagian besar metadata wajib seperti tingkat, referensi, kesalahan umum terstruktur dan asesmen praktik. Validator membandingkan struktur bahasa dan graf, tidak memeriksa kebenaran terjemahan atau seluruh skema yang ditentukan prompt. | Terbuka |
| M09 | Tidak ada pengujian penyimpanan Android, kegagalan IO, lifecycle, concurrency aktual, UI, migrasi, izin atau aksesibilitas, dan tidak ada laporan cakupan. Tes Gradle worker terhambat koneksi localhost, sehingga hasil JUnit langsung memiliki cakupan lingkungan yang lebih sempit. | Terbuka |
| M10 | Aset dibaca pada thread UI dan semua exception parsing disamarkan menjadi daftar kosong. Pesan kegagalan tampil, tetapi penyebabnya tidak tercatat dan tidak dibedakan dari paket kosong. | Terbuka |
| M11 | UI Material menggunakan default tanpa tema terang/gelap yang disyaratkan, lima tab memakai teks sebagai ikon, dan area kontrol besar/kecil belum diuji pada ukuran layar atau font bervariasi. Diagram memiliki deskripsi semantik tetapi TalkBack dan kontras belum diuji. | Terbuka |
| M12 | Manifest sumber tanpa INTERNET atau mikrofon dan allowBackup=false. Pemeriksaan statis tidak membuktikan mode pesawat pada perangkat, dan audit dependensi, penyimpanan fisik, serta build rilis belum dilakukan. | Terbuka |
| M13 | Dokumen IMPLEMENTATION_STATUS memuat beberapa laporan historis dengan langkah berikutnya yang sudah usang. BACKLOG masih menyebut YIN belum ada. ADR menyatakan Room direncanakan, bukan diimplementasikan. | Diperbarui dalam sesi ini |
| M14 | Pengaturan tersimpan sebagian belum berdampak pada aplikasi, termasuk minat, jenis gitar dan tingkat pengalaman. Target harian ditampilkan tetapi tidak ada durasi latihan untuk mengukurnya. | Terbuka |

## Low

| ID | Temuan dan dampak | Status |
|---|---|---|
| L01 | Instruksi metronom menggunakan beberapa string numerik langsung untuk tombol ±1, dan label teks bergantung pada layout sempit. Konsistensi lokalisasi serta ukuran sentuh membutuhkan uji UI. | Terbuka |
| L02 | Wrapper memakai skrip sederhana buatan proyek. Distribusi belum dipin dengan distributionSha256Sum. | Terbuka |
| L03 | AudioTrack dibuat per pratinjau dan dilepas dalam finally. Tidak ditemukan kebocoran pasti pada jalur tersebut. Tekanan alokasi serta transisi pembatalan pada perangkat belum diprofilkan. | Terbuka untuk pengukuran |
| L04 | Tidak ditemukan nada acak untuk hasil deteksi atau angka progres yang sengaja diada-adakan. Kuis fret menggunakan posisi acak sebagai soal dan memakai data teori yang dihitung. | Inspeksi statis |

## Batas audit

Tes hanya membuktikan kasus yang dicakup. Tidak ada penilaian keamanan formal, pengujian penetrasi, pengukuran kinerja, pengujian perangkat, atau tinjauan seluruh lisensi transitif. Tidak ada pengukuran akurasi nada pada audio gitar asli. Temuan H01–H04 dan H08 tetap menghalangi klaim MVP selesai.

## Verifikasi

Lihat IMPLEMENTATION_STATUS.md untuk hasil perintah build dan tes dari sesi audit ini. Sumber resmi kompatibilitas ditautkan pada M03.
