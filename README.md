# GuitarLab
Aplikasi Android untuk belajar gitar secara lokal. Profil dapat dikonfigurasi atau dilewati saat pertama dibuka. Pengaturan mencakup tingkat bermain, gitar, tangan pemetik, target harian, minat, dan bahasa antarmuka serta materi.

Beranda menampilkan pelajaran yang dapat dilanjutkan. Belajar memuat tiga pelajaran dengan kuis dan prasyarat. Latihan menyediakan soal pengenalan nada pada fret, Alat menyediakan pencari nada, diagram akor dengan pratinjau audio dan metronom dengan ketuk tempo, dan Progres membuka kembali pelajaran yang telah selesai.

## Menjalankan proyek
Buka proyek di Android Studio dengan JDK 21, Android SDK 35, dan Build Tools 34.0.0. Jalankan `.\gradlew.bat :composeApp:assembleDebug :composeApp:testDebugUnitTest`. Gunakan `python tools/validate_content.py` untuk memeriksa kedua paket materi dan `python -m unittest discover -s tools` untuk tes validator.

Lihat docs/IMPLEMENTATION_STATUS.md untuk hasil aktual dan docs/TEST_PLAN.md untuk pengujian pada perangkat.
